package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quarters.method.selection.*;
import org.unitedlands.quarters.object.base.CommandArgument;

public class SelectionArgument extends CommandArgument {

    public SelectionArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.selection");
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "add" -> new SelectionAddMethod(sender, args).execute();
            case "clear" -> new SelectionClearMethod(sender, args).execute();
            case "copy" -> new SelectionCopyMethod(sender, args).execute();
            case "paste" -> new SelectionPasteMethod(sender, args).execute();
            case "remove" -> new SelectionRemoveMethod(sender, args).execute();
        }
    }
}
