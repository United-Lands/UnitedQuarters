package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.QuarterType;

public class SetTypeMethod extends CommandMethod {

    public SetTypeMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.type", true);
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.isPlayerInSettlement(player)) throw new CommandMethodException("general-errors.quarter-not-in-your-settlement");

        QuarterType type;
        try {
            type = QuarterType.valueOf(getArgOrThrow(0, "player.set.type.missing-type").toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new CommandMethodException("player.set.type.invalid-type");
        }

        quarter.setType(type);
        quarter.save();

        QuartersMessaging.send(player, "player.set.type.success", quarter.getType().getCommonName());
    }
}
