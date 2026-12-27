/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import blackhalo.BHCRaidIantPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.StarSystemAPI;

public class BHCContentPlugin
extends BHCRaidIantPlugin {
    @Override
    public void onNewGameAfterTimePass() {
        super.onNewGameAfterTimePass();
        BHCContentPlugin.ensureGate();
    }

    @Override
    public void onGameLoad(boolean bl) {
        super.onGameLoad(bl);
        BHCContentPlugin.ensureGate();
    }

    private static void ensureGate() {
        if (Global.getSector() == null) {
            return;
        }
        StarSystemAPI starSystemAPI = Global.getSector().getStarSystem("Empyrean");
        if (starSystemAPI == null) {
            return;
        }
        if (starSystemAPI.getEntityById("bhc_ascension_gate") != null) {
            return;
        }
        for (SectorEntityToken sectorEntityToken2 : starSystemAPI.getAllEntities()) {
            if (!"Ascension Gate".equalsIgnoreCase(sectorEntityToken2.getName())) continue;
            return;
        }
        for (SectorEntityToken sectorEntityToken2 : starSystemAPI.getAllEntities()) {
            if (!sectorEntityToken2.hasTag("gate")) continue;
            sectorEntityToken2.setName("Ascension Gate");
            return;
        }
        if (starSystemAPI.getStar() == null) {
            return;
        }
        SectorEntityToken sectorEntityToken2 = starSystemAPI.addCustomEntity("bhc_ascension_gate", "Ascension Gate", "inactive_gate", "neutral");
        sectorEntityToken2.setCircularOrbit(starSystemAPI.getStar(), 135.0f, 8200.0f, 650.0f);
    }
}
