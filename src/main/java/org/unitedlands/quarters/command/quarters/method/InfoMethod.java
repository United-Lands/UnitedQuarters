package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.command.CommandSender;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.infoscreen.QuartersInfoScreen;

public class InfoMethod extends CommandMethod {

    public InfoMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.info");
    }

    @Override
    public void execute() {
        new QuartersInfoScreen(sender).send(sender);
    }
}
