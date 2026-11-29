package org.unitedlands.quarters.object.wrapper;

import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;
import org.unitedlands.quarters.object.entity.Cuboid;

public class CuboidSelection {

    private Location cornerOne;
    private Location cornerTwo;

    public @Nullable Cuboid getCuboid() {
        if (cornerOne == null || cornerTwo == null) return null;

        try {
            return new Cuboid(cornerOne, cornerTwo);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public void setCornerOne(Location location) {
        this.cornerOne = location;
    }

    public @Nullable Location getCornerOne() {
        return cornerOne;
    }

    public void setCornerTwo(Location location) {
        this.cornerTwo = location;
    }

    public @Nullable Location getCornerTwo() {
        return cornerTwo;
    }
}
