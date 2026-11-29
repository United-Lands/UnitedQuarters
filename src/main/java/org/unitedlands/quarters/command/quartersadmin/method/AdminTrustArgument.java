package org.unitedlands.quarters.command.quartersadmin.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quartersadmin.method.trust.AdminTrustAddMethod;
import org.unitedlands.quarters.command.quartersadmin.method.trust.AdminTrustClearMethod;
import org.unitedlands.quarters.command.quartersadmin.method.trust.AdminTrustRemoveMethod;
import org.unitedlands.quarters.object.base.CommandArgument;

public class AdminTrustArgument extends CommandArgument {

    public AdminTrustArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.trust");
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "add" -> new AdminTrustAddMethod(sender, args).execute();
            case "clear" -> new AdminTrustClearMethod(sender, args).execute();
            case "remove" -> new AdminTrustRemoveMethod(sender, args).execute();
        }
    }
}
