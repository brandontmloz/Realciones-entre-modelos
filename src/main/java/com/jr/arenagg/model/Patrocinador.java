package com.jr.arenagg.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
public class Patrocinador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String nombre;
    private double aporte;

    // ACTIVIDAD 3: un patrocinador apoya a muchos equipos y un equipo tiene muchos patrocinadores.
    // La relación se escribe aquí (lado dueño) con la tabla intermedia patrocinador_equipo.
    @ManyToMany
    @JoinTable(
            name = "patrocinador_equipo",
            joinColumns = @JoinColumn(name = "patrocinador_id"),
            inverseJoinColumns = @JoinColumn(name = "equipo_id")
    )
    private List<Equipo> equipos = new ArrayList<>();
}
