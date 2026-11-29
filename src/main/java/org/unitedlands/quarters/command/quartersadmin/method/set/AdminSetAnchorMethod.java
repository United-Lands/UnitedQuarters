package org.unitedlands.quarters.command.quartersadmin.method.set;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;

public class AdminSetAnchorMethod extends CommandMethod {

    public AdminSetAnchorMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.set.anchor");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        Location location = player.getLocation();
        quarter.setAnchor(location);
        quarter.save();

        QuartersMessaging.send(player, "player.set.anchor.success");
    }
}
