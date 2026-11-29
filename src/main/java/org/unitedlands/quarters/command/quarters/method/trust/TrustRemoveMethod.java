package org.unitedlands.quarters.command.quarters.method.trust;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.List;
import java.util.UUID;

public class TrustRemoveMethod extends CommandMethod {

    public TrustRemoveMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.trust.remove");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException(StringConstants.YOU_DO_NOT_HAVE_PERMISSION_TO_PERFORM_THIS_ACTION);

        String targetResidentName = getArgOrThrow(0, "No player name provided");
        Citizen resident = UnitedLandsDataManager.instance().getCitizen(targetResidentName);
        if (resident == null) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_DOES_NOT_EXIST);

        UUID uuid = resident.getUuid();
        List<UUID> trusted = quarter.getTrusted();
        if (trusted.contains(uuid)) {
            trusted.remove(uuid);

            quarter.setTrusted(trusted);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, StringConstants.SPECIFIED_PLAYER_HAS_BEEN_REMOVED_FROM_THIS_QUARTERS_TRUSTED_LIST);
            QuartersMessaging.sendCommandFeedbackToTown(quarter.getSettlement(), player, "has removed " + resident.getName() + " from a quarter's trusted list", player.getLocation());
            if (resident.getPlayer() != null) QuartersMessaging.sendInfoMessage(resident.getPlayer().getPlayer(), "You have been removed as trusted in a quarter", player.getLocation());
        } else {
            QuartersMessaging.sendErrorMessage(player, StringConstants.SPECIFIED_PLAYER_IS_NOT_TRUSTED_IN_THIS_QUARTER);
        }
    }
}
