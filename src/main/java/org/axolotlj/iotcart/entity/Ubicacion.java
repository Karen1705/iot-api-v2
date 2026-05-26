package org.axolotlj.iotcart.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ubicaciones", uniqueConstraints = {
		@UniqueConstraint(name = "uq_ubicacion", columnNames = { "pais", "ciudad", "latitud", "longitud" }) })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ubicacion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer idUbicacion;

	@Column(length = 100, nullable = false)
	private String pais;

	@Column(length = 100, nullable = false)
	private String ciudad;

	@Column(precision = 9, scale = 6, nullable = false)
	private BigDecimal latitud;

	@Column(precision = 10, scale = 6, nullable = false)
	private BigDecimal longitud;
}
