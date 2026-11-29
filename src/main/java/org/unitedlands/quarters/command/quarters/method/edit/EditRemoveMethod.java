package org.unitedlands.quarters.command.quarters.method.edit;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

import java.util.List;

public class EditRemoveMethod extends CommandMethod {

    public EditRemoveMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.edit.remove", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        Cuboid cuboid = quarter.getCuboidAtPlayer(player);
        List<Cuboid> cuboids = quarter.getCuboids();

        if (cuboids.size() == 1) throw new CommandMethodException("player.edit.remove.last-cuboid");

        cuboids.remove(cuboid);
        quarter.setCuboids(cuboids);
        quarter.save();

        QuartersMessaging.send(player, "player.edit.remove.success");
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, player.getLocation(), "player.edit.remove.feedback");
    }
}
