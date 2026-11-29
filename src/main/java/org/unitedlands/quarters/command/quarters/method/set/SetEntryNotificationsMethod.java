package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ResidentMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.EntryNotificationType;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class SetEntryNotificationsMethod extends CommandMethod {

    public SetEntryNotificationsMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.entrynotifications");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        EntryNotificationType type;
        try {
            type = EntryNotificationType.valueOf(getArgOrThrow(0, "No entry notification type provided").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new CommandMethodException("Invalid entry notification type provided");
        }

        Citizen resident = UnitedLandsDataManager.instance().getCitizen(player);
        if (resident == null) return;

        ResidentMetadataManager.getInstance().setEntryNotificationType(resident, type);

        QuartersMessaging.sendSuccessMessage(player, "Your entry notification type has been set to: " + type.getCommonName());
    }
}
