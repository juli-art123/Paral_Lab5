package ua.edu.nuos.paral_lab5.shared.adapter;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ua.edu.nuos.paral_lab5.shared.dto.WeatherDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WeatherDTOAdapter {
    public static JsonObject toJson(
            Integer id,
            Integer regionId,
            LocalDate date,
            int temperature,
            String precipitation) {
        JsonObject json = new JsonObject();
        if (id != null) {
            json.addProperty("id", id);
        }
        json.addProperty("regionId", regionId);
        JsonObject jsonDate = new JsonObject();
        jsonDate.addProperty("year", date.getYear());
        jsonDate.addProperty("month", date.getMonthValue());
        jsonDate.addProperty("day", date.getDayOfMonth());
        json.add("date", jsonDate);
        json.addProperty("temperature", temperature);
        json.addProperty("precipitation", precipitation);
        return json;
    }

    public static WeatherDTO fromJson(JsonObject weather) {
        Integer id = weather.get("id").getAsInt();
        String regionName = weather.get("regionName").getAsString();
        JsonObject jsonDate = weather.get("date").getAsJsonObject();
        LocalDate date = LocalDate.of(
                jsonDate.get("year").getAsInt(),
                jsonDate.get("month").getAsInt(),
                jsonDate.get("day").getAsInt()
        );
        int temperature = weather.get("temperature").getAsInt();
        String precipitation = weather.get("precipitation").getAsString();
        return new WeatherDTO(id, regionName, date, temperature, precipitation);
    }

    public static List<WeatherDTO> fromJson(JsonArray data) {
        List<WeatherDTO> res = new ArrayList<>();
        for (JsonElement element : data) {
            res.add(fromJson(element.getAsJsonObject()));
        }
        return res;
    }
}
