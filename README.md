# Evaluación 4 — API REST de la biblioteca

- **Nombre:** Carlos Sair Pinto Páez
- **Cédula:** 32135266
- **Materia:** LEP365 — Lenguaje de Programación III
- **Sección:** 3401BM Remedial
- **Evaluación:** Unidad 4 — API REST de la biblioteca
- **Video:** https://youtu.be/3tsjRN0GYjw

## Cómo ejecutar

Requisitos: Java 23+ y Maven.

```bash
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

Para ejecutar las pruebas:

```bash
mvn test
```

## Base de datos

- H2 en archivo: `./data/biblioteca` (se crea al ejecutar).
- Configuración principal: `src/main/resources/application.properties` con `spring.jpa.hibernate.ddl-auto=update` (no se usa `create-drop` en la ejecución normal).
- Datos iniciales: se cargan con `CommandLineRunner` (`DataLoader`) solo si la tabla `materiales` está vacía (los 15 materiales del dataset de la unidad 3 + préstamos de ejemplo).
- Pruebas: usan H2 en memoria (`src/test/resources/application.properties`, `create-drop`).

## Endpoints

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| `GET` | `/api/materiales` | Lista materiales (filtros opcionales) | 200 |
| `GET` | `/api/materiales/{codigo}` | Consulta un material por código | 200 / 404 |
| `POST` | `/api/materiales` | Crea un material | 201 + `Location` / 400 / 409 |
| `PUT` | `/api/materiales/{codigo}` | Actualiza un material | 200 / 400 / 404 |
| `DELETE` | `/api/materiales/{codigo}` | Elimina un material | 204 / 404 / 409 |
| `POST` | `/api/materiales/{codigo}/prestamo` | Registra un préstamo | 200 / 404 / 409 |
| `POST` | `/api/materiales/{codigo}/devolucion` | Registra una devolución | 200 / 404 / 409 |
| `GET` | `/api/reportes/resumen` | Resumen de la biblioteca | 200 |

### Filtros de `GET /api/materiales`

Se pueden combinar:

- `tipo`: `LIBRO` o `REVISTA`
- `desde`: año mínimo (inclusive)
- `hasta`: año máximo (inclusive)
- `q`: texto contenido en título o autor (sin distinción de mayúsculas)
- `disponible`: `true` o `false`

Ejemplo:

```bash
curl "http://localhost:8080/api/materiales?tipo=LIBRO&desde=1960&hasta=1990&q=soledad"
```

## Ejemplos curl

> **En Windows PowerShell 5.1**, `curl` es un alias de `Invoke-WebRequest`. Usá `curl.exe` y agregá `--%` en los comandos con cuerpo JSON, con las comillas escapadas como `\"`. Ejemplo:
>
> ```powershell
> curl.exe --% -i -X POST http://localhost:8080/api/materiales -H "Content-Type: application/json" -d "{\"codigo\":\"LIB-100\",\"tipo\":\"LIBRO\",\"titulo\":\"El tunel\",\"anio\":1948,\"paginas\":160,\"autor\":\"Ernesto Sabato\",\"disponible\":true}"
> ```
>
> En Linux, macOS o Git Bash alcanza con `curl` como aparece en los ejemplos de abajo.

### Listar

```bash
curl http://localhost:8080/api/materiales
```

### Consultar por código

```bash
curl http://localhost:8080/api/materiales/LIB-001
```

### Crear libro

```bash
curl -i -X POST http://localhost:8080/api/materiales \
  -H "Content-Type: application/json" \
  -d "{\"codigo\":\"LIB-100\",\"tipo\":\"LIBRO\",\"titulo\":\"El tunel\",\"anio\":1948,\"paginas\":160,\"autor\":\"Ernesto Sabato\",\"disponible\":true}"
```

### Crear revista

```bash
curl -i -X POST http://localhost:8080/api/materiales \
  -H "Content-Type: application/json" \
  -d "{\"codigo\":\"REV-100\",\"tipo\":\"REVISTA\",\"titulo\":\"Investigacion y Desarrollo\",\"anio\":2024,\"paginas\":90,\"numero\":12,\"periodicidad\":\"Mensual\"}"
```

### Actualizar

```bash
curl -X PUT http://localhost:8080/api/materiales/LIB-100 \
  -H "Content-Type: application/json" \
  -d "{\"codigo\":\"LIB-100\",\"tipo\":\"LIBRO\",\"titulo\":\"El tunel (edicion revisada)\",\"anio\":1948,\"paginas\":180,\"autor\":\"Ernesto Sabato\",\"disponible\":true}"
```

### Prestar

```bash
curl -X POST http://localhost:8080/api/materiales/LIB-100/prestamo \
  -H "Content-Type: application/json" \
  -d "{\"usuario\":\"Carlos\"}"
```

### Devolver

```bash
curl -X POST http://localhost:8080/api/materiales/LIB-100/devolucion
```

### Eliminar

```bash
curl -i -X DELETE http://localhost:8080/api/materiales/LIB-100
```

### Resumen

```bash
curl http://localhost:8080/api/reportes/resumen
```

### Ejemplos de errores

**400 — validación (faltan campos obligatorios):**

```bash
curl -i -X POST http://localhost:8080/api/materiales \
  -H "Content-Type: application/json" \
  -d "{\"codigo\":\"\",\"tipo\":\"LIBRO\",\"titulo\":\"\",\"anio\":0,\"paginas\":0}"
```

**404 — material inexistente:**

```bash
curl -i http://localhost:8080/api/materiales/NO-EXISTE
```

**409 — código duplicado / conflicto de negocio:**

```bash
curl -i -X POST http://localhost:8080/api/materiales \
  -H "Content-Type: application/json" \
  -d "{\"codigo\":\"LIB-001\",\"tipo\":\"LIBRO\",\"titulo\":\"Duplicado\",\"anio\":2000,\"paginas\":100,\"autor\":\"Autor\",\"disponible\":true}"
```

## Diseño

### Punto de partida

El proyecto no tiene una plantilla base: se creó desde cero con Spring Boot + Maven, pero **parte del dominio de la Unidad 3**. Se reutilizan los conceptos de `Material`, `Libro` y `Revista` (ahora unificados en la entidad plana `Material` con el enum `TipoMaterial`), el campo `disponible`, la lógica de préstamo y el dataset de 15 materiales (`10` libros y `5` revistas). La persistencia en archivos de la Unidad 3 se sustituye por JPA/H2, según pide el enunciado de esta unidad.

### Capas

- `controller`: recibe HTTP y delega al servicio (`MaterialController`, `ReporteController`). Sin lógica de negocio.
- `service`: reglas de negocio, validaciones de dominio, transacciones y mapeo (`MaterialService`, `MaterialMapper`).
- `repository`: acceso a datos con Spring Data JPA (`MaterialRepository`, `PrestamoRepository`).
- `dto`: records de entrada/salida (`MaterialRequest`, `MaterialResponse`, `PrestamoRequest`, `PrestamoResponse`, `ResumenResponse`, `ErrorResponse`).
- `model`: entidades JPA (`Material`, `Prestamo`, `TipoMaterial`).
- `exception`: excepciones de negocio y `GlobalExceptionHandler` (`@RestControllerAdvice`).
- `config`: carga inicial de datos (`DataLoader`).

La inyección se hace por constructor.

### JPA

- `Material` es una entidad `@Entity` mapeada a la tabla `materiales`, con `@Id` en `codigo` y `tipo` como `@Enumerated(EnumType.STRING)`.
- `Prestamo` es una entidad mapeada a `prestamos`, con `@Id` autogenerado (`@GeneratedValue`) y relación `@ManyToOne` hacia `Material` (`@JoinColumn material_codigo`).
- Repositorios: `JpaRepository` y `JpaSpecificationExecutor` para combinar filtros dinámicos.
- Las operaciones que modifican datos usan `@Transactional`.

### DTOs y validación

- No se exponen entidades JPA: los controladores reciben/devuelven DTOs (`record`).
- Bean Validation valida formato en entrada (`@NotBlank`, `@NotNull`, `@Min`, `@Size`) con `@Valid`.
- Las reglas de negocio se validan en el servicio: libro requiere autor; revista requiere número y periodicidad; no se presta una revista; no se presta dos veces; no se elimina con préstamo activo.

### Errores

`GlobalExceptionHandler` devuelve un JSON uniforme:

```json
{
  "timestamp": "2026-12-16T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "La solicitud contiene datos invalidos",
  "path": "/api/materiales",
  "fieldErrors": [
    {"field": "titulo", "message": "El titulo es obligatorio"}
  ]
}
```

Códigos usados: `200`, `201`, `204`, `400`, `404`, `409`.

## Pruebas

Pruebas de integración con `@SpringBootTest` + MockMvc y H2 en memoria.

| Prueba | Resultado esperado |
|---|---|
| Crear material válido | 201 + `Location` + cuerpo del material |
| Crear material con código duplicado | 409 + error uniforme |
| Consultar material inexistente | 404 + error uniforme |
| Crear material inválido | 400 + `fieldErrors` |
| Prestar libro disponible | 200 y disponibilidad cambia a `false` |
| Prestar libro dos veces | 409 |
| Prestar una revista | 409 |
| Eliminar libro con préstamo activo | 409 y el material sigue existiendo |
| Devolver libro | 200 y disponibilidad vuelve a `true` |
| Listar con filtros combinados (`tipo`, `desde`, `hasta`, `q`) | 200 y solo los materiales que cumplen |
| Actualizar y eliminar | 200 al actualizar, 204 al eliminar, 404 luego |
| Resumen | 200 con totales, disponibilidad y top de autores |
