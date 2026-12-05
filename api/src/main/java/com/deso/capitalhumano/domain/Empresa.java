package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

/** Empresa que contrata los servicios de la consultora y para la cual se crean los puestos. */
@Entity
@Table(name = "empresa")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Builder.Default
    @Column(nullable = false)
    private boolean activo = true;
}
