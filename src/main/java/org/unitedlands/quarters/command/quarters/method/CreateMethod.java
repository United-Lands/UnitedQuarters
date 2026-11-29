package org.unitedlands.quarters.command.quarters.method;

import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.quarters.api.QuartersMessaging;
import org.unitedlands.quarters.api.manager.ConfigManager;
import org.unitedlands.quarters.api.manager.QuarterManager;
import org.unitedlands.quarters.api.manager.SelectionManager;
import org.unitedlands.quarters.object.base.CommandMethod;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.entity.Quarter;
import org.unitedlands.quarters.object.exception.CommandMethodException;
import org.unitedlands.quarters.object.state.CuboidValidity;
import org.unitedlands.unitedlands.classes.Citizen;
import org.unitedlands.unitedlands.classes.Settlement;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;

import java.util.List;

public class CreateMethod extends CommandMethod {

    public CreateMethod(CommandSender sender, String[] args) {
        super(sender, args, "quarters.command.quarters.create", true);
    }

    @SuppressWarnings("incomplete-switch")
    @Override
    public void execute() {
        Player player = getSenderAsPlayerOrThrow();

        SelectionManager sm = SelectionManager.getInstance();

        List<Cuboid> cuboids = sm.getCuboidsOrSelectionAsCuboid(player);
        if (cuboids.isEmpty()) throw new CommandMethodException("general-errors.no-selection");

        Settlement settlement = UnitedLandsDataManager.instance().getSettlement(cuboids.get(0).getCornerOne());
        if (settlement == null) throw new CommandMethodException("player.create.no-settlement");

        Citizen citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (!settlement.hasCitizen(citizen)) throw new CommandMethodException("player.create.not-your-settlement");

        for (Cuboid cuboid : cuboids) {
            CuboidValidity validity = cuboid.checkValidity();
            switch (validity) {
                case CONTAINS_WILDERNESS -> throw new CommandMethodException("player.create.contains-wilderness");
                case INTERSECTS -> throw new CommandMethodException("player.create.intersects");
                case SPANS_MULTIPLE_SETTLEMENTS -> throw new CommandMethodException("player.create.spans-multiple-settlements");
                case OUTSIDE_WORLD_BOUNDS -> throw new CommandMethodException("player.create.outside-world-bounds");
                case TOO_LARGE -> throw new CommandMethodException("player.create.too-large");
            }
        }

        List<Quarter> quarterList = QuarterManager.getInstance().getQuarters(settlement);
        int maxQuarters = ConfigManager.getMaxQuartersPerSettlement();
        if (maxQuarters > -1 && quarterList.size() == maxQuarters) throw new CommandMethodException("player.create.quarter-limit", settlement.getCleanName(), maxQuarters);

        Quarter quarter = new Quarter(settlement, cuboids, player.getUniqueId());

        int maxVolume = ConfigManager.getMaxQuarterVolume();
        if (maxVolume > -1 && quarter.getVolume() > maxVolume) throw new CommandMethodException("player.create.volume-limit", maxVolume);

        quarter.save();

        QuartersMessaging.send(player, "player.create.success");

        Location location = quarter.getFirstCornerOfFirstCuboid();

        sm.clearSelection(player);
        sm.clearCuboids(player);

        QuartersMessaging.sendCommandFeedbackToSettlement(settlement, player, location, "player.create.feedback");
    }
}
