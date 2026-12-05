package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Candidato importado desde el sistema de gestión de candidatos y CV (CU006). */
@Entity
@Table(name = "candidato")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Candidato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_candidato")
    private Integer id;

    @Column(name = "nro_candidato", nullable = false, unique = true, length = 20)
    private String nroCandidato;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_doc", nullable = false, length = 3)
    private TipoDocumento tipoDoc;

    @Column(name = "nro_doc", nullable = false, length = 20)
    private String nroDoc;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Enumerated(EnumType.STRING)
    @Column(length = 1)
    private Genero genero;

    @Column(length = 50)
    private String nacionalidad;

    @Column(length = 100)
    private String email;

    @Column(length = 100)
    private String escolaridad;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;

    /** Navegación inversa de Cuestionario -> Candidato. */
    @Builder.Default
    @OneToMany(mappedBy = "candidato", fetch = FetchType.LAZY)
    private List<Cuestionario> cuestionarios = new ArrayList<>();

    /** CU025 6.A: no se puede evaluar a quien ya tiene un cuestionario "Activo" o "En Proceso". */
    public boolean tieneCuestionarioActivo() {
        return cuestionarios.stream().anyMatch(Cuestionario::estaVigente);
    }

    public String getNombreCompleto() {
        return apellido + ", " + nombre;
    }
}
