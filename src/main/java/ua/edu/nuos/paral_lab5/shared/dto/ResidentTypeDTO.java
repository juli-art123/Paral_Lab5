package ua.edu.nuos.paral_lab5.shared.dto;

public record ResidentTypeDTO(Integer id, String name, String language) {
    @Override
    public String toString() {
        return name + " (" + language + ")";
    }
}
