package com.iutepal.biblioteca;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iutepal.biblioteca.dto.MaterialRequest;
import com.iutepal.biblioteca.dto.PrestamoRequest;
import com.iutepal.biblioteca.model.TipoMaterial;
import com.iutepal.biblioteca.repository.MaterialRepository;
import com.iutepal.biblioteca.repository.PrestamoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MaterialApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @BeforeEach
    void limpiarBase() {
        prestamoRepository.deleteAll();
        materialRepository.deleteAll();
    }

    @Test
    void crearMaterial_devuelve201YLocation() throws Exception {
        MaterialRequest request = new MaterialRequest(
                "LIB-100", TipoMaterial.LIBRO, "El tunel", 1948, 160,
                "Ernesto Sabato", null, null, true);

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/materiales/LIB-100")))
                .andExpect(jsonPath("$.codigo", is("LIB-100")))
                .andExpect(jsonPath("$.tipo", is("LIBRO")))
                .andExpect(jsonPath("$.titulo", is("El tunel")))
                .andExpect(jsonPath("$.autor", is("Ernesto Sabato")))
                .andExpect(jsonPath("$.disponible", is(true)));
    }

    @Test
    void crearMaterialDuplicado_devuelve409() throws Exception {
        MaterialRequest request = new MaterialRequest(
                "LIB-100", TipoMaterial.LIBRO, "El tunel", 1948, 160,
                "Ernesto Sabato", null, null, true);

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.error", is("Conflict")))
                .andExpect(jsonPath("$.message", containsString("Ya existe")))
                .andExpect(jsonPath("$.path", is("/api/materiales")));
    }

    @Test
    void obtenerMaterialInexistente_devuelve404() throws Exception {
        mockMvc.perform(get("/api/materiales/NO-EXISTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.error", is("Not Found")))
                .andExpect(jsonPath("$.message", containsString("NO-EXISTE")))
                .andExpect(jsonPath("$.path", is("/api/materiales/NO-EXISTE")));
    }

    @Test
    void crearMaterialInvalido_devuelve400ConFieldErrors() throws Exception {
        // Libro sin autor y con titulo en blanco / paginas invalidas
        String body = """
                {
                  "codigo": "",
                  "tipo": "LIBRO",
                  "titulo": "",
                  "anio": 0,
                  "paginas": 0,
                  "autor": "",
                  "numero": null,
                  "periodicidad": null,
                  "disponible": true
                }
                """;

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", is("La solicitud contiene datos invalidos")))
                .andExpect(jsonPath("$.path", is("/api/materiales")))
                .andExpect(jsonPath("$.fieldErrors").isArray())
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("codigo")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("titulo")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("paginas")));
    }

    @Test
    void prestarLibro_devuelve200YCambiaDisponibilidad() throws Exception {
        crearLibro("LIB-200", "Rayuela", true);

        mockMvc.perform(post("/api/materiales/LIB-200/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PrestamoRequest("Carlos"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.materialCodigo", is("LIB-200")))
                .andExpect(jsonPath("$.usuario", is("Carlos")))
                .andExpect(jsonPath("$.fechaDevolucion").doesNotExist());

        mockMvc.perform(get("/api/materiales/LIB-200"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible", is(false)));
    }

    @Test
    void prestarLibroDosVeces_devuelve409() throws Exception {
        crearLibro("LIB-201", "Rayuela", true);

        mockMvc.perform(post("/api/materiales/LIB-201/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PrestamoRequest("Carlos"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/materiales/LIB-201/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PrestamoRequest("Ana"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("prestado")));
    }

    @Test
    void prestarRevista_devuelve409() throws Exception {
        MaterialRequest revista = new MaterialRequest(
                "REV-100", TipoMaterial.REVISTA, "National Geographic", 2023, 120,
                null, 45, "Mensual", null);

        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(revista)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/materiales/REV-100/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PrestamoRequest("Carlos"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("Solo los libros")));
    }

    @Test
    void eliminarLibroConPrestamoActivo_devuelve409() throws Exception {
        crearLibro("LIB-202", "Ficciones", true);

        mockMvc.perform(post("/api/materiales/LIB-202/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PrestamoRequest("Ana"))))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/materiales/LIB-202"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message", containsString("prestamo activo")));

        // sigue existiendo
        mockMvc.perform(get("/api/materiales/LIB-202"))
                .andExpect(status().isOk());
    }

    @Test
    void devolverLibro_devuelve200YQuedaDisponible() throws Exception {
        crearLibro("LIB-203", "El Aleph", true);

        mockMvc.perform(post("/api/materiales/LIB-203/prestamo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PrestamoRequest("Luis"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/materiales/LIB-203/devolucion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fechaDevolucion", notNullValue()));

        mockMvc.perform(get("/api/materiales/LIB-203"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponible", is(true)));
    }

    @Test
    void listarConFiltros_combinaTipoYAnioYTexto() throws Exception {
        crearLibro("LIB-300", "Cien años de soledad", 1967, "Gabriel García Márquez", true);
        crearLibro("LIB-301", "El Aleph", 1949, "Jorge Luis Borges", true);
        crearLibro("LIB-302", "Rayuela", 1963, "Julio Cortázar", true);
        crearRevista("REV-300", "National Geographic", 2023);

        mockMvc.perform(get("/api/materiales")
                        .param("tipo", "LIBRO")
                        .param("desde", "1960")
                        .param("hasta", "1970")
                        .param("q", "soledad"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].codigo", is("LIB-300")));
    }

    @Test
    void actualizarYEliminar_funcionan() throws Exception {
        crearLibro("LIB-400", "Libro viejo", true);

        MaterialRequest actualizado = new MaterialRequest(
                "LIB-400", TipoMaterial.LIBRO, "Libro nuevo", 2000, 250,
                "Autor Nuevo", null, null, true);

        mockMvc.perform(put("/api/materiales/LIB-400")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo", is("Libro nuevo")))
                .andExpect(jsonPath("$.anio", is(2000)));

        mockMvc.perform(delete("/api/materiales/LIB-400"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/materiales/LIB-400"))
                .andExpect(status().isNotFound());
    }

    @Test
    void resumen_devuelveTotalesYDisponibilidad() throws Exception {
        crearLibro("LIB-500", "A", 2000, "Autor Uno", true);
        crearLibro("LIB-501", "B", 2001, "Autor Uno", false);
        crearRevista("REV-500", "Revista X", 2024);

        mockMvc.perform(get("/api/reportes/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalMateriales", is(3)))
                .andExpect(jsonPath("$.totalPaginas", is(460)))
                .andExpect(jsonPath("$.disponibilidad.disponibles", is(1)))
                .andExpect(jsonPath("$.disponibilidad.prestados", is(1)))
                .andExpect(jsonPath("$.disponibilidad.noPrestables", is(1)))
                .andExpect(jsonPath("$.disponibilidad.porcentajePrestados", is(50.0)))
                .andExpect(jsonPath("$.topAutores").isArray());
    }

    private void crearLibro(String codigo, String titulo, boolean disponible) throws Exception {
        crearLibro(codigo, titulo, 2000, "Autor Test", disponible);
    }

    private void crearLibro(String codigo, String titulo, int anio, String autor, boolean disponible) throws Exception {
        MaterialRequest request = new MaterialRequest(
                codigo, TipoMaterial.LIBRO, titulo, anio, 200, autor, null, null, disponible);
        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    private void crearRevista(String codigo, String titulo, int anio) throws Exception {
        MaterialRequest request = new MaterialRequest(
                codigo, TipoMaterial.REVISTA, titulo, anio, 60, null, 1, "Mensual", null);
        mockMvc.perform(post("/api/materiales")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }
}
