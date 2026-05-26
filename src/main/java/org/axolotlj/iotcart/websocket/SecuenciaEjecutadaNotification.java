package org.axolotlj.iotcart.websocket;

import java.math.BigDecimal;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SecuenciaEjecutadaNotification {

	private int idSecuencia;
	private long numeroPasos;

	private List<Integer> pasos;

	private int velocidad;
	private String nombreDispositivo;
	private String pais;
	private String ciudad;
	private BigDecimal latitud;
	private BigDecimal longitud;
}
