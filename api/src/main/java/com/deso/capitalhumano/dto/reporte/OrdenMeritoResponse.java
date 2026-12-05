package com.deso.capitalhumano.dto.reporte;

import com.deso.capitalhumano.domain.Cuestionario;
import com.deso.capitalhumano.domain.OrdenMerito;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

/** CU028 paso 7: listado de candidatos evaluados para el puesto. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrdenMeritoResponse {

    private Integer idPuesto;
    private String codigo;
    private String puesto;
    private String empresa;
    /** "TODAS" o los números de las evaluaciones seleccionadas. */
    private String evaluaciones;
    private List<Item> alcanzaron;
    private List<Item> noAlcanzaron;
    private List<Grupo> porEstado;

    /** Datos por candidato: tipo y número de documento, apellido, nombre, puntaje y datos adicionales. */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Item {
        private Integer posicion;
        private String tipoDoc;
        private String nroDoc;
        private String apellido;
        private String nombre;
        private String estado;
        /** Obs. (1): solo para cuestionarios completos. */
        private Double puntaje;
        /** Obs. (2): completos -> inicio, fin y accesos; el resto -> inicio, último ingreso y accesos. */
        private LocalDateTime fechaInicio;
        private LocalDateTime fechaFin;
        private LocalDateTime ultimoIngreso;
        private Integer cantAccesos;

        static Item desde(Cuestionario c, Integer posicion) {
            boolean completo = c.estaCompleto();
            return Item.builder()
                    .posicion(posicion)
                    .tipoDoc(c.getCandidato().getTipoDoc().name())
                    .nroDoc(c.getCandidato().getNroDoc())
                    .apellido(c.getCandidato().getApellido())
                    .nombre(c.getCandidato().getNombre())
                    .estado(c.getNombreEstado())
                    .puntaje(completo ? c.getPuntajeTotal().orElse(null) : null)
                    .fechaInicio(c.getFechaInicio())
                    .fechaFin(completo ? c.getFechaFin() : null)
                    .ultimoIngreso(completo ? null : c.getFechaUltimoAcceso())
                    .cantAccesos(c.getCantAccesos())
                    .build();
        }
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Grupo {
        private String estado;
        private List<Item> candidatos;
    }

    public static OrdenMeritoResponse desde(OrdenMerito om, String evaluaciones) {
        return OrdenMeritoResponse.builder()
                .idPuesto(om.getPuesto().getId())
                .codigo(om.getPuesto().getCodigo())
                .puesto(om.getPuesto().getNombre())
                .empresa(om.getPuesto().getEmpresa().getNombre())
                .evaluaciones(evaluaciones)
                .alcanzaron(IntStream.range(0, om.getAlcanzaron().size())
                        .mapToObj(i -> Item.desde(om.getAlcanzaron().get(i), i + 1))
                        .toList())
                .noAlcanzaron(om.getNoAlcanzaron().stream().map(c -> Item.desde(c, null)).toList())
                .porEstado(om.getPorEstado().entrySet().stream()
                        .map(e -> new Grupo(e.getKey(), e.getValue().stream().map(c -> Item.desde(c, null)).toList()))
                        .toList())
                .build();
    }
}
