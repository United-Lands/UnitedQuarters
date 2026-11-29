package org.unitedlands.quarters.command.quartersadmin.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quartersadmin.method.toggle.AdminToggleEmbassyMethod;
import org.unitedlands.quarters.object.base.CommandArgument;

public class AdminToggleArgument extends CommandArgument {

    public AdminToggleArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.toggle");
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "embassy" -> new AdminToggleEmbassyMethod(sender, args).execute();
        }
    }
}
