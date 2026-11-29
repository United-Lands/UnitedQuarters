package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.infoscreen.QuarterInfoScreen;

public class HereMethod extends CommandMethod {

    public HereMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.here");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        Quarter quarter = getQuarterAtPlayerOrByUUIDOrThrow(player, getArgOrNull(0));

        new QuarterInfoScreen(quarter, player).send(player);
    }
}
