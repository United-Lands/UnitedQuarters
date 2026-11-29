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

public class TrustAddMethod extends CommandMethod {

    public TrustAddMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.trust.add");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException(StringConstants.YOU_DO_NOT_HAVE_PERMISSION_TO_PERFORM_THIS_ACTION);

        String targetCitizenName = getArgOrThrow(0, "No player name provided");
        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(targetCitizenName);
        if (citizen == null) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_DOES_NOT_EXIST);

        UUID uuid = citizen.getUuid();
        List<UUID> trusted = quarter.getTrusted();
        if (!trusted.contains(uuid)) {
            trusted.add(citizen.getUuid());

            quarter.setTrusted(trusted);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, StringConstants.SPECIFIED_PLAYER_HAS_BEEN_ADDED_TO_THIS_QUARTERS_TRUSTED_LIST);
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, "has added " + citizen.getName() + " to a quarter's trusted list", player.getLocation());
            if (citizen.getPlayer() != null) QuartersMessaging.sendInfoMessage(citizen.getPlayer().getPlayer(), "You have been trusted in a quarter", player.getLocation());
        } else {
            QuartersMessaging.sendErrorMessage(player, StringConstants.SPECIFIED_PLAYER_IS_ALREADY_TRUSTED_IN_THIS_QUARTER);
        }
    }
}
