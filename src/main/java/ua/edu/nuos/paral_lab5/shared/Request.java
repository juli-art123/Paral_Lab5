package ua.edu.nuos.paral_lab5.shared;

public enum Request {
    ALL_WEATHER("Вивести всі записи про погоду."),
    ALL_REGIONS("Вивести всі регіони."),
    ALL_RESIDENT_TYPES("Вивести всі типи жителів."),
    ADD_WEATHER("Додати запис про погоду."),
    ADD_REGION("Додати регіон."),
    ADD_RESIDENT_TYPE("Додати тип жителів."),
    UPDATE_WEATHER("Оновити запис про погоду."),
    DELETE_WEATHER("Видалити запис про погоду."),

    WEATHER_REGION("Вивести дані про погоду в заданому регіоні."),
    SNOW_AND_TEMPERATURE_REGION("Вивести дати, коли в заданому регіоні йшов сніг і температура була нижча за задану від’ємну."),
    LAST_WEEK_REGION_LANGUAGE("Вивести інформацію про погоду за минулий тиждень у регіонах, де жителі спілкуються заданою мовою."),
    LAST_WEEK_AVG_TEMPERATURE_REGION_AREA("Вивести середню температуру за минулий тиждень у регіонах з площею більшою за задану.");

    private final String description;

    Request(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}