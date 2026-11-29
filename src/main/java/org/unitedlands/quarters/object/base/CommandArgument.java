package org.unitedlands.quarters.object.base;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.object.exception.CommandMethodException;

/**
 * Represents an intermediary command argument
 */
public abstract class CommandArgument extends CommandMethod {

    public CommandArgument(CommandSender sender, String[] args, String permission) {
        super(sender, args, permission);
    }

    public CommandArgument(CommandSender sender, String[] args, String permission, boolean hasMayorPermBypass) {
        super(sender, args, permission, hasMayorPermBypass);
    }

    @Override
    public void execute() {
        if (args.length == 0) throw new CommandMethodException("general-errors.missing-argument");
        parseMethod(sender, args[0].toLowerCase(), CommandMethod.removeFirstArgument(args));
    }

    protected abstract void parseMethod(CommandSender sender, String method, String[] args);
}
