package org.unitedlands.quarters.command.quarters.method.trust;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

import java.util.List;
import java.util.UUID;

public class TrustClearMethod extends CommandMethod {

    public TrustClearMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.trust.clear");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException("general-errors.no-quarter-permission");

        List<UUID> trusted = quarter.getTrusted();
        trusted.clear();

        quarter.setTrusted(trusted);
        quarter.save();

        QuartersMessaging.send(player, "player.trust.clear.success");
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.trust.clear.feedback");
    }
}
