/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import blackhalo.BlackHaloPeople;
import blackhalo.BlackHaloWorldGen;
import blackhalo.NexerelinSupport;
import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;

public class BlackHaloModPlugin
extends BaseModPlugin {
    @Override
    public void onNewGame() {
        if (Global.getSector() == null) {
            return;
        }
        if (NexerelinSupport.shouldGenerateFixedSystems()) {
            BlackHaloWorldGen.generate(Global.getSector());
        }
    }

    @Override
    public void onNewGameAfterEconomyLoad() {
        BlackHaloWorldGen.ensureDescriptions(Global.getSector());
        BlackHaloPeople.ensureSetup();
    }

    @Override
    public void onGameLoad(boolean bl) {
    }
}
