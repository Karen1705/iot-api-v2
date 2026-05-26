package org.axolotlj.iotcart.controller;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.axolotlj.iotcart.dto.Response;
import org.axolotlj.iotcart.dto.response.SecuenciaResponse;
import org.axolotlj.iotcart.dto.response.UltimasSecuenciasDto;
import org.axolotlj.iotcart.dto.response.UltimosMovimientosDto;
import org.axolotlj.iotcart.dto.response.UltimosObstaculosDto;
import org.axolotlj.iotcart.service.IotEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequestMapping("/api/v1/iot/query")
@RequiredArgsConstructor
@Log4j2
public class IotQueryController {

	private final IotEventService iotEventService;

	@GetMapping("/movimiento/{dispositivoNombre}")
	public ResponseEntity<Response<List<UltimosMovimientosDto>>> getUltimosMovimientos(@PathVariable
	final String dispositivoNombre, @RequestParam(defaultValue = "10")
	final int limite) {

		log.info("Endpoint /movimiento/{} invocado (limite: {})", dispositivoNombre, limite);
		final List<UltimosMovimientosDto> movimientos = iotEventService.obtenerUltimosMovimientos(dispositivoNombre,
				limite);
		log.debug("Consulta de movimientos para {} devolvió {} resultados.", dispositivoNombre, movimientos.size());

		return Response.ok(movimientos);
	}

	@GetMapping("/obstaculo/{dispositivoNombre}")
	public ResponseEntity<Response<List<UltimosObstaculosDto>>> getUltimosObstaculos(@PathVariable
	final String dispositivoNombre, @RequestParam(defaultValue = "10")
	final int limite) {

		log.info("Endpoint /obstaculo/{} invocado (limite: {})", dispositivoNombre, limite);
		final List<UltimosObstaculosDto> obstaculos = iotEventService.obtenerUltimosObstaculos(dispositivoNombre,
				limite);
		log.debug("Consulta de obstáculos para {} devolvió {} resultados.", dispositivoNombre, obstaculos.size());

		return Response.ok(obstaculos);
	}

	@GetMapping("/secuencia")
	public ResponseEntity<Response<List<SecuenciaResponse>>> getUltimasSecuenciasDemo() {
		log.info("Endpoint /secuencia (consulta) invocado.");

		final List<UltimasSecuenciasDto> secuenciasDto = iotEventService.obtenerUltimasSecuenciasDemo();
		log.debug("Consulta de secuencias DEMO devolvió {} resultados.", secuenciasDto.size());

		final List<SecuenciaResponse> secuenciasResponse = secuenciasDto.stream()
				.map((final UltimasSecuenciasDto dto) -> new SecuenciaResponse(dto.getIdSecuencia(),
						dto.getNombreSecuencia(), dto.getFechaCreacion(), dto.getNumeroPasos(),

						Arrays.asList(dto.getPasos().split(" -> "))))
				.collect(Collectors.toList());

		return Response.ok(secuenciasResponse);
	}
}
