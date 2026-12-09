package ua.edu.nuos.paral_lab5.shared.dto;

public record AvgTemperatureByRegionAreaDTO(
        String regionName,
        double area,
        double avgTemperature
) {}