package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quarters.method.set.*;
import org.unitedlands.quarters.object.base.CommandArgument;

public class SetArgument extends CommandArgument {

    public SetArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.set");
    }

    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "anchor" -> new SetAnchorMethod(sender, args).execute();
            case "colour" -> new SetColourMethod(sender, args).execute();
            case "defaultsellprice" -> new SetDefaultSellPriceMethod(sender, args).execute();
            case "entrynotifications" -> new SetEntryNotificationsMethod(sender, args).execute();
            case "name" -> new SetNameMethod(sender, args).execute();
            case "owner" -> new SetOwnerMethod(sender, args).execute();
            case "particlesize" -> new SetParticleSizeMethod(sender, args).execute();
            case "perm" -> new SetPermMethod(sender, args).execute();
            case "type" -> new SetTypeMethod(sender, args).execute();
        }
    }
}
