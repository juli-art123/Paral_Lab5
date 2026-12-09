package ua.edu.nuos.paral_lab5.shared.adapter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ua.edu.nuos.paral_lab5.shared.dto.RegionDTO;

import java.util.ArrayList;
import java.util.List;

public class RegionDTOAdapter {
    public static JsonObject toJson(Integer id, String name, double area, Integer residentTypeId) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("name", name);
        json.addProperty("area", area);
        json.addProperty("residentTypeId", residentTypeId);
        return json;
    }

    public static RegionDTO fromJson(JsonObject region) {
        return new RegionDTO(
                region.get("id").getAsInt(),
                region.get("name").getAsString()
        );
    }

    public static List<RegionDTO> fromJson(JsonArray data) {
        List<RegionDTO> res = new ArrayList<>();
        for (JsonElement element : data) {
            res.add(fromJson(element.getAsJsonObject()));
        }
        return res;
    }
}
