package org.unitedlands.quarters.command.quartersadmin.method.reload;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.Quarters;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.registrars.messages.UnitedMessagesRegistrar;

public class AdminReloadConfigMethod extends CommandMethod {

    public AdminReloadConfigMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quartersadmin.reload.config");
    }

    @Override
    public void execute() {
        ConfigManager.getInstance().reload();
        UnitedMessagesRegistrar.reload(Quarters.getInstance());

        QuartersMessaging.send(sender, "admin.reload.success");
    }
}
