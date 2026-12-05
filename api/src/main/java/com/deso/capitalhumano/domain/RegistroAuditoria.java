package com.deso.capitalhumano.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Registro de auditoría: usuario, fecha y hora de una baja lógica (CU023). */
@Entity
@Table(name = "registro_auditoria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroAuditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_auditoria")
    private Integer id;

    @Column(nullable = false, length = 50)
    private String usuario;

    @Column(nullable = false, length = 50)
    private String entidad;

    @Column(nullable = false, length = 200)
    private String accion;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;
}
