package ua.edu.nuos.paral_lab5.server.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class Weather {
    private Integer id;
    private Region region;
    private LocalDate date;
    private int temperature;
    private String precipitation;
}