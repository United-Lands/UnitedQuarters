package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quarters.method.edit.EditAddSelectionMethod;
import org.unitedlands.quarters.command.quarters.method.edit.EditRemoveMethod;
import org.unitedlands.quarters.object.base.CommandArgument;

public class EditArgument extends CommandArgument {

    public EditArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.edit");
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "addselection" -> new EditAddSelectionMethod(sender, args).execute();
            case "remove" -> new EditRemoveMethod(sender, args).execute();
        }
    }
}
