package ua.edu.nuos.paral_lab5.shared.adapter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ua.edu.nuos.paral_lab5.shared.dto.ResidentTypeDTO;

import java.util.ArrayList;
import java.util.List;

public class ResidentTypeDTOAdapter {
    public static JsonObject toJson(String name, String language) {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("language", language);
        return json;
    }

    public static ResidentTypeDTO fromJson(JsonObject residentType) {
        return new ResidentTypeDTO(
                residentType.get("id").getAsInt(),
                residentType.get("name").getAsString(),
                residentType.get("language").getAsString()
        );
    }

    public static List<ResidentTypeDTO> fromJson(JsonArray data) {
        List<ResidentTypeDTO> res = new ArrayList<>();
        for (JsonElement element : data) {
            res.add(fromJson(element.getAsJsonObject()));
        }
        return res;
    }
}
