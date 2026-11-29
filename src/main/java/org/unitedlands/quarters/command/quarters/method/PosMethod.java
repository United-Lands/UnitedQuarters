package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.SelectionType;

public class PosMethod extends CommandMethod {

    public PosMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.pos");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        String arg = getArgOrThrow(0, "player.pos.missing-position");

        SelectionType type = switch (arg) {
            case "one" -> SelectionType.LEFT;
            case "two" -> SelectionType.RIGHT;
            default -> throw new CommandMethodException("general-errors.invalid-argument", QuartersMessaging.escape(arg));
        };

        int adjustX = parseArgumentToInt(1);
        int adjustY = parseArgumentToInt(2);
        int adjustZ = parseArgumentToInt(3);

        Location location = player.getLocation();
        location.add(adjustX, adjustY, adjustZ);

        SelectionManager sm = SelectionManager.getInstance();

        if (!sm.isLocationInsideWorldBounds(location)) {
            throw new CommandMethodException("general-errors.invalid-number");
        }

        sm.selectPosition(player, location, type);

        sm.sendSelectedPosition(player, type, location);
    }

    private int parseArgumentToInt(int index) {
        final String arg = getArgOrDefault(index, "0");

        try {
            return Integer.parseInt(arg);
        } catch (NumberFormatException e) {
            throw new CommandMethodException("general-errors.invalid-argument", QuartersMessaging.escape(arg));
        }
    }
}
