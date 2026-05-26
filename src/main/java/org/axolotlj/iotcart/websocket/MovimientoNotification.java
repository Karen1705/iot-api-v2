package org.axolotlj.iotcart.websocket;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MovimientoNotification {

	private String nombreDispositivo;
	private String pais;
	private String ciudad;
	private BigDecimal latitud;
	private BigDecimal longitud;

	private int codigoOperacion;

	private int velocidad;
}
