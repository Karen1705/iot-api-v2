package org.axolotlj.iotcart.controller;

import jakarta.servlet.http.HttpServletRequest;

import org.axolotlj.iotcart.dto.IdResponse;
import org.axolotlj.iotcart.dto.Response;
import org.axolotlj.iotcart.dto.request.EjecutarSecuenciaRequest;
import org.axolotlj.iotcart.dto.request.MovimientoRequest;
import org.axolotlj.iotcart.dto.request.ObstaculoRequest;
import org.axolotlj.iotcart.dto.request.SecuenciaDemoRequest;
import org.axolotlj.iotcart.service.IotEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@RestController
@RequestMapping("/api/v1/iot/control")
@RequiredArgsConstructor
@Log4j2
public class IotControlController {

	private static final String X_FORWARDED_FOR_HEADER = "X-Forwarded-For";

	private final IotEventService iotEventService;

	@PostMapping("/movimiento")
	public ResponseEntity<Response<IdResponse>> registrarMovimiento(@RequestBody
	final MovimientoRequest request, final HttpServletRequest httpServletRequest) {

		final String ipCliente = getClientIpAddress(httpServletRequest);
		log.info("Endpoint /movimiento invocado por dispositivo: {} desde IP: {}", request.getNombreDispositivo(),
				ipCliente);
		log.debug("Payload de registrarMovimiento: {}", request::toString);

		final Long id = iotEventService.registrarMovimiento(request, ipCliente);
		log.info("Movimiento registrado con éxito. Nuevo ID de evento: {}", id);

		return Response.created(new IdResponse(id));
	}

	@PostMapping("/obstaculo")
	public ResponseEntity<Response<IdResponse>> registrarObstaculo(@RequestBody
	final ObstaculoRequest request, final HttpServletRequest httpServletRequest) {

		final String ipCliente = getClientIpAddress(httpServletRequest);
		log.info("Endpoint /obstaculo invocado por dispositivo: {} desde IP: {}", request.getNombreDispositivo(),
				ipCliente);
		log.debug("Payload de registrarObstaculo: {}", request::toString);

		final Long id = iotEventService.registrarObstaculo(request, ipCliente);
		log.info("Obstáculo registrado con éxito. Nuevo ID de evento: {}", id);

		return Response.created(new IdResponse(id));
	}

	@PostMapping("/secuencia")
	public ResponseEntity<Response<IdResponse>> crearSecuenciaDemo(@RequestBody
	final SecuenciaDemoRequest request) {
		log.info("Endpoint /secuencia (crear) invocado.");
		log.debug("Payload de crearSecuenciaDemo: {}", request::toString);

		final Integer id = iotEventService.crearSecuenciaDemo(request);
		log.info("Secuencia DEMO creada con éxito. Nuevo ID de secuencia: {}", id);

		return Response.created(new IdResponse(id));
	}

	@PostMapping("/secuencia/ejecutar")
	public ResponseEntity<Response<Object>> ejecutarSecuenciaDemo(@RequestBody
	final EjecutarSecuenciaRequest request, final HttpServletRequest httpServletRequest) {

		final String ipCliente = getClientIpAddress(httpServletRequest);
		log.info("Endpoint /secuencia/ejecutar invocado para Secuencia ID: {} por Dispositivo: {} desde IP: {}",
				request.getIdSecuencia(), request.getNombreDispositivo(), ipCliente);
		log.debug("Payload de ejecutarSecuenciaDemo: {}", request::toString);

		iotEventService.ejecutarSecuenciaDemo(request, ipCliente);
		log.info("Ejecución de secuencia (ID: {}) solicitada con éxito.", request.getIdSecuencia());

		return Response.ok();
	}

	private String getClientIpAddress(final HttpServletRequest request) {
		final String xForwardedFor = request.getHeader(X_FORWARDED_FOR_HEADER);
		if (xForwardedFor == null || xForwardedFor.isEmpty() || "unknown".equalsIgnoreCase(xForwardedFor)) {
			return request.getRemoteAddr();
		}
		return xForwardedFor.split(",")[0].trim();
	}
}
