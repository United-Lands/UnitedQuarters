package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

public class SetAnchorMethod extends CommandMethod {

    public SetAnchorMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.anchor");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException("general-errors.no-quarter-permission");

        Location location = player.getLocation();
        quarter.setAnchor(location);
        quarter.save();

        QuartersMessaging.send(player, "player.set.anchor.success");
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, location, "player.set.anchor.feedback");
    }
}
