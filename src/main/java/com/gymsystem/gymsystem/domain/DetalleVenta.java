package com.gymsystem.gymsystem.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "detalle_venta")
@Data
public class DetalleVenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_detalle_venta;
    private Integer id_venta;
    private Integer id_producto;
    private Integer cantidad;
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal precio_unitario;
    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal subtotal;
}
