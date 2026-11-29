package org.unitedlands.quarters.command.quarters.method.trust;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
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

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException("general-errors.no-quarter-permission");

        String targetCitizenName = getArgOrThrow(0, "general-errors.missing-player-name");
        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(targetCitizenName);
        if (citizen == null) throw new CommandMethodException("general-errors.player-not-found");

        UUID uuid = citizen.getUuid();
        List<UUID> trusted = quarter.getTrusted();
        if (trusted.contains(uuid)) {
            trusted.remove(uuid);

            quarter.setTrusted(trusted);
            quarter.save();

            QuartersMessaging.send(player, "player.trust.remove.success");
            QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.trust.remove.feedback", citizen.getName());
            if (citizen.getPlayer() != null && citizen.getPlayer().isOnline()) QuartersMessaging.sendInfoMessage(citizen.getPlayer(), player.getLocation(), "notifications.untrusted");
        } else {
            QuartersMessaging.send(player, "player.trust.remove.not-trusted");
        }
    }
}
