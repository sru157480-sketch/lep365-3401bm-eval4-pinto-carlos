package com.iutepal.biblioteca.dto;

import com.iutepal.biblioteca.model.TipoMaterial;

public record MaterialResponse(
        String codigo,
        TipoMaterial tipo,
        String titulo,
        Integer anio,
        Integer paginas,
        String autor,
        Integer numero,
        String periodicidad,
        Boolean disponible
) {
}
