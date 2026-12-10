package com.gymsystem.gymsystem.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "venta")
@Data
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_venta;
    private Integer id_empresa;
    private Integer id_usuario;
    private Integer id_cliente;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empresa",
            insertable = false, updatable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario",
            insertable = false, updatable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente",
            insertable = false, updatable = false)
    private Cliente cliente;
    private LocalDateTime fecha;
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal total;
}
