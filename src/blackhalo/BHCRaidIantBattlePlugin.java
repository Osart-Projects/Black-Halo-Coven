/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import com.fs.starfarer.api.PluginPick;
import com.fs.starfarer.api.campaign.BaseCampaignPlugin;
import com.fs.starfarer.api.campaign.BattleCreationPlugin;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CampaignPlugin;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.BattleCreationContext;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatFleetManagerAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.combat.BattleCreationPluginImpl;
import com.fs.starfarer.api.input.InputEventAPI;
import com.fs.starfarer.api.mission.FleetSide;
import com.fs.starfarer.api.mission.MissionDefinitionAPI;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;

public class BHCRaidIantBattlePlugin
extends BaseCampaignPlugin {
    @Override
    public String getId() {
        return "bhc_raid_iant_initial_deployment";
    }

    @Override
    public PluginPick<BattleCreationPlugin> pickBattleCreationPlugin(SectorEntityToken sectorEntityToken) {
        if (!(sectorEntityToken instanceof CampaignFleetAPI)) {
            return null;
        }
        CampaignFleetAPI campaignFleetAPI = (CampaignFleetAPI)sectorEntityToken;
        if (campaignFleetAPI.getFlagship() == null || !"bhc_radiant".equals(campaignFleetAPI.getFlagship().getHullSpec().getHullId())) {
            return null;
        }
        return new PluginPick<BattleCreationPlugin>(new RaidBattle(), CampaignPlugin.PickPriority.MOD_SPECIFIC);
    }

    public static class RaidBattle
    extends BattleCreationPluginImpl {
        @Override
        public void initBattle(BattleCreationContext battleCreationContext, MissionDefinitionAPI missionDefinitionAPI) {
            super.initBattle(battleCreationContext, missionDefinitionAPI);
            battleCreationContext.aiRetreatAllowed = false;
            battleCreationContext.fightToTheLast = true;
        }

        @Override
        public void afterDefinitionLoad(final CombatEngineAPI engine) {
            super.afterDefinitionLoad(engine);
            engine.addPlugin(new BaseEveryFrameCombatPlugin(){
                private boolean deployed = false;

                @Override
                public void advance(float f, List<InputEventAPI> list) {
                    if (this.deployed || engine.isPaused()) {
                        return;
                    }
                    CombatFleetManagerAPI combatFleetManagerAPI = engine.getFleetManager(1);
                    ArrayList<FleetMemberAPI> arrayList = new ArrayList<FleetMemberAPI>(combatFleetManagerAPI.getReservesCopy());
                    if (arrayList.isEmpty()) {
                        return;
                    }
                    engine.setMaxFleetPoints(FleetSide.ENEMY, 240);
                    int n = 0;
                    int n2 = 0;
                    while (n2 < 2) {
                        for (FleetMemberAPI fleetMemberAPI : arrayList) {
                            boolean bl = "bhc_radiant".equals(fleetMemberAPI.getHullSpec().getHullId());
                            boolean bl2 = fleetMemberAPI.getVariant().getHullVariantId().startsWith("bhc_raid_iant_escort_");
                            if (!bl && !bl2 || n2 == 0 != bl || !fleetMemberAPI.canBeDeployedForCombat()) continue;
                            combatFleetManagerAPI.spawnFleetMember(fleetMemberAPI, new Vector2f((float)(n - 5) * 600.0f, engine.getMapHeight() / 2.0f + 400.0f), 270.0f, 1.5f);
                            ++n;
                        }
                        ++n2;
                    }
                    this.deployed = true;
                }
            });
        }
    }
}
