package com.nutrisalud.api.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "evaluacion_salto")
public class EvaluacionSalto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajador_id", nullable = false)
    private Trabajador trabajador;

    @Column(name = "peso_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "alcance_pie_cm", nullable = false, precision = 5, scale = 1)
    private BigDecimal alcancePieCm;

    @Column(name = "alcance_salto_cm", nullable = false, precision = 5, scale = 1)
    private BigDecimal alcanceSaltoCm;

    @Column(name = "altura_salto_cm", nullable = false, precision = 5, scale = 1)
    private BigDecimal alturaSaltoCm;

    @Column(name = "indicador_rendimiento", nullable = false, precision = 8, scale = 2)
    private BigDecimal indicadorRendimiento;

    @Column(name = "fecha_evaluacion", nullable = false, updatable = false)
    private LocalDateTime fechaEvaluacion;
    
    @Column(nullable = false)
    private boolean anulada = false;

    @Column(name = "fecha_modificacion")
    private LocalDateTime fechaModificacion;

    @PrePersist
    void antesDeGuardar() { this.fechaEvaluacion = LocalDateTime.now(); }

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Trabajador getTrabajador() {
		return trabajador;
	}

	public void setTrabajador(Trabajador trabajador) {
		this.trabajador = trabajador;
	}

	public BigDecimal getPesoKg() {
		return pesoKg;
	}

	public void setPesoKg(BigDecimal pesoKg) {
		this.pesoKg = pesoKg;
	}

	public BigDecimal getAlcancePieCm() {
		return alcancePieCm;
	}

	public void setAlcancePieCm(BigDecimal alcancePieCm) {
		this.alcancePieCm = alcancePieCm;
	}

	public BigDecimal getAlcanceSaltoCm() {
		return alcanceSaltoCm;
	}

	public void setAlcanceSaltoCm(BigDecimal alcanceSaltoCm) {
		this.alcanceSaltoCm = alcanceSaltoCm;
	}

	public BigDecimal getAlturaSaltoCm() {
		return alturaSaltoCm;
	}

	public void setAlturaSaltoCm(BigDecimal alturaSaltoCm) {
		this.alturaSaltoCm = alturaSaltoCm;
	}

	public BigDecimal getIndicadorRendimiento() {
		return indicadorRendimiento;
	}

	public void setIndicadorRendimiento(BigDecimal indicadorRendimiento) {
		this.indicadorRendimiento = indicadorRendimiento;
	}

	public LocalDateTime getFechaEvaluacion() {
		return fechaEvaluacion;
	}

	public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) {
		this.fechaEvaluacion = fechaEvaluacion;
	}

	public boolean isAnulada() {
		return anulada;
	}

	public void setAnulada(boolean anulada) {
		this.anulada = anulada;
	}

	public LocalDateTime getFechaModificacion() {
		return fechaModificacion;
	}

	public void setFechaModificacion(LocalDateTime fechaModificacion) {
		this.fechaModificacion = fechaModificacion;
	}

    
}