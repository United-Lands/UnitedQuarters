package org.unitedlands.quarters.command.quarters.method.toggle;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.TownMetadataManager;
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

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        Settlement town = resident.getSettlement();
        if (town == null) throw new CommandMethodException(StringConstants.YOU_ARE_NOT_PART_OF_A_TOWN);

        TownMetadataManager tmm = TownMetadataManager.getInstance();
        boolean sellOnDelete = tmm.getSellOnDelete(town);

        tmm.setSellOnDelete(town, !sellOnDelete);

        if (!sellOnDelete) {
            QuartersMessaging.sendSuccessMessage(player, "Quarters will now be set for sale when the owner is deleted by Towny");
            QuartersMessaging.sendCommandFeedbackToTown(town, player, "has toggled quarters in " + town.getName() + " to be automatically sold when the owner is deleted by Towny", player.getLocation());
        } else {
            QuartersMessaging.sendSuccessMessage(player, "Quarters will no longer be set for sale when the owner is deleted by Towny");
            QuartersMessaging.sendCommandFeedbackToTown(town, player, "has toggled quarters in " + town.getName() + " to no longer be automatically sold when the owner is deleted by Towny", player.getLocation());
        }
    }
}
