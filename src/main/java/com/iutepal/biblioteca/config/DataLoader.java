package com.iutepal.biblioteca.config;

import com.iutepal.biblioteca.model.Material;
import com.iutepal.biblioteca.model.Prestamo;
import com.iutepal.biblioteca.model.TipoMaterial;
import com.iutepal.biblioteca.repository.MaterialRepository;
import com.iutepal.biblioteca.repository.PrestamoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner cargarDatosIniciales(MaterialRepository materialRepository,
                                           PrestamoRepository prestamoRepository) {
        return args -> {
            if (materialRepository.count() > 0) {
                return;
            }

            Material lib001 = new Material("LIB-001", TipoMaterial.LIBRO, "Cien años de soledad", 1967, 471,
                    "Gabriel García Márquez", null, null, false);
            Material lib002 = new Material("LIB-002", TipoMaterial.LIBRO, "El amor en los tiempos del cólera", 1985, 368,
                    "Gabriel García Márquez", null, null, true);
            Material lib003 = new Material("LIB-003", TipoMaterial.LIBRO, "Crónica de una muerte anunciada", 1981, 120,
                    "Gabriel García Márquez", null, null, false);
            Material lib004 = new Material("LIB-004", TipoMaterial.LIBRO, "La casa de los espíritus", 1982, 433,
                    "Isabel Allende", null, null, true);
            Material lib005 = new Material("LIB-005", TipoMaterial.LIBRO, "Eva Luna", 1987, 360,
                    "Isabel Allende", null, null, true);
            Material lib006 = new Material("LIB-006", TipoMaterial.LIBRO, "Rayuela", 1963, 600,
                    "Julio Cortázar", null, null, false);
            Material lib007 = new Material("LIB-007", TipoMaterial.LIBRO, "Ficciones", 1944, 174,
                    "Jorge Luis Borges", null, null, true);
            Material lib008 = new Material("LIB-008", TipoMaterial.LIBRO, "El Aleph", 1949, 146,
                    "Jorge Luis Borges", null, null, true);
            Material lib009 = new Material("LIB-009", TipoMaterial.LIBRO, "Pedagogía del oprimido", 1968, 240,
                    "Paulo Freire", null, null, true);
            Material lib010 = new Material("LIB-010", TipoMaterial.LIBRO, "Los ríos profundos", 1958, 320,
                    "José María Arguedas", null, null, true);

            Material rev001 = new Material("REV-001", TipoMaterial.REVISTA, "Revista Semana", 2024, 80,
                    null, 1500, "Semanal", null);
            Material rev002 = new Material("REV-002", TipoMaterial.REVISTA, "National Geographic", 2023, 120,
                    null, 45, "Mensual", null);
            Material rev003 = new Material("REV-003", TipoMaterial.REVISTA, "Muy Interesante", 2022, 100,
                    null, 388, "Mensual", null);
            Material rev004 = new Material("REV-004", TipoMaterial.REVISTA, "Revista Credencial", 2021, 90,
                    null, 300, "Mensual", null);
            Material rev005 = new Material("REV-005", TipoMaterial.REVISTA, "Ciencia Hoy", 2020, 70,
                    null, 12, "Bimestral", null);

            materialRepository.saveAll(List.of(
                    lib001, lib002, lib003, lib004, lib005, lib006, lib007, lib008, lib009, lib010,
                    rev001, rev002, rev003, rev004, rev005
            ));

            // Prestamos iniciales coherentes con la disponibilidad
            prestamoRepository.saveAll(List.of(
                    new Prestamo(lib001, "Ana", LocalDate.now().minusDays(10), null),
                    new Prestamo(lib003, "Luis", LocalDate.now().minusDays(7), null),
                    new Prestamo(lib006, "Marta", LocalDate.now().minusDays(3), null),
                    new Prestamo(lib002, "Ana", LocalDate.now().minusDays(30), LocalDate.now().minusDays(20)),
                    new Prestamo(lib004, "Luis", LocalDate.now().minusDays(25), LocalDate.now().minusDays(15)),
                    new Prestamo(lib009, "Carlos", LocalDate.now().minusDays(15), LocalDate.now().minusDays(5))
            ));
        };
    }
}
