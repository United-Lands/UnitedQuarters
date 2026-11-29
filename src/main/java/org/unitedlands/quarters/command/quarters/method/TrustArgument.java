package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quarters.method.trust.TrustAddMethod;
import org.unitedlands.quarters.command.quarters.method.trust.TrustClearMethod;
import org.unitedlands.quarters.command.quarters.method.trust.TrustRemoveMethod;
import org.unitedlands.quarters.object.base.CommandArgument;

public class TrustArgument extends CommandArgument {

    public TrustArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.trust");
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "add" -> new TrustAddMethod(sender, args).execute();
            case "clear" -> new TrustClearMethod(sender, args).execute();
            case "remove" -> new TrustRemoveMethod(sender, args).execute();
        }
    }
}
