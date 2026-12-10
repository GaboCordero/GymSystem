package com.gymsystem.gymsystem.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Entity
@Table(name = "reserva_clase",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reserva_clase_cliente",
                columnNames = {"id_clase", "id_cliente"}))
public class ReservaClase implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ACTIVA = "ACTIVA";
    public static final String CANCELADA = "CANCELADA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Integer idReserva;

    @ManyToOne
    @JoinColumn(name = "id_clase", nullable = false)
    private ClaseGrupal clase;

    @ManyToOne
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "fecha_reserva", nullable = false)
    private LocalDateTime fechaReserva;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;
}