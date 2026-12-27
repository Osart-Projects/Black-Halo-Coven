import java.lang.reflect.*;
import java.net.*;
import java.io.*;
public class CompatibilitySmoke {
 public static void main(String[] args) throws Exception {
  String[] names={"blackhalo.BHCContentPlugin","blackhalo.BlackHaloModPlugin","blackhalo.BlackHaloWorldGen","blackhalo.BlackHaloPeople","blackhalo.NexerelinSupport","blackhalo.BHCRaidIantPlugin","blackhalo.BHCRaidIantPlugin$MaintainBounty","blackhalo.BHCRaidIantBattlePlugin","blackhalo.BHCRaidIantBattlePlugin$RaidBattle","blackhalo.BHCRaidIantBattlePlugin$RaidBattle$1","com.fs.starfarer.api.impl.campaign.rulecmd.BHC_Audience"};
  for(String name:names) {
   Class<?> c=Class.forName(name,false,CompatibilitySmoke.class.getClassLoader());
   c.getDeclaredMethods();c.getDeclaredConstructors();c.getDeclaredFields();
   System.out.println("Verified "+name);
  }
  org.magiclib.bounty.ActiveBounty.class.getMethod("acceptBounty",com.fs.starfarer.api.campaign.SectorEntityToken.class,Float.class,String.class);
  System.out.println("MagicLib 1.6.4 acceptBounty signature verified");
 }
}
