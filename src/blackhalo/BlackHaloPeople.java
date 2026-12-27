/*
 * Decompiled with CFR 0.152.
 */
package blackhalo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.PersonImportance;
import com.fs.starfarer.api.campaign.TextPanelAPI;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.ImportantPeopleAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.intel.contacts.ContactIntel;
import com.fs.starfarer.api.util.Misc;
import java.io.IOException;
import java.util.Random;

public final class BlackHaloPeople {
    public static final String FACTION_ID = "black_halo_coven";
    public static final String LIAISON_ID = "bhc_inner_halo_liaison";
    public static final String LEADER_ID = "bhc_arch_seraph";
    public static final String CONTACT_ID = "bhc_inner_halo_contact";
    public static final String AUDIENCE_COMPLETE = "$bhc_arch_seraph_audience_complete";
    public static final String CONTACT_UNLOCKED = "$bhc_inner_halo_contact_unlocked";
    private static final String FIXED_CAPITAL_ID = "bhc_elyon_market";
    private static final String PORTRAIT_BASE = "graphics/portraits/black_halo_coven/";
    private static final String LEADER_PORTRAIT = "graphics/portraits/black_halo_coven/00_black_halo_coven_supreme.png";
    private static final String LIAISON_PORTRAIT = "graphics/portraits/black_halo_coven/28_golden_halo_cyborg_bishop_captain.png";
    private static final String CONTACT_PORTRAIT = "graphics/portraits/black_halo_coven/23_golden_halo_cybernetic_archdeacon.png";
    private static boolean reservedPortraitsLoaded = false;

    private BlackHaloPeople() {
    }

    private static void ensureReservedPortraitsLoaded() {
        if (reservedPortraitsLoaded) {
            return;
        }
        try {
            Global.getSettings().loadTexture(LEADER_PORTRAIT);
            Global.getSettings().loadTexture(LIAISON_PORTRAIT);
            Global.getSettings().loadTexture(CONTACT_PORTRAIT);
            reservedPortraitsLoaded = true;
        }
        catch (IOException iOException) {
            throw new RuntimeException("Failed to load reserved Black Halo portraits", iOException);
        }
    }

    public static void ensureSetup() {
        if (Global.getSector() == null || Global.getSector().getEconomy() == null) {
            return;
        }
        BlackHaloPeople.ensureReservedPortraitsLoaded();
        MarketAPI marketAPI = BlackHaloPeople.findCapital();
        if (marketAPI == null) {
            return;
        }
        FactionAPI factionAPI = Global.getSector().getFaction(FACTION_ID);
        if (factionAPI == null) {
            return;
        }
        BlackHaloPeople.ensureLeader(factionAPI, marketAPI);
        BlackHaloPeople.ensureLiaison(factionAPI, marketAPI);
        if (Global.getSector().getMemoryWithoutUpdate().getBoolean(AUDIENCE_COMPLETE)) {
            BlackHaloPeople.ensureInnerHaloContact(factionAPI, marketAPI, null);
        }
    }

    public static MarketAPI findCapital() {
        if (Global.getSector() == null || Global.getSector().getEconomy() == null) {
            return null;
        }
        MarketAPI capital = Global.getSector().getEconomy().getMarket(FIXED_CAPITAL_ID);
        if (capital != null && FACTION_ID.equals(capital.getFactionId())) {
            return capital;
        }
        FactionAPI faction = Global.getSector().getFaction(FACTION_ID);
        Object headquarters = faction == null ? null : faction.getMemoryWithoutUpdate().get("$nex_procgen_hq");
        if (headquarters instanceof MarketAPI && FACTION_ID.equals(((MarketAPI) headquarters).getFactionId())) {
            return (MarketAPI) headquarters;
        }
        MarketAPI largest = null;
        for (MarketAPI market : Global.getSector().getEconomy().getMarketsCopy()) {
            if (FACTION_ID.equals(market.getFactionId()) && (largest == null || market.getSize() > largest.getSize())) {
                largest = market;
            }
        }
        return largest;
    }

    public static PersonAPI ensureLeader() {
        FactionAPI factionAPI;
        MarketAPI marketAPI = BlackHaloPeople.findCapital();
        FactionAPI factionAPI2 = factionAPI = Global.getSector() == null ? null : Global.getSector().getFaction(FACTION_ID);
        if (marketAPI == null || factionAPI == null) {
            return null;
        }
        return BlackHaloPeople.ensureLeader(factionAPI, marketAPI);
    }

    private static PersonAPI ensureLeader(FactionAPI factionAPI, MarketAPI marketAPI) {
        ImportantPeopleAPI importantPeopleAPI = Global.getSector().getImportantPeople();
        PersonAPI personAPI = importantPeopleAPI.getPerson(LEADER_ID);
        if (personAPI == null) {
            personAPI = factionAPI.createRandomPerson(FullName.Gender.FEMALE);
            personAPI.setId(LEADER_ID);
            personAPI.setFaction(FACTION_ID);
            personAPI.setRankId("factionLeader");
            personAPI.setPostId("factionLeader");
            personAPI.setImportanceAndVoice(PersonImportance.VERY_HIGH, new Random(BlackHaloPeople.seedFor(LEADER_ID)));
            personAPI.getName().setFirst("Aletheia");
            personAPI.getName().setLast("Voss");
            importantPeopleAPI.addPerson(personAPI);
        }
        personAPI.setPortraitSprite(LEADER_PORTRAIT);
        personAPI.setMarket(marketAPI);
        return personAPI;
    }

    private static PersonAPI ensureLiaison(FactionAPI factionAPI, MarketAPI marketAPI) {
        ImportantPeopleAPI importantPeopleAPI = Global.getSector().getImportantPeople();
        PersonAPI personAPI = importantPeopleAPI.getPerson(LIAISON_ID);
        if (personAPI == null) {
            personAPI = factionAPI.createRandomPerson(FullName.Gender.FEMALE);
            personAPI.setId(LIAISON_ID);
            personAPI.setFaction(FACTION_ID);
            personAPI.setRankId("innerHaloPrelate");
            personAPI.setPostId("innerHaloLiaison");
            personAPI.setImportanceAndVoice(PersonImportance.HIGH, new Random(BlackHaloPeople.seedFor(LIAISON_ID)));
            importantPeopleAPI.addPerson(personAPI);
        }
        personAPI.setPortraitSprite(LIAISON_PORTRAIT);
        BlackHaloPeople.addPersonToMarket(personAPI, marketAPI, true);
        if (marketAPI.getCommDirectory() != null) {
            marketAPI.getCommDirectory().removePerson(personAPI);
            marketAPI.getCommDirectory().addPerson(personAPI);
        }
        return personAPI;
    }

    public static PersonAPI unlockInnerHaloContact(InteractionDialogAPI interactionDialogAPI) {
        FactionAPI factionAPI;
        MarketAPI marketAPI = BlackHaloPeople.findCapital();
        FactionAPI factionAPI2 = factionAPI = Global.getSector() == null ? null : Global.getSector().getFaction(FACTION_ID);
        if (marketAPI == null || factionAPI == null) {
            return null;
        }
        return BlackHaloPeople.ensureInnerHaloContact(factionAPI, marketAPI, interactionDialogAPI);
    }

    private static PersonAPI ensureInnerHaloContact(FactionAPI factionAPI, MarketAPI marketAPI, InteractionDialogAPI interactionDialogAPI) {
        ImportantPeopleAPI importantPeopleAPI = Global.getSector().getImportantPeople();
        PersonAPI personAPI = importantPeopleAPI.getPerson(CONTACT_ID);
        if (personAPI == null) {
            personAPI = factionAPI.createRandomPerson(FullName.Gender.MALE);
            personAPI.setId(CONTACT_ID);
            personAPI.setFaction(FACTION_ID);
            personAPI.setRankId("innerHaloPrelate");
            personAPI.setPostId("ascensionLegate");
            personAPI.setImportanceAndVoice(PersonImportance.VERY_HIGH, new Random(BlackHaloPeople.seedFor(CONTACT_ID)));
            personAPI.addTag("military");
            personAPI.addTag("trade");
            personAPI.getRelToPlayer().setRel(0.25f);
            importantPeopleAPI.addPerson(personAPI);
        }
        personAPI.setPortraitSprite(CONTACT_PORTRAIT);
        if (!ContactIntel.playerHasContact(personAPI, true)) {
            ContactIntel contactIntel = new ContactIntel(personAPI, marketAPI);
            contactIntel.develop(null);
            TextPanelAPI textPanelAPI = interactionDialogAPI == null ? null : interactionDialogAPI.getTextPanel();
            Global.getSector().getIntelManager().addIntel(contactIntel, interactionDialogAPI == null, textPanelAPI);
        }
        Global.getSector().getMemoryWithoutUpdate().set(CONTACT_UNLOCKED, Boolean.TRUE);
        return personAPI;
    }

    private static void addPersonToMarket(PersonAPI personAPI, MarketAPI marketAPI, boolean bl) {
        if (personAPI == null || marketAPI == null) {
            return;
        }
        Misc.moveToMarket(personAPI, marketAPI, bl);
    }

    private static long seedFor(String string) {
        String string2 = Global.getSector() == null ? "black_halo" : Global.getSector().getSeedString();
        return (string2 + ":" + string).hashCode();
    }
}
