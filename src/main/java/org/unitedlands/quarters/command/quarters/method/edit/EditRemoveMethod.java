package org.unitedlands.quarters.command.quarters.method.edit;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;

import java.util.List;

public class EditRemoveMethod extends CommandMethod {

    public EditRemoveMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.edit.remove", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException(StringConstants.THIS_QUARTER_IS_NOT_PART_OF_YOUR_SETTLEMENT);

        Cuboid cuboid = quarter.getCuboidAtPlayer(player);
        List<Cuboid> cuboids = quarter.getCuboids();

        if (cuboids.size() == 1) throw new CommandMethodException("This cuboid is the only cuboid in this quarter, please use /q delete instead");

        cuboids.remove(cuboid);
        quarter.setCuboids(cuboids);
        quarter.save();

        QuartersMessaging.sendSuccessMessage(player, "Successfully removed the cuboid at your location");
        QuartersMessaging.sendCommandFeedbackToSettlement(quarter.getSettlement(), player, "has remove a cuboid from a quarter", player.getLocation());
    }
}
