package org.axolotlj.iotcart.dto.response;

import java.sql.Timestamp;

public interface UltimosObstaculosDto {

	Timestamp getFechaEvento();

	String getNombreDispositivo();

	String getObstaculoDetectado();

	String getIpCliente();
}
