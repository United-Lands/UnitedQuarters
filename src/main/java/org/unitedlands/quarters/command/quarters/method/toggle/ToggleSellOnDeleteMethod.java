package org.unitedlands.quarters.command.quarters.method.toggle;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SettlementMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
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
        if (settlement == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_SETTLEMENT);

        SettlementMetadataManager smm = SettlementMetadataManager.getInstance();
        boolean sellOnDelete = smm.getSellOnDelete(settlement);

        smm.setSellOnDelete(settlement, !sellOnDelete);

        if (!sellOnDelete) {
            QuartersMessaging.sendSuccessMessage(player, "Quarters will now be set for sale when the owner is deleted by Towny");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has toggled quarters in " + settlement.getName() + " to be automatically sold when the owner is deleted by Towny", player.getLocation());
        } else {
            QuartersMessaging.sendSuccessMessage(player, "Quarters will no longer be set for sale when the owner is deleted by Towny");
            QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, "has toggled quarters in " + settlement.getName() + " to no longer be automatically sold when the owner is deleted by Towny", player.getLocation());
        }
    }
}
