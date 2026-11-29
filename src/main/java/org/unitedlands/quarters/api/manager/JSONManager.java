package org.unitedlands.quarters.api.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.bukkit.Location;
import org.bukkit.World;
import org.unitedlands.quarters.api.event.PreBuildGsonEvent;
import org.unitedlands.quarters.object.adapter.*;
import org.unitedlands.quarters.object.entity.Cuboid;
import org.unitedlands.quarters.object.wrapper.QuarterPermissions;
import java.awt.*;

public final class JSONManager {

    private static JSONManager instance;
    private boolean isSetup = false;

    private Gson gson;

    private JSONManager() {}

    public static JSONManager getInstance() {
        if (instance == null) instance = new JSONManager();
        return instance;
    }

    private void setup() {
        GsonBuilder builder = new GsonBuilder()
                .enableComplexMapKeySerialization()
                .registerTypeAdapter(Color.class, new ColorTypeAdapter())
                .registerTypeAdapter(Cuboid.class, new CuboidTypeAdapter())
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .registerTypeAdapter(QuarterPermissions.class, new QuarterPermissionsTypeAdapter())
                .registerTypeAdapter(World.class, new WorldTypeAdapter());

        PreBuildGsonEvent event = new PreBuildGsonEvent(builder);
        event.callEvent();

        gson = builder.create();
    }

    /**
     * @return A Gson instance with type adapters and config settings for Quarters already registered
     */
    public Gson getGson() {
        if (!isSetup) {
            setup();
            isSetup = true;
        }

        return gson;
    }
}
