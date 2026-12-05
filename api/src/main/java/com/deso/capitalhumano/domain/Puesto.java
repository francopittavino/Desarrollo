package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Puesto o función que una empresa necesita cubrir. */
@Entity
@Table(name = "puesto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Puesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_puesto")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_baja")
    private LocalDate fechaBaja;

    /** Características del puesto: competencias requeridas con su ponderación mínima. */
    @Builder.Default
    @OneToMany(mappedBy = "puesto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CaracteristicaPuesto> caracteristicas = new ArrayList<>();

    public void agregarCaracteristica(Competencia competencia, double ponderacionMinima) {
        caracteristicas.add(CaracteristicaPuesto.builder()
                .puesto(this)
                .competencia(competencia)
                .ponderacionMinima(ponderacionMinima)
                .build());
    }

    public List<Competencia> getCompetencias() {
        return caracteristicas.stream().map(CaracteristicaPuesto::getCompetencia).toList();
    }

    /** CU025 9.A: nombres de las competencias del puesto que no se pueden evaluar. */
    public List<String> getCompetenciasNoEvaluables() {
        return getCompetencias().stream()
                .filter(c -> !c.puedeEvaluarse())
                .map(Competencia::getNombre)
                .toList();
    }
}
