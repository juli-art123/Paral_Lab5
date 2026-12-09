package ua.edu.nuos.paral_lab5.server;

import com.google.gson.*;
import ua.edu.nuos.paral_lab5.server.model.Region;
import ua.edu.nuos.paral_lab5.server.model.ResidentType;
import ua.edu.nuos.paral_lab5.server.model.Weather;
import ua.edu.nuos.paral_lab5.server.repository.RegionRepository;
import ua.edu.nuos.paral_lab5.server.repository.ResidentTypeRepository;
import ua.edu.nuos.paral_lab5.server.repository.WeatherRepository;
import ua.edu.nuos.paral_lab5.shared.Request;
import ua.edu.nuos.paral_lab5.shared.dto.WeatherDTO;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ServerThread implements Runnable {
    private final Socket socket;
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, context) -> {
                JsonObject jsonDate = new JsonObject();
                jsonDate.addProperty("year", date.getYear());
                jsonDate.addProperty("month", date.getMonthValue());
                jsonDate.addProperty("day", date.getDayOfMonth());
                return jsonDate;
            }).create();
    private final WeatherRepository weatherRepository;
    private final RegionRepository regionRepository;
    private final ResidentTypeRepository residentTypeRepository;

    public ServerThread(Socket socket) {
        this(socket, new WeatherRepository(), new RegionRepository(), new ResidentTypeRepository());
    }

    ServerThread(
            Socket socket,
            WeatherRepository weatherRepository,
            RegionRepository regionRepository,
            ResidentTypeRepository residentTypeRepository
    ) {
        this.socket = socket;
        this.weatherRepository = weatherRepository;
        this.regionRepository = regionRepository;
        this.residentTypeRepository = residentTypeRepository;
    }

    @Override
    public void run() {
        System.out.println("Підключився клієнт " + socket.getInetAddress());
        System.out.println("З'єднання встановлено о " + LocalDateTime.now());
        System.out.println();
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        ) {
            String request;
            while ((request = in.readLine()) != null) {
                JsonObject json = gson.fromJson(request, JsonObject.class);
                String response = processRequest(json);
                out.println(response);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private String processRequest(JsonObject request) {
        try {
            Request operation = Request.valueOf(request.get("operation").getAsString());
            JsonObject params = request.has("params") && request.get("params").isJsonObject() ?
                    request.getAsJsonObject("params") : new JsonObject();
            Object res;
            switch (operation) {
                case ALL_WEATHER -> res = weatherRepository.findAll().stream()
                    .map(weather -> new WeatherDTO(
                            weather.getId(),
                            weather.getRegion().getName(),
                            weather.getDate(),
                            weather.getTemperature(),
                            weather.getPrecipitation()
                    )).toList();
                case ALL_REGIONS -> res = regionRepository.findAll();
                case ALL_RESIDENT_TYPES -> res = residentTypeRepository.findAll();
                case ADD_WEATHER -> {
                    Region region = regionRepository.findById(params.get("regionId").getAsInt());
                    LocalDate date = parseWeatherDate(params);
                    int temperature = params.get("temperature").getAsInt();
                    String precipitation = params.get("precipitation").getAsString();
                    res = weatherRepository.save(new Weather(null, region, date, temperature, precipitation));
                }
                case ADD_REGION -> {
                    String name = params.get("name").getAsString();
                    double area = params.get("area").getAsDouble();
                    ResidentType residentType = residentTypeRepository.findById(params.get("residentTypeId").getAsInt());
                    res = regionRepository.save(new Region(null, name, area, residentType));
                }
                case ADD_RESIDENT_TYPE -> res = residentTypeRepository.save(new ResidentType(
                        null,
                        params.get("name").getAsString(),
                        params.get("language").getAsString()));
                case UPDATE_WEATHER -> {
                    Integer id = params.get("id").getAsInt();
                    Region region = regionRepository.findById(params.get("regionId").getAsInt());
                    LocalDate date = parseWeatherDate(params);
                    int temperature = params.get("temperature").getAsInt();
                    String precipitation = params.get("precipitation").getAsString();
                    Weather updatedWeather = new Weather(id, region, date, temperature, precipitation);
                    res = weatherRepository.update(updatedWeather);
                }
                case DELETE_WEATHER -> {
                    JsonArray ids = params.get("ids").getAsJsonArray();
                    for (JsonElement id : ids) {
                        weatherRepository.deleteById(id.getAsInt());
                    }
                    res = true;
                }
                case WEATHER_REGION -> {
                    String regionName = params.get("regionName").getAsString();
                    res = weatherRepository.getWeatherByRegion(regionName);
                }
                case SNOW_AND_TEMPERATURE_REGION -> {
                    String regionName = params.get("regionName").getAsString();
                    int t = params.get("temperature").getAsInt();
                    res = weatherRepository.getSnowyColdDates(regionName, t);
                }
                case LAST_WEEK_REGION_LANGUAGE -> {
                    String language = params.get("language").getAsString();
                    res = weatherRepository.getWeatherByRegionLanguage(language);
                }
                case LAST_WEEK_AVG_TEMPERATURE_REGION_AREA -> {
                    double area =  params.get("area").getAsDouble();
                    res = weatherRepository.getAvgTemperatureByRegionAreaGreaterThan(area);
                }
                default -> {
                    JsonObject error = new JsonObject();
                    error.addProperty("success", false);
                    error.addProperty("message", "Невідомий запит");
                    return gson.toJson(error);
                }
            }
            JsonObject response = new JsonObject();
            response.addProperty("success", true);
            response.add("data", gson.toJsonTree(res));
            return gson.toJson(response);
        } catch (Exception e) {
            JsonObject error = new JsonObject();
            error.addProperty("success", false);
            error.addProperty("message", e.getMessage());
            return gson.toJson(error);
        }
    }

    private LocalDate parseWeatherDate(JsonObject params) {
        JsonObject jsonDate = params.get("date").getAsJsonObject();
        return LocalDate.of(
                jsonDate.get("year").getAsInt(),
                jsonDate.get("month").getAsInt(),
                jsonDate.get("day").getAsInt()
        );
    }
}
