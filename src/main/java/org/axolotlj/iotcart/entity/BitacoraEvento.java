package org.axolotlj.iotcart.entity;

import java.sql.Timestamp;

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

import org.axolotlj.iotcart.enums.Obstaculo;
import org.axolotlj.iotcart.enums.Operacion;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bitacora_eventos_iot")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BitacoraEvento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long idEvento;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_dispositivo", nullable = false)
	private Dispositivo dispositivo;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "id_ubicacion")
	private Ubicacion ubicacion;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "codigo_operacion", length = 25)
	private Operacion operacion;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.NAMED_ENUM)
	@Column(name = "codigo_obstaculo", length = 25)
	private Obstaculo obstaculo;

	@Column(name = "ip_cliente", length = 45, nullable = false)
	private String ipCliente;

	@CreationTimestamp
	@Column(name = "fecha_evento", nullable = false, updatable = false)
	private Timestamp fechaEvento;
}
