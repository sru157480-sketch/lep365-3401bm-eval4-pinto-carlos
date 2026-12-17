package com.iutepal.biblioteca.dto;

import java.time.LocalDate;

public record PrestamoResponse(
        Long id,
        String materialCodigo,
        String materialTitulo,
        String usuario,
        LocalDate fecha,
        LocalDate fechaDevolucion
) {
}
