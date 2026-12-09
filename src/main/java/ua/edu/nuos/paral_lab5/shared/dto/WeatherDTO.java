package ua.edu.nuos.paral_lab5.shared.dto;

import java.time.LocalDate;

public record WeatherDTO(
        Integer id,
        String regionName,
        LocalDate date,
        int temperature,
        String precipitation
) {}
