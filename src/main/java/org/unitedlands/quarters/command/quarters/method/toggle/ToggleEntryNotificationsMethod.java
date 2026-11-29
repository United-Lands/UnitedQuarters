package org.unitedlands.quarters.command.quarters.method.toggle;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.CitizenMetadataManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

public class ToggleEntryNotificationsMethod extends CommandMethod {

    public ToggleEntryNotificationsMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.toggle.entrynotifications");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) return;

        CitizenMetadataManager cmm = CitizenMetadataManager.getInstance();
        boolean hasEntryNotifications = cmm.hasEntryNotifications(citizen);

        cmm.setHasEntryNotifications(citizen, !hasEntryNotifications);

        if (hasEntryNotifications) {
            QuartersMessaging.sendSuccessMessage(player, "Successfully disabled entry notifications");
        } else {
            QuartersMessaging.sendSuccessMessage(player, "Successfully enabled entry notifications");
        }
    }
}
