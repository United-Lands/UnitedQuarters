package org.unitedlands.quarters.command.quartersadmin.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.command.quartersadmin.method.reload.AdminReloadConfigMethod;
import org.unitedlands.quarters.object.base.CommandArgument;

public class ReloadArgument extends CommandArgument {

    public ReloadArgument(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.reload");
    }

    @Override
    protected void parseMethod(CommandSender sender, String method, String[] args) {
        switch (method) {
            case "config" -> new AdminReloadConfigMethod(sender, args).execute();
        }
    }
}
