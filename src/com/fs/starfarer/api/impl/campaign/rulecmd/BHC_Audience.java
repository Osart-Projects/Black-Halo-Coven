/*
 * Decompiled with CFR 0.152.
 */
package com.fs.starfarer.api.impl.campaign.rulecmd;

import blackhalo.BlackHaloPeople;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.OptionPanelAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.campaign.econ.MarketAPI;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireAll;
import com.fs.starfarer.api.util.Misc;
import java.util.List;
import java.util.Map;

public class BHC_Audience
extends BaseCommandPlugin {
    private static final String OPTION_REQUEST = "bhc_request_arch_seraph";
    private static final String OPTION_CONCLUDE = "bhc_audience_conclude";
    private static final float REQUIRED_RELATION = 1.0f;

    @Override
    public boolean execute(String string, InteractionDialogAPI interactionDialogAPI, List<Misc.Token> list, Map<String, MemoryAPI> map) {
        String string2;
        String string3 = string2 = list == null || list.isEmpty() ? "" : list.get(0).getString(map);
        if ("is_liaison".equals(string2)) {
            return this.isTalkingToLiaison(interactionDialogAPI);
        }
        if ("configure".equals(string2)) {
            return this.configureOption(interactionDialogAPI);
        }
        if ("start".equals(string2)) {
            return this.startAudience(interactionDialogAPI, map);
        }
        if ("conclude".equals(string2)) {
            return this.concludeAudience(interactionDialogAPI);
        }
        return false;
    }

    private boolean isTalkingToLiaison(InteractionDialogAPI interactionDialogAPI) {
        PersonAPI personAPI = this.getActivePerson(interactionDialogAPI);
        if (personAPI == null || !"bhc_inner_halo_liaison".equals(personAPI.getId())) {
            return false;
        }
        personAPI.setPortraitSprite("graphics/portraits/black_halo_coven/28_golden_halo_cyborg_bishop_captain.png");
        if (interactionDialogAPI.getVisualPanel() != null) {
            interactionDialogAPI.getVisualPanel().showPersonInfo(personAPI, true);
        }
        MarketAPI marketAPI = BlackHaloPeople.findCapital();
        MarketAPI marketAPI2 = this.getMarket(interactionDialogAPI);
        return marketAPI != null && marketAPI2 == marketAPI && "black_halo_coven".equals(marketAPI2.getFactionId());
    }

    private boolean configureOption(InteractionDialogAPI interactionDialogAPI) {
        if (!this.isTalkingToLiaison(interactionDialogAPI) || interactionDialogAPI.getOptionPanel() == null) {
            return false;
        }
        OptionPanelAPI optionPanelAPI = interactionDialogAPI.getOptionPanel();
        if (!optionPanelAPI.hasOption(OPTION_REQUEST)) {
            return true;
        }
        boolean bl = Global.getSector().getMemoryWithoutUpdate().getBoolean("$bhc_arch_seraph_audience_complete");
        if (bl) {
            optionPanelAPI.setOptionText("Request another audience with the Arch-Seraph", OPTION_REQUEST);
            optionPanelAPI.setEnabled(OPTION_REQUEST, true);
            optionPanelAPI.setTooltip(OPTION_REQUEST, "You have already been received by the Arch-Seraph. Direct access is exceptional; the Inner Halo Legate now handles matters that do not require her personal attention.");
            return true;
        }
        float f = this.getFactionRelation();
        int n = Math.round(f * 100.0f);
        optionPanelAPI.setEnabled(OPTION_REQUEST, true);
        if (f < 1.0f) {
            optionPanelAPI.setTooltip(OPTION_REQUEST, "Requires 100/100 reputation with the Black Halo Coven. Current reputation: " + n + "/100. You may submit the request, but the Inner Halo will decline it until your standing is absolute.");
        } else {
            optionPanelAPI.setTooltip(OPTION_REQUEST, "Your deeds have reached the Inner Halo. At 100/100 reputation, the Custodian is prepared to carry your request directly to the Arch-Seraph.");
        }
        return true;
    }

    private boolean startAudience(InteractionDialogAPI interactionDialogAPI, Map<String, MemoryAPI> map) {
        if (!this.isTalkingToLiaison(interactionDialogAPI)) {
            return false;
        }
        boolean bl = Global.getSector().getMemoryWithoutUpdate().getBoolean("$bhc_arch_seraph_audience_complete");
        if (bl) {
            String string = this.getSiblingWord();
            interactionDialogAPI.getTextPanel().addPara("The Custodian studies you for a moment, then gives a small shake of the head. \"You have already stood within the Inner Halo, " + string + ". The Arch-Seraph does not grant audiences as a matter of routine. The legate appointed to you carries her attention in all lesser matters.\"");
            this.repopulateOptions(interactionDialogAPI, map);
            return true;
        }
        float f = this.getFactionRelation();
        if (f < 1.0f) {
            String string = this.getSiblingWord();
            interactionDialogAPI.getTextPanel().addPara("The Custodian receives the request without surprise and consults your record. After a few seconds, they look back to you. \"Your loyalty is known, " + string + ", but the Inner Halo asks for more than loyalty. You have not yet proven yourself to the Coven beyond all doubt. When your deeds speak without qualification, the Arch-Seraph will hear your name.\"");
            this.repopulateOptions(interactionDialogAPI, map);
            return true;
        }
        PersonAPI personAPI = BlackHaloPeople.ensureLeader();
        if (personAPI == null) {
            return false;
        }
        interactionDialogAPI.getVisualPanel().saveCurrentVisual();
        interactionDialogAPI.getVisualPanel().showPersonInfo(personAPI, true);
        interactionDialogAPI.getOptionPanel().clearOptions();
        String string = this.getSiblingWord();
        interactionDialogAPI.getTextPanel().addPara("The connection changes. Layers of authentication vanish from the display one after another until a single figure remains: the Arch-Seraph of the Black Halo Coven.");
        interactionDialogAPI.getTextPanel().addPara("\"May you achieve perfection, " + string + ".\"");
        interactionDialogAPI.getTextPanel().addPara("Her voice is calm rather than ceremonial. \"Most who seek the Inner Halo ask what the Coven can give them. Your record suggests a better question: what can you become? You have served, survived, adapted, and returned stronger. That is a language we understand.\"");
        Global.getSector().getMemoryWithoutUpdate().set("$bhc_arch_seraph_audience_complete", Boolean.TRUE);
        PersonAPI personAPI2 = BlackHaloPeople.unlockInnerHaloContact(interactionDialogAPI);
        if (personAPI2 != null) {
            interactionDialogAPI.getTextPanel().addPara("\"You may enter our inner circle, though not every matter requires my hand. " + personAPI2.getNameString() + " will speak for the Inner Halo when your path intersects ours. Treat their word as carrying my attention.\"");
        }
        interactionDialogAPI.getTextPanel().addPara("The audience is not an offer of rank or obedience. It is recognition: the Coven now considers your pursuit of improvement proven rather than merely professed.");
        interactionDialogAPI.getOptionPanel().addOption("Conclude the audience", OPTION_CONCLUDE);
        return true;
    }

    private void repopulateOptions(InteractionDialogAPI interactionDialogAPI, Map<String, MemoryAPI> map) {
        if (interactionDialogAPI == null || interactionDialogAPI.getOptionPanel() == null || map == null) {
            return;
        }
        FireAll.fire(null, interactionDialogAPI, map, "PopulateOptions");
    }

    private boolean concludeAudience(InteractionDialogAPI interactionDialogAPI) {
        if (interactionDialogAPI == null) {
            return false;
        }
        interactionDialogAPI.getTextPanel().addPara("\"May your next form surpass the last.\" The Arch-Seraph cuts the channel.");
        interactionDialogAPI.getVisualPanel().restoreSavedVisual();
        interactionDialogAPI.getOptionPanel().clearOptions();
        return true;
    }

    private float getFactionRelation() {
        FactionAPI factionAPI = Global.getSector().getFaction("black_halo_coven");
        if (factionAPI == null) {
            return -1.0f;
        }
        return factionAPI.getRelationship("player");
    }

    private MarketAPI getMarket(InteractionDialogAPI interactionDialogAPI) {
        if (interactionDialogAPI == null) {
            return null;
        }
        SectorEntityToken sectorEntityToken = interactionDialogAPI.getInteractionTarget();
        return sectorEntityToken == null ? null : sectorEntityToken.getMarket();
    }

    private PersonAPI getActivePerson(InteractionDialogAPI interactionDialogAPI) {
        if (interactionDialogAPI == null || interactionDialogAPI.getInteractionTarget() == null) {
            return null;
        }
        return interactionDialogAPI.getInteractionTarget().getActivePerson();
    }

    private String getSiblingWord() {
        PersonAPI personAPI = Global.getSector().getPlayerPerson();
        if (personAPI != null && personAPI.getGender() == FullName.Gender.FEMALE) {
            return "sister";
        }
        return "brother";
    }
}
