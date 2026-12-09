package ua.edu.nuos.paral_lab5.shared.adapter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ua.edu.nuos.paral_lab5.shared.dto.AvgTemperatureByRegionAreaDTO;

import java.util.ArrayList;
import java.util.List;

public class AvgTemperatureByRegionAreaDTOAdapter {
    public static List<AvgTemperatureByRegionAreaDTO> fromJson(JsonArray data) {
        List<AvgTemperatureByRegionAreaDTO> res = new ArrayList<>();
        for (JsonElement element : data) {
            JsonObject object = element.getAsJsonObject();
            res.add(new AvgTemperatureByRegionAreaDTO(
                    object.get("regionName").getAsString(),
                    object.get("area").getAsDouble(),
                    object.get("avgTemperature").getAsDouble()
            ));
        }
        return res;
    }
}
