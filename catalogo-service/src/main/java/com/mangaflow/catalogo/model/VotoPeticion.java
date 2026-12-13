package com.mangaflow.catalogo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "comunidad_votos", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"peticion_id", "persona_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VotoPeticion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "peticion_id", nullable = false)
    private Long peticionId;

    @Column(name = "persona_id", nullable = false)
    private Long personaId;

    @Column(nullable = false, length = 10)
    private String tipo;
}