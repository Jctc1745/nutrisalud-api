package com.nutrisalud.api.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.nutrisalud.api.enums.ClasificacionImc;
import jakarta.persistence.*;

@Entity
@Table(name = "evaluacion_imc")
public class EvaluacionImc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trabajador_id", nullable = false)
    private Trabajador trabajador;

    @Column(name = "peso_kg", nullable = false, precision = 5, scale = 2)
    private BigDecimal pesoKg;

    @Column(name = "talla_m", nullable = false, precision = 3, scale = 2)
    private BigDecimal tallaM;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal imc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ClasificacionImc clasificacion;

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

	public BigDecimal getTallaM() {
		return tallaM;
	}

	public void setTallaM(BigDecimal tallaM) {
		this.tallaM = tallaM;
	}

	public BigDecimal getImc() {
		return imc;
	}

	public void setImc(BigDecimal imc) {
		this.imc = imc;
	}

	public ClasificacionImc getClasificacion() {
		return clasificacion;
	}

	public void setClasificacion(ClasificacionImc clasificacion) {
		this.clasificacion = clasificacion;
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