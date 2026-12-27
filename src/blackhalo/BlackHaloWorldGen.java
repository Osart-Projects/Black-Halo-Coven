/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomCampaignEntityAPI;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.PlanetAPI;
import com.fs.starfarer.api.campaign.SectorAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.SpecialItemData;
import com.fs.starfarer.api.campaign.StarSystemAPI;
import com.fs.starfarer.api.campaign.econ.Industry;
import com.fs.starfarer.api.campaign.econ.MarketAPI;

public final class BlackHaloWorldGen {
    public static final String FACTION_ID = "black_halo_coven";
    private static final String HEAVEN_MARKET = "bhc_elyon_market";
    private static final String CHOIR_MARKET = "bhc_choir_market";
    private static final String ASCENSION_MARKET = "bhc_ascension_market";

    private BlackHaloWorldGen() {
    }

    public static void generate(SectorAPI sectorAPI) {
        if (sectorAPI == null || sectorAPI.getStarSystem("Empyrean") != null || sectorAPI.getStarSystem("Narthex") != null || sectorAPI.getStarSystem("Aurelia") != null) {
            return;
        }
        BlackHaloWorldGen.createEmpyrean(sectorAPI);
        BlackHaloWorldGen.setRelationships(sectorAPI);
    }

    private static void createEmpyrean(SectorAPI sectorAPI) {
        StarSystemAPI starSystemAPI = sectorAPI.createStarSystem("Empyrean");
        starSystemAPI.getLocation().set(7600.0f, -6800.0f);
        starSystemAPI.addTag("theme_core");
        PlanetAPI planetAPI = starSystemAPI.initStar("bhc_aurelia", "star_yellow", 520.0f, 500.0f);
        planetAPI.setName("Aurelia");
        planetAPI.setCustomDescriptionId("bhc_aurelia");
        PlanetAPI planetAPI2 = starSystemAPI.addPlanet("bhc_ascension", planetAPI, "Ascension", "lava", 70.0f, 165.0f, 2400.0f, 120.0f);
        planetAPI2.setCustomDescriptionId("bhc_ascension");
        MarketAPI marketAPI = BlackHaloWorldGen.createMarket(sectorAPI, planetAPI2, ASCENSION_MARKET, "Ascension", 6, new String[]{"population_6", "no_atmosphere", "very_hot", "extreme_tectonic_activity", "ore_ultrarich", "rare_ore_rich"}, new String[]{"population", "megaport", "mining", "fuelprod", "highcommand", "starfortress_mid", "heavybatteries"}, true);
        BlackHaloWorldGen.setCore(marketAPI, "highcommand", "alpha_core");
        BlackHaloWorldGen.setCore(marketAPI, "mining", "gamma_core");
        BlackHaloWorldGen.setCore(marketAPI, "fuelprod", "beta_core");
        BlackHaloWorldGen.setCore(marketAPI, "starfortress_mid", "alpha_core");
        BlackHaloWorldGen.setSpecialItem(marketAPI, "highcommand", "cryoarithmetic_engine");
        BlackHaloWorldGen.setSpecialItem(marketAPI, "mining", "mantle_bore");
        BlackHaloWorldGen.setSpecialItem(marketAPI, "fuelprod", "synchrotron");
        marketAPI.reapplyIndustries();
        BlackHaloWorldGen.createFortressEntity(starSystemAPI, planetAPI2, marketAPI, "bhc_ascension_fortress", "Ascension Star Fortress", "bhc_ascension_fortress_desc", 25.0f);
        PlanetAPI planetAPI3 = starSystemAPI.addPlanet("bhc_elyon", planetAPI, "Heaven", "terran", 35.0f, 185.0f, 5000.0f, 360.0f);
        planetAPI3.setCustomDescriptionId("bhc_elyon");
        MarketAPI marketAPI2 = BlackHaloWorldGen.createMarket(sectorAPI, planetAPI3, HEAVEN_MARKET, "Heaven", 7, new String[]{"population_7", "habitable", "pollution", "ore_moderate", "rare_ore_moderate", "regional_capital"}, new String[]{"population", "megaport", "orbitalworks", "lightindustry", "mining", "refining", "patrolhq", "starfortress_mid", "heavybatteries"}, true);
        BlackHaloWorldGen.setCore(marketAPI2, "orbitalworks", "beta_core");
        BlackHaloWorldGen.setCore(marketAPI2, "refining", "gamma_core");
        BlackHaloWorldGen.setCore(marketAPI2, "lightindustry", "gamma_core");
        BlackHaloWorldGen.setCore(marketAPI2, "starfortress_mid", "alpha_core");
        BlackHaloWorldGen.setSpecialItem(marketAPI2, "orbitalworks", "pristine_nanoforge");
        BlackHaloWorldGen.setSpecialItem(marketAPI2, "lightindustry", "biofactory_embryo");
        marketAPI2.reapplyIndustries();
        BlackHaloWorldGen.createFortressEntity(starSystemAPI, planetAPI3, marketAPI2, "bhc_heaven_fortress", "Heaven Star Fortress", "bhc_heaven_fortress_desc", 0.0f);
        PlanetAPI planetAPI4 = starSystemAPI.addPlanet("bhc_choir", planetAPI, "Choir", "terran", 200.0f, 150.0f, 3700.0f, 230.0f);
        planetAPI4.setCustomDescriptionId("bhc_choir");
        MarketAPI marketAPI3 = BlackHaloWorldGen.createMarket(sectorAPI, planetAPI4, CHOIR_MARKET, "Choir", 6, new String[]{"population_6", "habitable", "hot", "tectonic_activity", "farmland_bountiful", "organics_abundant", "volatiles_abundant", "ore_moderate"}, new String[]{"population", "megaport", "farming", "mining", "commerce", "patrolhq", "starfortress_mid", "heavybatteries"}, false);
        BlackHaloWorldGen.setCore(marketAPI3, "farming", "gamma_core");
        BlackHaloWorldGen.setCore(marketAPI3, "commerce", "gamma_core");
        BlackHaloWorldGen.setCore(marketAPI3, "starfortress_mid", "alpha_core");
        BlackHaloWorldGen.setSpecialItem(marketAPI3, "commerce", "dealmaker_holosuite");
        marketAPI3.reapplyIndustries();
        BlackHaloWorldGen.createFortressEntity(starSystemAPI, planetAPI4, marketAPI3, "bhc_choir_fortress", "Choir Star Fortress", "bhc_choir_fortress_desc", 95.0f);
        BlackHaloWorldGen.addUninhabitedPlanet(starSystemAPI, planetAPI, "bhc_penitent", "Penitent", "barren", 285.0f, 100.0f, 7100.0f, 610.0f, new String[]{"no_atmosphere", "cold", "ore_abundant", "rare_ore_moderate"});
        PlanetAPI planetAPI5 = BlackHaloWorldGen.addUninhabitedPlanet(starSystemAPI, planetAPI, "bhc_vesper", "Vesper", "gas_giant", 220.0f, 320.0f, 10000.0f, 1020.0f, new String[]{"dense_atmosphere", "high_gravity", "very_cold", "volatiles_abundant"});
        BlackHaloWorldGen.addUninhabitedPlanet(starSystemAPI, planetAPI, "bhc_vigil", "Vigil", "frozen", 140.0f, 125.0f, 14000.0f, 1690.0f, new String[]{"no_atmosphere", "very_cold", "ore_sparse", "volatiles_plentiful"});
        BlackHaloWorldGen.createIndependentStation(sectorAPI, starSystemAPI, planetAPI5);
        BlackHaloWorldGen.createObjective(starSystemAPI, planetAPI, "bhc_comm_relay", "Halo Communion", "comm_relay", 95.0f);
        BlackHaloWorldGen.createObjective(starSystemAPI, planetAPI, "bhc_sensor_array", "Halo Vigil", "sensor_array", 215.0f);
        BlackHaloWorldGen.createObjective(starSystemAPI, planetAPI, "bhc_nav_buoy", "Halo Beacon", "nav_buoy", 335.0f);
        starSystemAPI.autogenerateHyperspaceJumpPoints(true, true);
    }

    private static PlanetAPI addUninhabitedPlanet(StarSystemAPI starSystemAPI, PlanetAPI planetAPI, String string, String string2, String string3, float f, float f2, float f3, float f4, String[] stringArray) {
        PlanetAPI planetAPI2 = starSystemAPI.addPlanet(string, planetAPI, string2, string3, f, f2, f3, f4);
        planetAPI2.setCustomDescriptionId(string);
        MarketAPI marketAPI = Global.getFactory().createMarket(String.valueOf(string) + "_conditions", string2, 0);
        marketAPI.setPrimaryEntity(planetAPI2);
        marketAPI.setFactionId("neutral");
        planetAPI2.setMarket(marketAPI);
        marketAPI.setPlanetConditionMarketOnly(true);
        String[] stringArray2 = stringArray;
        int n = stringArray.length;
        int n2 = 0;
        while (n2 < n) {
            String string4 = stringArray2[n2];
            marketAPI.addCondition(string4);
            ++n2;
        }
        marketAPI.setSurveyLevel(MarketAPI.SurveyLevel.FULL);
        marketAPI.reapplyConditions();
        return planetAPI2;
    }

    private static void createIndependentStation(SectorAPI sectorAPI, StarSystemAPI starSystemAPI, PlanetAPI planetAPI) {
        CustomCampaignEntityAPI customCampaignEntityAPI = starSystemAPI.addCustomEntity("bhc_wayfarer_station", "Wayfarer's Rest", "station_side06", "independent");
        customCampaignEntityAPI.setCircularOrbitPointingDown(planetAPI, 45.0f, 950.0f, 45.0f);
        customCampaignEntityAPI.setCustomDescriptionId("bhc_wayfarer_station");
        customCampaignEntityAPI.setInteractionImage("illustrations", "orbital");
        BlackHaloWorldGen.createMarket(sectorAPI, customCampaignEntityAPI, "bhc_wayfarer_market", "Wayfarer's Rest", 4, new String[]{"population_4"}, new String[]{"population", "spaceport", "commerce", "patrolhq", "orbitalstation_mid"}, false, "independent");
    }

    private static void createObjective(StarSystemAPI starSystemAPI, PlanetAPI planetAPI, String string, String string2, String string3, float f) {
        CustomCampaignEntityAPI customCampaignEntityAPI = starSystemAPI.addCustomEntity(string, string2, string3, FACTION_ID);
        customCampaignEntityAPI.setCircularOrbitPointingDown(planetAPI, f, 6200.0f, 500.0f);
    }

    private static MarketAPI createMarket(SectorAPI sectorAPI, SectorEntityToken sectorEntityToken, String string, String string2, int n, String[] stringArray, String[] stringArray2, boolean bl) {
        return BlackHaloWorldGen.createMarket(sectorAPI, sectorEntityToken, string, string2, n, stringArray, stringArray2, bl, FACTION_ID);
    }

    private static MarketAPI createMarket(SectorAPI sectorAPI, SectorEntityToken sectorEntityToken, String string, String string2, int n, String[] stringArray, String[] stringArray2, boolean bl, String string3) {
        String string4;
        MarketAPI marketAPI = Global.getFactory().createMarket(string, string2, n);
        marketAPI.setFactionId(string3);
        marketAPI.setPrimaryEntity(sectorEntityToken);
        marketAPI.setSurveyLevel(MarketAPI.SurveyLevel.FULL);
        marketAPI.setFreePort(false);
        String[] stringArray3 = stringArray;
        int n2 = stringArray.length;
        int n3 = 0;
        while (n3 < n2) {
            string4 = stringArray3[n3];
            marketAPI.addCondition(string4);
            ++n3;
        }
        stringArray3 = stringArray2;
        n2 = stringArray2.length;
        n3 = 0;
        while (n3 < n2) {
            string4 = stringArray3[n3];
            marketAPI.addIndustry(string4);
            ++n3;
        }
        marketAPI.addSubmarket("open_market");
        marketAPI.addSubmarket("black_market");
        marketAPI.addSubmarket("storage");
        if (bl) {
            marketAPI.addSubmarket("generic_military");
        }
        sectorEntityToken.setMarket(marketAPI);
        sectorEntityToken.setFaction(string3);
        marketAPI.reapplyConditions();
        marketAPI.reapplyIndustries();
        sectorAPI.getEconomy().addMarket(marketAPI, true);
        return marketAPI;
    }

    private static void createFortressEntity(StarSystemAPI starSystemAPI, PlanetAPI planetAPI, MarketAPI marketAPI, String string, String string2, String string3, float f) {
        CustomCampaignEntityAPI customCampaignEntityAPI = starSystemAPI.addCustomEntity(string, string2, "station_built_from_industry", FACTION_ID);
        customCampaignEntityAPI.setCircularOrbitWithSpin(planetAPI, f, planetAPI.getRadius() + 190.0f, 35.0f, 4.0f, 4.0f);
        customCampaignEntityAPI.setMarket(marketAPI);
        customCampaignEntityAPI.setCustomDescriptionId(string3);
        customCampaignEntityAPI.setInteractionImage("illustrations", "orbital");
        customCampaignEntityAPI.addTag("use_station_visual");
        marketAPI.getConnectedEntities().add(customCampaignEntityAPI);
    }

    private static void setCore(MarketAPI marketAPI, String string, String string2) {
        Industry industry = marketAPI.getIndustry(string);
        if (industry != null) {
            industry.setAICoreId(string2);
        }
    }

    private static void setSpecialItem(MarketAPI marketAPI, String string, String string2) {
        Industry industry = marketAPI.getIndustry(string);
        if (industry != null) {
            industry.setSpecialItem(new SpecialItemData(string2, null));
        }
    }

    public static void ensureDescriptions(SectorAPI sectorAPI) {
        if (sectorAPI == null) {
            return;
        }
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_aurelia");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_elyon");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_choir");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_vesper");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_narthex");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_ascension");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_penitent");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_vigil");
        BlackHaloWorldGen.setDescription(sectorAPI, "bhc_wayfarer_station");
        BlackHaloWorldGen.setMarketStationDescription(sectorAPI, HEAVEN_MARKET, "Heaven Star Fortress", "bhc_heaven_fortress_desc");
        BlackHaloWorldGen.setMarketStationDescription(sectorAPI, CHOIR_MARKET, "Choir Star Fortress", "bhc_choir_fortress_desc");
        BlackHaloWorldGen.setMarketStationDescription(sectorAPI, ASCENSION_MARKET, "Ascension Star Fortress", "bhc_ascension_fortress_desc");
    }

    private static void setDescription(SectorAPI sectorAPI, String string) {
        SectorEntityToken sectorEntityToken = sectorAPI.getEntityById(string);
        if (sectorEntityToken != null) {
            sectorEntityToken.setCustomDescriptionId(string);
        }
    }

    private static void setMarketStationDescription(SectorAPI sectorAPI, String string, String string2, String string3) {
        if (sectorAPI.getEconomy() == null) {
            return;
        }
        MarketAPI marketAPI = sectorAPI.getEconomy().getMarket(string);
        if (marketAPI == null) {
            return;
        }
        for (SectorEntityToken sectorEntityToken : marketAPI.getConnectedEntities()) {
            if (sectorEntityToken == null || !sectorEntityToken.hasTag("station")) continue;
            sectorEntityToken.setName(string2);
            sectorEntityToken.setCustomDescriptionId(string3);
            sectorEntityToken.setInteractionImage("illustrations", "orbital");
            sectorEntityToken.addTag("use_station_visual");
        }
    }

    private static void setRelationships(SectorAPI sectorAPI) {
        BlackHaloWorldGen.setRelationship(sectorAPI, "independent", 0.5f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "tritachyon", 0.4f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "persean", 0.0f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "hegemony", -0.4f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "luddic_church", -0.75f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "luddic_path", -1.0f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "pirates", -0.5f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "sindrian_diktat", 0.0f);
        BlackHaloWorldGen.setRelationship(sectorAPI, "player", 0.0f);
    }

    private static void setRelationship(SectorAPI sectorAPI, String string, float f) {
        FactionAPI factionAPI = sectorAPI.getFaction(FACTION_ID);
        FactionAPI factionAPI2 = sectorAPI.getFaction(string);
        if (factionAPI == null || factionAPI2 == null) {
            return;
        }
        factionAPI.setRelationship(string, f);
        factionAPI2.setRelationship(FACTION_ID, f);
    }
}
