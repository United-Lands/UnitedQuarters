package org.unitedlands.quarters.command.quartersadmin.method.trust;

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

public class AdminTrustAddMethod extends CommandMethod {

    public AdminTrustAddMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.trust.add");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        String targetResidentName = getArgOrThrow(0, "No player name provided");
        Citizen resident = UnitedLandsDataManager.instance().getCitizen(targetResidentName);

        if (resident == null) throw new CommandMethodException(StringConstants.SPECIFIED_PLAYER_DOES_NOT_EXIST);

        UUID uuid = resident.getUuid();
        List<UUID> trusted = quarter.getTrusted();
        if (!trusted.contains(uuid)) {
            trusted.add(resident.getUuid());

            quarter.setTrusted(trusted);
            quarter.save();

            QuartersMessaging.sendSuccessMessage(player, StringConstants.SPECIFIED_PLAYER_HAS_BEEN_ADDED_TO_THIS_QUARTERS_TRUSTED_LIST);
        } else {
            QuartersMessaging.sendErrorMessage(player, StringConstants.SPECIFIED_PLAYER_IS_ALREADY_TRUSTED_IN_THIS_QUARTER);
        }
    }
}
