package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Usuario consultor de Capital Humano (se autentica contra el LDAP de la organización, CU001). */
@Entity
@Table(name = "consultor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Consultor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_consultor")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(nullable = false, unique = true, length = 15)
    private String usuario;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String apellido;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;
}
