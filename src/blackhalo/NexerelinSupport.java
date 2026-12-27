/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import exerelin.campaign.ExerelinSetupData;
import exerelin.campaign.SectorManager;
import java.util.Map;

public final class NexerelinSupport {
    private static final String FACTION_ID = "black_halo_coven";

    private NexerelinSupport() {
    }

    public static boolean shouldGenerateFixedSystems() {
        if (!SectorManager.getManager().isCorvusMode()) {
            return false;
        }
        Map<String, Boolean> map = ExerelinSetupData.getInstance().factions;
        if (map == null) {
            return true;
        }
        Boolean bl = map.get(FACTION_ID);
        return bl == null || bl != false;
    }
}
