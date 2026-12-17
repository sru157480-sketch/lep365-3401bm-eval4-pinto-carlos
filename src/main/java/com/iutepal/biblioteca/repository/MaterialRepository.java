package com.iutepal.biblioteca.repository;

import com.iutepal.biblioteca.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface MaterialRepository extends JpaRepository<Material, String>, JpaSpecificationExecutor<Material> {
    boolean existsByCodigoIgnoreCase(String codigo);
}
