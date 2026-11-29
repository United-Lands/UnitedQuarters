package org.unitedlands.quarters.object.base;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.wrapper.StringConstants;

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
        if (args.length == 0) throw new CommandMethodException(StringConstants.A_REQUIRED_ARGUMENT_WAS_NOT_PROVIDED);
        parseMethod(sender, args[0].toLowerCase(), CommandMethod.removeFirstArgument(args));
    }

    protected abstract void parseMethod(CommandSender sender, String method, String[] args);
}
