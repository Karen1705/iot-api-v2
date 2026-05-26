package org.axolotlj.iotcart.entity;

import java.sql.Timestamp;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "secuencias_demo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecuenciaDemo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idSecuencia;

	@Column(name = "nombre_secuencia", length = 255, nullable = false)
	private String nombreSecuencia;

	@CreationTimestamp
	@Column(name = "fecha_creacion", nullable = false, updatable = false)
	private Timestamp fechaCreacion;

	@OneToMany(mappedBy = "secuencia", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("numeroPaso ASC")
	private List<PasoSecuenciaDemo> pasos;
}
