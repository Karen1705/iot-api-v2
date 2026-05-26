package org.axolotlj.iotcart.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MovimientoRequest extends EventoBaseRequest {

	private String codigoOperacion;
	private int velocidad;
}
