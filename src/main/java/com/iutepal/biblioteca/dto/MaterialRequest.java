package com.iutepal.biblioteca.dto;

import com.iutepal.biblioteca.model.TipoMaterial;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MaterialRequest(
        @NotBlank(message = "El codigo es obligatorio")
        @Size(max = 20, message = "El codigo no debe superar 20 caracteres")
        String codigo,

        @NotNull(message = "El tipo es obligatorio")
        TipoMaterial tipo,

        @NotBlank(message = "El titulo es obligatorio")
        @Size(max = 200, message = "El titulo no debe superar 200 caracteres")
        String titulo,

        @NotNull(message = "El anio es obligatorio")
        @Min(value = 1000, message = "El anio debe ser valido")
        Integer anio,

        @NotNull(message = "Las paginas son obligatorias")
        @Min(value = 1, message = "Las paginas deben ser mayores a 0")
        Integer paginas,

        @Size(max = 120, message = "El autor no debe superar 120 caracteres")
        String autor,

        @Min(value = 1, message = "El numero debe ser mayor a 0")
        Integer numero,

        @Size(max = 50, message = "La periodicidad no debe superar 50 caracteres")
        String periodicidad,

        Boolean disponible
) {
}
