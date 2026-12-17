package com.iutepal.biblioteca.service;

import com.iutepal.biblioteca.dto.AutorConteoResponse;
import com.iutepal.biblioteca.dto.MaterialRequest;
import com.iutepal.biblioteca.dto.MaterialResponse;
import com.iutepal.biblioteca.dto.PrestamoRequest;
import com.iutepal.biblioteca.dto.PrestamoResponse;
import com.iutepal.biblioteca.dto.ResumenDisponibilidadResponse;
import com.iutepal.biblioteca.dto.ResumenResponse;
import com.iutepal.biblioteca.exception.BadRequestException;
import com.iutepal.biblioteca.exception.ConflictException;
import com.iutepal.biblioteca.exception.ResourceNotFoundException;
import com.iutepal.biblioteca.model.Material;
import com.iutepal.biblioteca.model.Prestamo;
import com.iutepal.biblioteca.model.TipoMaterial;
import com.iutepal.biblioteca.repository.MaterialRepository;
import com.iutepal.biblioteca.repository.PrestamoRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final PrestamoRepository prestamoRepository;

    public MaterialService(MaterialRepository materialRepository, PrestamoRepository prestamoRepository) {
        this.materialRepository = materialRepository;
        this.prestamoRepository = prestamoRepository;
    }

    @Transactional(readOnly = true)
    public List<MaterialResponse> listar(TipoMaterial tipo, Integer desde, Integer hasta, String q, Boolean disponible) {
        validarRangoAnios(desde, hasta);
        Specification<Material> spec = construirSpecification(tipo, desde, hasta, q, disponible);
        return materialRepository.findAll(spec).stream()
                .sorted((a, b) -> a.getCodigo().compareToIgnoreCase(b.getCodigo()))
                .map(MaterialMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MaterialResponse obtenerPorCodigo(String codigo) {
        Material material = buscarMaterial(codigo);
        return MaterialMapper.toResponse(material);
    }

    @Transactional
    public MaterialResponse crear(MaterialRequest request) {
        validarReglasNegocio(request);
        String codigo = request.codigo().trim();
        if (materialRepository.existsById(codigo)) {
            throw new ConflictException("Ya existe un material con el codigo: " + codigo);
        }
        Material material = MaterialMapper.toEntity(request);
        aplicarDisponibilidadPorTipo(material);
        Material guardado = materialRepository.save(material);
        return MaterialMapper.toResponse(guardado);
    }

    @Transactional
    public MaterialResponse actualizar(String codigo, MaterialRequest request) {
        validarReglasNegocio(request);
        Material existente = buscarMaterial(codigo);

        String codigoRequest = request.codigo().trim();
        if (!existente.getCodigo().equalsIgnoreCase(codigoRequest)) {
            throw new BadRequestException("El codigo del cuerpo no coincide con el codigo de la ruta");
        }

        if (existente.getTipo() == TipoMaterial.LIBRO
                && request.tipo() == TipoMaterial.REVISTA
                && prestamoRepository.existsByMaterialCodigoAndFechaDevolucionIsNull(existente.getCodigo())) {
            throw new ConflictException("No se puede cambiar a revista un libro con prestamo activo");
        }

        MaterialMapper.actualizarEntidad(existente, request);
        aplicarDisponibilidadPorTipo(existente);
        Material guardado = materialRepository.save(existente);
        return MaterialMapper.toResponse(guardado);
    }

    @Transactional
    public void eliminar(String codigo) {
        Material material = buscarMaterial(codigo);
        if (prestamoRepository.existsByMaterialCodigoAndFechaDevolucionIsNull(material.getCodigo())) {
            throw new ConflictException("No se puede eliminar un material con prestamo activo");
        }
        prestamoRepository.deleteByMaterialCodigo(material.getCodigo());
        materialRepository.delete(material);
    }

    @Transactional
    public PrestamoResponse prestar(String codigo, PrestamoRequest request) {
        Material material = buscarMaterial(codigo);
        if (material.getTipo() != TipoMaterial.LIBRO) {
            throw new ConflictException("Solo los libros se pueden prestar");
        }
        if (Boolean.FALSE.equals(material.getDisponible())) {
            throw new ConflictException("El libro ya se encuentra prestado");
        }
        if (prestamoRepository.existsByMaterialCodigoAndFechaDevolucionIsNull(material.getCodigo())) {
            throw new ConflictException("El libro ya tiene un prestamo activo");
        }

        material.setDisponible(false);
        materialRepository.save(material);

        Prestamo prestamo = new Prestamo(material, request.usuario().trim(), LocalDate.now(), null);
        Prestamo guardado = prestamoRepository.save(prestamo);
        return toPrestamoResponse(guardado);
    }

    @Transactional
    public PrestamoResponse devolver(String codigo) {
        Material material = buscarMaterial(codigo);
        if (material.getTipo() != TipoMaterial.LIBRO) {
            throw new ConflictException("Solo los libros se pueden devolver");
        }

        Prestamo prestamo = prestamoRepository
                .findFirstByMaterialCodigoAndFechaDevolucionIsNullOrderByFechaDesc(material.getCodigo())
                .orElseThrow(() -> new ConflictException("El libro no tiene un prestamo activo"));

        prestamo.setFechaDevolucion(LocalDate.now());
        material.setDisponible(true);
        materialRepository.save(material);
        Prestamo guardado = prestamoRepository.save(prestamo);
        return toPrestamoResponse(guardado);
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        List<Material> materiales = materialRepository.findAll();
        long totalMateriales = materiales.size();
        long totalPaginas = materiales.stream().mapToLong(m -> m.getPaginas() == null ? 0 : m.getPaginas()).sum();

        long disponibles = materiales.stream()
                .filter(m -> m.getTipo() == TipoMaterial.LIBRO && Boolean.TRUE.equals(m.getDisponible()))
                .count();
        long prestados = materiales.stream()
                .filter(m -> m.getTipo() == TipoMaterial.LIBRO && Boolean.FALSE.equals(m.getDisponible()))
                .count();
        long noPrestables = materiales.stream()
                .filter(m -> m.getTipo() == TipoMaterial.REVISTA)
                .count();
        long totalPrestables = disponibles + prestados;
        double porcentaje = totalPrestables == 0 ? 0.0 : Math.round((prestados * 1000.0 / totalPrestables)) / 10.0;

        List<AutorConteoResponse> topAutores = prestamoRepository.topAutores().stream()
                .limit(5)
                .map(p -> new AutorConteoResponse(p.getAutor(), p.getCantidad()))
                .toList();

        return new ResumenResponse(
                totalMateriales,
                totalPaginas,
                new ResumenDisponibilidadResponse(disponibles, prestados, noPrestables, porcentaje),
                topAutores
        );
    }

    private Material buscarMaterial(String codigo) {
        return materialRepository.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un material con el codigo: " + codigo));
    }

    private void validarReglasNegocio(MaterialRequest request) {
        if (request.tipo() == TipoMaterial.LIBRO) {
            if (request.autor() == null || request.autor().trim().isEmpty()) {
                throw new BadRequestException("Un libro requiere autor");
            }
            if (request.numero() != null) {
                throw new BadRequestException("Un libro no debe incluir numero de revista");
            }
            if (request.periodicidad() != null && !request.periodicidad().trim().isEmpty()) {
                throw new BadRequestException("Un libro no debe incluir periodicidad");
            }
        } else if (request.tipo() == TipoMaterial.REVISTA) {
            if (request.numero() == null) {
                throw new BadRequestException("Una revista requiere numero");
            }
            if (request.periodicidad() == null || request.periodicidad().trim().isEmpty()) {
                throw new BadRequestException("Una revista requiere periodicidad");
            }
            if (request.autor() != null && !request.autor().trim().isEmpty()) {
                throw new BadRequestException("Una revista no debe incluir autor");
            }
            if (request.disponible() != null) {
                throw new BadRequestException("Una revista no debe incluir disponibilidad");
            }
        }
    }

    private void aplicarDisponibilidadPorTipo(Material material) {
        if (material.getTipo() == TipoMaterial.REVISTA) {
            material.setDisponible(null);
            material.setAutor(null);
        } else {
            material.setNumero(null);
            material.setPeriodicidad(null);
            if (material.getDisponible() == null) {
                material.setDisponible(true);
            }
        }
    }

    private void validarRangoAnios(Integer desde, Integer hasta) {
        if (desde != null && hasta != null && desde > hasta) {
            throw new BadRequestException("El parametro 'desde' no puede ser mayor que 'hasta'");
        }
    }

    private Specification<Material> construirSpecification(TipoMaterial tipo, Integer desde, Integer hasta,
                                                           String q, Boolean disponible) {
        return (root, query, cb) -> {
            List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();

            if (tipo != null) {
                predicates.add(cb.equal(root.get("tipo"), tipo));
            }
            if (desde != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("anio"), desde));
            }
            if (hasta != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("anio"), hasta));
            }
            if (disponible != null) {
                predicates.add(cb.equal(root.get("disponible"), disponible));
            }
            if (q != null && !q.trim().isEmpty()) {
                String patron = "%" + q.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("titulo")), patron),
                        cb.like(cb.lower(root.get("autor")), patron)
                ));
            }

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    private PrestamoResponse toPrestamoResponse(Prestamo prestamo) {
        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getMaterial().getCodigo(),
                prestamo.getMaterial().getTitulo(),
                prestamo.getUsuario(),
                prestamo.getFecha(),
                prestamo.getFechaDevolucion()
        );
    }
}
