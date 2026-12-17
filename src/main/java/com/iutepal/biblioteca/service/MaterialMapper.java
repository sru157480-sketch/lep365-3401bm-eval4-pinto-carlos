package com.iutepal.biblioteca.service;

import com.iutepal.biblioteca.dto.MaterialRequest;
import com.iutepal.biblioteca.dto.MaterialResponse;
import com.iutepal.biblioteca.model.Material;

public final class MaterialMapper {

    private MaterialMapper() {
    }

    public static Material toEntity(MaterialRequest request) {
        Material material = new Material();
        material.setCodigo(request.codigo().trim());
        material.setTipo(request.tipo());
        material.setTitulo(request.titulo().trim());
        material.setAnio(request.anio());
        material.setPaginas(request.paginas());
        material.setAutor(normalizarTexto(request.autor()));
        material.setNumero(request.numero());
        material.setPeriodicidad(normalizarTexto(request.periodicidad()));
        material.setDisponible(request.disponible());
        return material;
    }

    public static void actualizarEntidad(Material material, MaterialRequest request) {
        material.setTipo(request.tipo());
        material.setTitulo(request.titulo().trim());
        material.setAnio(request.anio());
        material.setPaginas(request.paginas());
        material.setAutor(normalizarTexto(request.autor()));
        material.setNumero(request.numero());
        material.setPeriodicidad(normalizarTexto(request.periodicidad()));
        material.setDisponible(request.disponible());
    }

    public static MaterialResponse toResponse(Material material) {
        return new MaterialResponse(
                material.getCodigo(),
                material.getTipo(),
                material.getTitulo(),
                material.getAnio(),
                material.getPaginas(),
                material.getAutor(),
                material.getNumero(),
                material.getPeriodicidad(),
                material.getDisponible()
        );
    }

    private static String normalizarTexto(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
