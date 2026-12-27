#!/usr/bin/env python3
"""Check every BHC symbolic game/library member reference against supplied real JARs.
Resolves inherited fields/methods by JVM name and descriptor. Does not execute a campaign.
Java standard-library references are left to JVM verification in CompatibilitySmoke.
"""
import argparse
import struct
import zipfile
from pathlib import Path
class Class:
 def __init__(self,b):
  self.b=b;self.i=8; self.cp=[None]; n=self.u2()
  while len(self.cp)<n:
   t=self.u1()
   if t==1: v=self.take(self.u2()).decode('utf-8','replace')
   elif t in (3,4):v=self.take(4)
   elif t in (5,6):
    v=self.take(8);self.cp.append((t,v));self.cp.append(None);continue
   elif t in (7,8,16,19,20):v=self.u2()
   elif t in (9,10,11,12,17,18):v=(self.u2(),self.u2())
   elif t==15:v=(self.u1(),self.u2())
   else:raise ValueError(t)
   self.cp.append((t,v))
  self.flags=self.u2();self.name=self.cls(self.u2());s=self.u2();self.parent=self.cls(s) if s else None
  self.interfaces=[self.cls(self.u2()) for _ in range(self.u2())]; self.fields=self.members();self.methods=self.members()
 def take(self,n):v=self.b[self.i:self.i+n];self.i+=n;return v
 def u1(self):return self.take(1)[0]
 def u2(self):return struct.unpack('>H',self.take(2))[0]
 def u4(self):return struct.unpack('>I',self.take(4))[0]
 def utf(self,n):return self.cp[n][1]
 def cls(self,n):return self.utf(self.cp[n][1])
 def members(self):
  out={}
  for _ in range(self.u2()):
   flags=self.u2();name=self.utf(self.u2());desc=self.utf(self.u2());out[name,desc]=flags
   for _ in range(self.u2()):self.u2();self.take(self.u4())
  return out
 def refs(self):
  for x in self.cp:
   if x and x[0] in (9,10,11):
    owner,nd=x[1];name,desc=self.cp[nd][1];yield x[0],self.cls(owner),self.utf(name),self.utf(desc)

def main():
 ap=argparse.ArgumentParser(description=__doc__)
 ap.add_argument('mod_jar',type=Path)
 ap.add_argument('dependency',nargs='+',type=Path,help='JAR files or directories containing JARs')
 args=ap.parse_args()
 classes={};mod=[];jars=[]
 for p in args.dependency:
  jars.extend(sorted(p.glob('*.jar')) if p.is_dir() else [p])
 for p in jars+[args.mod_jar]:
  with zipfile.ZipFile(p) as z:
   for n in z.namelist():
    if n.endswith('.class'):
     c=Class(z.read(n));classes[c.name]=c
     if p==args.mod_jar:mod.append(c)
 def resolve(t,owner,name,desc,seen=None):
  seen=set() if seen is None else seen
  if owner in seen or owner not in classes:return False
  seen.add(owner);c=classes[owner]
  if (name,desc) in (c.fields if t==9 else c.methods):return True
  if name=='<init>':return False
  return any(resolve(t,p,name,desc,seen) for p in ([c.parent] if c.parent else [])+c.interfaces)
 checked=set();missing=[]
 prefixes=('com/fs/','org/lwjgl/','org/apache/','exerelin/','org/magiclib/','blackhalo/')
 for c in mod:
  for item in c.cp:
   if item and item[0]==7:
    owner=c.utf(item[1])
    if owner.startswith(prefixes) and owner not in classes:missing.append(('class',owner))
  for t,o,n,d in c.refs():
   if o.startswith(prefixes):
    checked.add((t,o,n,d))
    if not resolve(t,o,n,d):missing.append(('member',o,n,d))
 for row in sorted(set(missing)):print('ERROR:',*row)
 print(f'Checked {len(mod)} mod classes and {len(checked)} symbolic member references: {len(set(missing))} missing.')
 raise SystemExit(bool(missing))

if __name__=='__main__':main()
