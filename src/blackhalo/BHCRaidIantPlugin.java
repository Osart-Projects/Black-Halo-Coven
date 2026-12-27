/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import blackhalo.BHCRaidIantBattlePlugin;
import blackhalo.BlackHaloModPlugin;
import com.fs.starfarer.api.EveryFrameScript;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.FleetAssignment;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import org.magiclib.bounty.ActiveBounty;
import org.magiclib.bounty.MagicBountyCoordinator;
import org.magiclib.bounty.MagicBountyLoader;
import org.magiclib.bounty.MagicBountySpec;

public class BHCRaidIantPlugin
extends BlackHaloModPlugin {
    private static final String BOUNTY = "bhc_rogue_11";
    private static final String PORTRAIT = "graphics/portraits/black_halo_coven/captain_raid_iant.png";
    private static final String SPAWNED = "$bhc_raid_iant_test_spawned_v2";

    @Override
    public void onApplicationLoad() throws Exception {
        super.onApplicationLoad();
        Global.getSettings().loadTexture(PORTRAIT);
    }

    @Override
    public void onGameLoad(boolean bl) {
        super.onGameLoad(bl);
        Global.getSector().registerPlugin(new BHCRaidIantBattlePlugin());
        Global.getSector().addTransientScript(new MaintainBounty());
    }

    public static class MaintainBounty
    implements EveryFrameScript {
        private float elapsed = 0.0f;

        @Override
        public boolean isDone() {
            return false;
        }

        @Override
        public boolean runWhilePaused() {
            return true;
        }

        @Override
        public void advance(float f) {
            CampaignFleetAPI campaignFleetAPI;
            this.elapsed += f;
            if (this.elapsed < 0.5f) {
                return;
            }
            this.elapsed = 0.0f;
            CampaignFleetAPI campaignFleetAPI2 = Global.getSector().getPlayerFleet();
            if (campaignFleetAPI2 == null || campaignFleetAPI2.getContainingLocation() == null) {
                return;
            }
            MagicBountySpec magicBountySpec = MagicBountyLoader.BOUNTIES.get(BHCRaidIantPlugin.BOUNTY);
            if (magicBountySpec == null) {
                return;
            }
            MagicBountyCoordinator magicBountyCoordinator = MagicBountyCoordinator.getInstance();
            ActiveBounty activeBounty = magicBountyCoordinator.getActiveBounty("bhc_rogue_08");
            if (activeBounty != null && activeBounty.getFleet().getFlagship() != null && "bhc_radiant".equals(activeBounty.getFleet().getFlagship().getHullSpec().getHullId())) {
                CampaignFleetAPI oldFleet = activeBounty.getFleet();
                if (oldFleet.getContainingLocation() != null) {
                    oldFleet.getContainingLocation().removeEntity(oldFleet);
                }
                magicBountyCoordinator.resetBounty("bhc_rogue_08");
            }
            ActiveBounty bounty = magicBountyCoordinator.getActiveBounty(BHCRaidIantPlugin.BOUNTY);
            boolean bl = Global.getSettings().getBoolean("bhc_raid_iant_test_spawn");
            if (bl && !Global.getSector().getMemoryWithoutUpdate().getBoolean(BHCRaidIantPlugin.SPAWNED) && !magicBountyCoordinator.getCompletedBounties().contains(BHCRaidIantPlugin.BOUNTY)) {
                if (bounty == null) {
                    bounty = magicBountyCoordinator.createActiveBounty(BHCRaidIantPlugin.BOUNTY, magicBountySpec);
                }
                if (bounty == null) {
                    throw new IllegalStateException("Could not create Raid Iant test bounty");
                }
                if (((ActiveBounty)bounty).getStage() == ActiveBounty.Stage.NotAccepted) {
                    bounty.acceptBounty(campaignFleetAPI2, Float.valueOf(0.0f), "black_halo_coven");
                }
                if ((campaignFleetAPI = ((ActiveBounty)bounty).getFleet()).getContainingLocation() != null) {
                    campaignFleetAPI.getContainingLocation().removeEntity(campaignFleetAPI);
                }
                campaignFleetAPI2.getContainingLocation().addEntity(campaignFleetAPI);
                campaignFleetAPI.clearAssignments();
                campaignFleetAPI.setLocation(campaignFleetAPI2.getLocation().x + 800.0f, campaignFleetAPI2.getLocation().y + 400.0f);
                campaignFleetAPI.addAssignment(FleetAssignment.HOLD, (SectorEntityToken)campaignFleetAPI2, 100000.0f, "Awaiting visitors");
                campaignFleetAPI.getMemoryWithoutUpdate().set("$ignorePlayerComms", false);
                Global.getSector().getMemoryWithoutUpdate().set(BHCRaidIantPlugin.SPAWNED, true);
                Global.getSector().getCampaignUI().addMessage("TEST: Ascended Raid Iant is waiting nearby. Bounty accepted.");
            }
            if (bounty == null) {
                return;
            }
            campaignFleetAPI = ((ActiveBounty)bounty).getFleet();
            FleetMemberAPI fleetMemberAPI = campaignFleetAPI.getFlagship();
            if (fleetMemberAPI == null) {
                return;
            }
            PersonAPI personAPI = fleetMemberAPI.getCaptain();
            personAPI.getName().setFirst("Raid");
            personAPI.getName().setLast("Iant");
            personAPI.setPortraitSprite(BHCRaidIantPlugin.PORTRAIT);
            personAPI.setFaction("black_halo_coven");
            personAPI.setRankId("spaceCaptain");
            personAPI.setPostId("ascended");
            personAPI.setPersonality("reckless");
            if (campaignFleetAPI.getMemoryWithoutUpdate().getBoolean("$bhc_raid_iant_elite_roster_v2")) {
                return;
            }
            int n = 1;
            for (FleetMemberAPI fleetMemberAPI2 : campaignFleetAPI.getFleetData().getMembersListCopy()) {
                String[] stringArray;
                if (fleetMemberAPI2 == fleetMemberAPI) continue;
                PersonAPI personAPI2 = Global.getSector().getFaction("black_halo_coven").createRandomPerson();
                personAPI2.setRankId("spaceCaptain");
                personAPI2.setPostId("fleetCommander");
                personAPI2.setPersonality("aggressive");
                personAPI2.getStats().setLevel(7);
                String[] stringArray2 = stringArray = new String[]{"helmsmanship", "combat_endurance", "field_modulation", "gunnery_implants", "target_analysis", "systems_expertise", "energy_weapon_mastery"};
                int n2 = stringArray.length;
                int n3 = 0;
                while (n3 < n2) {
                    String string = stringArray2[n3];
                    personAPI2.getStats().setSkillLevel(string, 2.0f);
                    ++n3;
                }
                fleetMemberAPI2.setCaptain(personAPI2);
                campaignFleetAPI.getFleetData().addOfficer(personAPI2);
                ++n;
            }
            campaignFleetAPI.getMemoryWithoutUpdate().set("$bhc_raid_iant_elite_roster_v2", true);
            Global.getLogger(BHCRaidIantPlugin.class).info("Raid Iant: portrait/post repaired; " + (n - 1) + " level-7 elite escort captains assigned.");
        }
    }
}
