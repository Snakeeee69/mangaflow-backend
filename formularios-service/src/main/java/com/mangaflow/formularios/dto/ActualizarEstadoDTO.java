package com.mangaflow.formularios.dto;

import com.mangaflow.formularios.model.EstadoFormulario;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActualizarEstadoDTO {

    @NotNull(message = "El estado es obligatorio")
    private EstadoFormulario estado;

    private String respuestaAdmin;
}