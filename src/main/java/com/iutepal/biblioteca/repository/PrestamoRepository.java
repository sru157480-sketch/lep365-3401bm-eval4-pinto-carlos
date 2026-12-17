package com.iutepal.biblioteca.repository;

import com.iutepal.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    boolean existsByMaterialCodigoAndFechaDevolucionIsNull(String codigo);

    Optional<Prestamo> findFirstByMaterialCodigoAndFechaDevolucionIsNullOrderByFechaDesc(String codigo);

    long countByMaterialCodigo(String codigo);

    void deleteByMaterialCodigo(String codigo);

    @Query("SELECT p.material.autor AS autor, COUNT(p) AS cantidad " +
            "FROM Prestamo p " +
            "WHERE p.material.autor IS NOT NULL " +
            "GROUP BY p.material.autor " +
            "ORDER BY COUNT(p) DESC, p.material.autor ASC")
    List<AutorConteoProjection> topAutores();

    interface AutorConteoProjection {
        String getAutor();
        long getCantidad();
    }
}
