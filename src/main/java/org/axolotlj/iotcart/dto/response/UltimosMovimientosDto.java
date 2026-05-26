package org.axolotlj.iotcart.dto.response;

import java.sql.Timestamp;

public interface UltimosMovimientosDto {

	Timestamp getFechaEvento();

	String getNombreDispositivo();

	String getMovimiento();

	String getIpCliente();
}
