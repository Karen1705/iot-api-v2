package org.axolotlj.iotcart.dto.response;

import java.sql.Timestamp;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SecuenciaResponse {

	private int idSecuencia;
	private String nombreSecuencia;
	private Timestamp fechaCreacion;
	private long numeroPasos;

	private List<String> pasos;
}
