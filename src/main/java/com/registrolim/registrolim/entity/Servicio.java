package com.registrolim.registrolim.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "servicios")
@Data
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "equipo_id")
    private Long equipoId;

    @Column(name = "fecha_ingreso")
    private LocalDate fechaIngreso;

    @Column(name = "fecha_entrega")
    private LocalDate fechaEntrega;

    @Column(name = "tipo_servicio")
    private String tipoServicio;

    @Column(columnDefinition = "TEXT")
    private String diagnostico;

    @Column(columnDefinition = "TEXT")
    private String solucion;

    private String tecnico;

    private String estado;

    @Column(name = "garantia_hasta")
    private LocalDate garantiaHasta;

    @Transient
    private long diasGarantia;

    @Transient
    private String estadoGarantia;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Transient
    private String equipoSerie;

    @Transient
    private String equipoModelo;

    @Transient
    private String equipoMarca;

}