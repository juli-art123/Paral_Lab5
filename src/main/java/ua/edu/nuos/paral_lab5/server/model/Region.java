package ua.edu.nuos.paral_lab5.server.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Region {
    private Integer id;
    private String name;
    private double area;
    private ResidentType residentType;
}