package org.axolotlj.iotcart.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EjecutarSecuenciaRequest extends EventoBaseRequest {

	private int idSecuencia;
	private int velocidad;
}
