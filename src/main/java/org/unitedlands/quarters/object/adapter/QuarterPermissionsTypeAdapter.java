package org.unitedlands.quarters.object.adapter;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import org.unitedlands.quarters.object.wrapper.QuarterPermissions;
import org.unitedlands.unitedlands.classes.LocationMembership;
import org.unitedlands.unitedlands.classes.PermissionType;

public class QuarterPermissionsTypeAdapter implements JsonSerializer<QuarterPermissions>, JsonDeserializer<QuarterPermissions> {

    private static final Map<String, List<PermissionType>> LEGACY_ACTION_TYPES = Map.of(
            "BUILD", List.of(PermissionType.PLACE),
            "DESTROY", List.of(PermissionType.BREAK),
            "SWITCH", List.of(PermissionType.SWITCH, PermissionType.CONTAINER, PermissionType.INTERACT),
            "ITEM_USE", List.of(PermissionType.BLOCK_USE)
    );

    private static final Map<String, Integer> LEGACY_PERM_LEVELS = Map.of(
            "RESIDENT", LocationMembership.SETTLEMENT_RESIDENT,
            "NATION", LocationMembership.REGION_RESIDENT | LocationMembership.COUNTRY_RESIDENT,
            "OUTSIDER", LocationMembership.FOREIGNER
    );

    @Override
    public JsonElement serialize(QuarterPermissions src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject jsonObject = new JsonObject();

        for (PermissionType type : PermissionType.values()) {
            jsonObject.addProperty(type.name(), src.getPermissions(type));
        }

        return jsonObject;
    }

    @Override
    public QuarterPermissions deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
        QuarterPermissions permissions = new QuarterPermissions();
        if (json == null || !json.isJsonObject()) return permissions;

        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                readLegacyEntry(permissions, entry.getKey(), value.getAsJsonObject());
            } else if (value.isJsonPrimitive()) {
                PermissionType type = parsePermissionType(entry.getKey());
                if (type != null) permissions.setPermissions(type, value.getAsInt());
            }
        }

        return permissions;
    }

    private void readLegacyEntry(QuarterPermissions permissions, String legacyActionType, JsonObject legacyPerms) {
        List<PermissionType> types = LEGACY_ACTION_TYPES.get(legacyActionType);
        if (types == null) return;

        int membership = LocationMembership.UNSET;
        for (Map.Entry<String, JsonElement> entry : legacyPerms.entrySet()) {
            Integer level = LEGACY_PERM_LEVELS.get(entry.getKey());
            if (level != null && entry.getValue().getAsBoolean()) membership |= level;
        }

        for (PermissionType type : types) {
            permissions.setPermissions(type, membership);
        }
    }

    private PermissionType parsePermissionType(String name) {
        try {
            return PermissionType.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
