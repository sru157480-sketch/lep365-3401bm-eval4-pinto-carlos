package com.iutepal.biblioteca.dto;

import java.util.List;

public record ResumenDisponibilidadResponse(
        long disponibles,
        long prestados,
        long noPrestables,
        double porcentajePrestados
) {
}
