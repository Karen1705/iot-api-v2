package org.axolotlj.iotcart.dto.request;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventoBaseRequest {

	private String nombreDispositivo;
	private String pais;
	private String ciudad;
	private BigDecimal latitud;
	private BigDecimal longitud;
}
