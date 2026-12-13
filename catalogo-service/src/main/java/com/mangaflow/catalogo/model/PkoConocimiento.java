package com.mangaflow.catalogo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pko_conocimiento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PkoConocimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String palabrasClave;

    @Column(nullable = false, length = 120)
    private String tema;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String respuesta;

    @Column(nullable = false)
    private int prioridad;
}