package org.unitedlands.quarters.command.quarters.method.toggle;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SettlementMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class ToggleSellOnDeleteMethod extends CommandMethod {

    public ToggleSellOnDeleteMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.toggle.sellondelete", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        Settlement settlement = citizen.getSettlement();
        if (settlement == null) throw new CommandMethodException("general-errors.not-in-settlement");

        SettlementMetadataManager smm = SettlementMetadataManager.getInstance();
        boolean sellOnDelete = smm.getSellOnDelete(settlement);

        smm.setSellOnDelete(settlement, !sellOnDelete);

        if (!sellOnDelete) {
            QuartersMessaging.send(player, "player.toggle.sellondelete.enabled");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.toggle.sellondelete.enabled-feedback", settlement.getCleanName());
        } else {
            QuartersMessaging.send(player, "player.toggle.sellondelete.disabled");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, player.getLocation(), "player.toggle.sellondelete.disabled-feedback", settlement.getCleanName());
        }
    }
}
