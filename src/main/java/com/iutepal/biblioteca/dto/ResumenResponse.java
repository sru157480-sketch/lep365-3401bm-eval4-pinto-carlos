package com.iutepal.biblioteca.dto;

import java.util.List;

public record ResumenResponse(
        long totalMateriales,
        long totalPaginas,
        ResumenDisponibilidadResponse disponibilidad,
        List<AutorConteoResponse> topAutores
) {
}
