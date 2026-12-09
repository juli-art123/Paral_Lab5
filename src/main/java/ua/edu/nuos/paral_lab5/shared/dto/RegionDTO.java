package ua.edu.nuos.paral_lab5.shared.dto;

public record RegionDTO(Integer id, String name) {
    @Override
    public String toString() {
        return name;
    }
}
