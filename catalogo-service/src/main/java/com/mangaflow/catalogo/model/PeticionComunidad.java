package com.mangaflow.catalogo.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "comunidad_peticiones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PeticionComunidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 600)
    private String descripcion;

    @Column(nullable = false, length = 100)
    private String autor;

    @Column(length = 300)
    private String imagen;

    @Column(nullable = false)
    private int votosSi;

    @Column(nullable = false)
    private int votosNo;

    @Transient
    private String miVoto;

    @Column(nullable = false, length = 30)
    private String fecha;

    @OneToMany(mappedBy = "peticion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    @Builder.Default
    private List<ComentarioPeticion> comentarios = new ArrayList<>();
}