package org.axolotlj.iotcart.service;

import java.util.List;

import org.axolotlj.iotcart.dto.request.EjecutarSecuenciaRequest;
import org.axolotlj.iotcart.dto.request.MovimientoRequest;
import org.axolotlj.iotcart.dto.request.ObstaculoRequest;
import org.axolotlj.iotcart.dto.request.SecuenciaDemoRequest;
import org.axolotlj.iotcart.dto.response.UltimasSecuenciasDto;
import org.axolotlj.iotcart.dto.response.UltimosMovimientosDto;
import org.axolotlj.iotcart.dto.response.UltimosObstaculosDto;

public interface IotEventService {

	Long registrarMovimiento(MovimientoRequest request, String ipCliente);

	Long registrarObstaculo(ObstaculoRequest request, String ipCliente);

	void ejecutarSecuenciaDemo(EjecutarSecuenciaRequest request, String ipCliente);

	Integer crearSecuenciaDemo(SecuenciaDemoRequest request);

	List<UltimosMovimientosDto> obtenerUltimosMovimientos(String nombreDispositivo, int limite);

	List<UltimosObstaculosDto> obtenerUltimosObstaculos(String nombreDispositivo, int limite);

	List<UltimasSecuenciasDto> obtenerUltimasSecuenciasDemo();
}
