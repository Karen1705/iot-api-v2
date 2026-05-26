package org.axolotlj.iotcart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.axolotlj.iotcart.enums.Operacion;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pasos_secuencia_demo", uniqueConstraints = {
		@UniqueConstraint(name = "uq_secuencia_paso", columnNames = { "id_secuencia", "numero_paso" }) })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasoSecuenciaDemo {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idPaso;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_secuencia", nullable = false)
	private SecuenciaDemo secuencia;

	@Column(name = "numero_paso", nullable = false)
	private Short numeroPaso;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "codigo_operacion", length = 25, nullable = false)
	private Operacion operacion;
}
