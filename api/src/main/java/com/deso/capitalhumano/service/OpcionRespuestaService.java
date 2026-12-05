package com.deso.capitalhumano.service;

import com.deso.capitalhumano.dao.OpcionRespuestaDao;
import com.deso.capitalhumano.domain.OpcionDeRespuesta;
import com.deso.capitalhumano.dto.opcion.OpcionRespuestaRequest;
import com.deso.capitalhumano.dto.opcion.OpcionRespuestaResponse;
import com.deso.capitalhumano.exception.ConflictoException;
import com.deso.capitalhumano.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

/** CU024 Gestionar opciones de respuesta y CU029 Dar de alta opción de respuesta. */
@Service
@RequiredArgsConstructor
public class OpcionRespuestaService {

    public static final int MAX_NOMBRE = 100;
    public static final int MAX_DESCRIPCION = 300;
    public static final int MAX_DESCRIPCION_ITEM = 200;
    /** Una pregunta de opción múltiple necesita al menos dos opciones para elegir. */
    public static final int MIN_ITEMS = 2;

    private final OpcionRespuestaDao opcionRespuestaDao;

    /** CU024 paso 3: búsqueda por nombre ("contiene"); sin nombre devuelve todas. */
    @Transactional(readOnly = true)
    public List<OpcionRespuestaResponse> buscar(String nombre) {
        return opcionRespuestaDao.findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(Validador.mayusculas(nombre))
                .stream()
                .map(OpcionRespuestaResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public OpcionRespuestaResponse obtener(Integer id) {
        return opcionRespuestaDao.findById(id)
                .filter(OpcionDeRespuesta::isActivo)
                .map(OpcionRespuestaResponse::desde)
                .orElseThrow(() -> RecursoNoEncontradoException.de("una opción de respuesta", id));
    }

    /** CU029. */
    @Transactional
    public OpcionRespuestaResponse crear(OpcionRespuestaRequest request) {
        String nombre = Validador.mayusculas(request.getNombre());
        String descripcion = Validador.mayusculas(request.getDescripcion());
        List<OpcionRespuestaRequest.Item> items = Optional.ofNullable(request.getItems()).orElse(List.of()).stream()
                .map(i -> new OpcionRespuestaRequest.Item(i.getOrden(), Validador.mayusculas(i.getDescripcion())))
                .sorted(Comparator.comparing(OpcionRespuestaRequest.Item::getOrden, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        // 2.A: TODOS los datos son obligatorios
        Validador v = new Validador()
                .obligatorio(nombre, "Nombre")
                .obligatorio(descripcion, "Descripción")
                .largoMaximo(nombre, MAX_NOMBRE, "Nombre")
                .largoMaximo(descripcion, MAX_DESCRIPCION, "Descripción");
        if (items.size() < MIN_ITEMS) {
            v.obligatorio((Object) null, "Lista de opciones (al menos " + MIN_ITEMS + ")");
        }
        if (items.stream().anyMatch(i -> i.getOrden() == null || i.getDescripcion().isEmpty())) {
            v.obligatorio((Object) null, "Orden y descripción de cada opción");
        }
        v.error(items.stream().anyMatch(i -> i.getDescripcion().length() > MAX_DESCRIPCION_ITEM),
                "La descripción de cada opción no puede superar los " + MAX_DESCRIPCION_ITEM + " caracteres");
        // 2.C: el orden de visualización debe ser consecutivo (1, 2, 3, ...)
        v.error(items.stream().allMatch(i -> i.getOrden() != null)
                        && !IntStream.range(0, items.size()).allMatch(k -> items.get(k).getOrden() == k + 1),
                "El orden de visualización debe ser consecutivo, comenzando en 1");
        // 2.D: la descripción de una opción no puede estar más de una vez
        v.error(items.stream().map(OpcionRespuestaRequest.Item::getDescripcion).filter(d -> !d.isEmpty()).distinct().count()
                        != items.stream().map(OpcionRespuestaRequest.Item::getDescripcion).filter(d -> !d.isEmpty()).count(),
                "La descripción de una opción está más de una vez en la opción de respuesta");
        v.validar();

        // 2.B: el nombre ya existe
        if (opcionRespuestaDao.existsByNombreIgnoreCase(nombre)) {
            throw new ConflictoException("Ya existe una opción de respuesta con el nombre " + nombre);
        }

        OpcionDeRespuesta opcion = OpcionDeRespuesta.builder().nombre(nombre).descripcion(descripcion).build();
        items.stream().filter(i -> Objects.nonNull(i.getOrden())).forEach(i -> opcion.agregarItem(i.getOrden(), i.getDescripcion()));
        return OpcionRespuestaResponse.desde(opcionRespuestaDao.save(opcion));
    }
}
