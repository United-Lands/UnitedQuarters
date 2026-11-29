package org.unitedlands.quarters.command.quarters.method.set;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;

import java.awt.*;

public class SetColourMethod extends CommandMethod {

    public SetColourMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set.colour");
    }

    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();
        Quarter quarter = getQuarterAtPlayerOrThrow(player);

        if (!quarter.hasBasicCommandPermissions(player)) throw new CommandMethodException("general-errors.no-quarter-permission");
        
        if (args.length == 0) throw new CommandMethodException("general-errors.missing-argument");

        Color colour = args[0].length() > 3 ? parseColourAsHex() : parseColourAsRGB();

        quarter.setColour(colour);
        quarter.save();

        QuartersMessaging.send(player, "player.set.colour.success");
    }

    private Color parseColourAsHex() {
        String arg = args[0];

        int hex;
        int length = arg.length();

        try {
            if (length < 6 || length >= 8) {
                throw new Exception();
            } else if (length == 6) {
                hex = Integer.parseInt(arg, 16);
            } else {
                if (arg.charAt(0) == '#') {
                    arg = arg.substring(1, 7);
                } else {
                    throw new Exception();
                }

                hex = Integer.parseInt(arg, 16);
            }
        } catch (Exception e) {
            throw new CommandMethodException("general-errors.invalid-number");
        }

        return new Color(hex);
    }

    private Color parseColourAsRGB() {
        try {
            int r = Integer.parseInt(getArgOrThrow(0, "player.set.colour.missing-red"));
            int g = Integer.parseInt(getArgOrThrow(1, "player.set.colour.missing-green"));
            int b = Integer.parseInt(getArgOrThrow(2, "player.set.colour.missing-blue"));

            return new Color(r, g, b);
        } catch (IllegalArgumentException e) {
            throw new CommandMethodException("general-errors.invalid-number");
        }
    }
}
