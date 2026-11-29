package org.unitedlands.quarters.command.quartersadmin.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

import java.util.UUID;

public class AdminEvictMethod extends CommandMethod {

    public AdminEvictMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.evict");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        UUID owner = quarter.getOwner();
        if (owner == null) throw new CommandMethodException("general-errors.no-owner");

        quarter.setOwner(null);

        QuartersMessaging.send(player, "player.evict.success");
    }
}
