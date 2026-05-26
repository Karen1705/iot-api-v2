package org.axolotlj.iotcart.dto.response;

import java.sql.Timestamp;

public interface UltimasSecuenciasDto {

	int getIdSecuencia();

	String getNombreSecuencia();

	Timestamp getFechaCreacion();

	long getNumeroPasos();

	String getPasos();
}
