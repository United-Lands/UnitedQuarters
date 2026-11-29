package org.unitedlands.quarters.api.event;

import org.bukkit.Bukkit;
import org.unitedlands.quarters.object.base.QuartersEvent;

import com.google.gson.GsonBuilder;

public class PreBuildGsonEvent extends QuartersEvent {

    private final GsonBuilder builder;

    public PreBuildGsonEvent(GsonBuilder builder) {
        super(!Bukkit.isPrimaryThread());
        this.builder = builder;
    }

    public GsonBuilder getBuilder() {
        return builder;
    }
}
