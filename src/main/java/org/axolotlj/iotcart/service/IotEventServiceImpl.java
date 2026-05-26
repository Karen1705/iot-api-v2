package org.axolotlj.iotcart.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.axolotlj.iotcart.dto.request.EjecutarSecuenciaRequest;
import org.axolotlj.iotcart.dto.request.EventoBaseRequest;
import org.axolotlj.iotcart.dto.request.MovimientoRequest;
import org.axolotlj.iotcart.dto.request.ObstaculoRequest;
import org.axolotlj.iotcart.dto.request.SecuenciaDemoRequest;
import org.axolotlj.iotcart.dto.response.UltimasSecuenciasDto;
import org.axolotlj.iotcart.dto.response.UltimosMovimientosDto;
import org.axolotlj.iotcart.dto.response.UltimosObstaculosDto;
import org.axolotlj.iotcart.entity.BitacoraEvento;
import org.axolotlj.iotcart.entity.Dispositivo;
import org.axolotlj.iotcart.entity.PasoSecuenciaDemo;
import org.axolotlj.iotcart.entity.SecuenciaDemo;
import org.axolotlj.iotcart.entity.Ubicacion;
import org.axolotlj.iotcart.enums.Obstaculo;
import org.axolotlj.iotcart.enums.Operacion;
import org.axolotlj.iotcart.repository.BitacoraEventoRepository;
import org.axolotlj.iotcart.repository.DispositivoRepository;
import org.axolotlj.iotcart.repository.SecuenciaDemoRepository;
import org.axolotlj.iotcart.repository.UbicacionRepository;
import org.axolotlj.iotcart.websocket.IotEventSocketHandler;
import org.axolotlj.iotcart.websocket.MovimientoNotification;
import org.axolotlj.iotcart.websocket.Notification;
import org.axolotlj.iotcart.websocket.SecuenciaEjecutadaNotification;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

@Service
@RequiredArgsConstructor
@Log4j2
public class IotEventServiceImpl implements IotEventService {

	private static final String EVENT_TYPE_MOVIMIENTO = "NUEVO_MOVIMIENTO";
	private static final String EVENT_TYPE_OBSTACULO = "NUEVO_OBSTACULO";
	private static final String EVENT_TYPE_SECUENCIA_COMPLETADA = "SECUENCIA_COMPLETADA";

	private final BitacoraEventoRepository bitacoraRepository;
	private final DispositivoRepository dispositivoRepository;
	private final UbicacionRepository ubicacionRepository;
	private final SecuenciaDemoRepository secuenciaRepository;

	private final IotEventSocketHandler socketHandler;
	private final ObjectMapper objectMapper;

	@Override
	@Transactional
	public Long registrarMovimiento(final MovimientoRequest request, final String ipCliente) {
		log.debug("Registrando movimiento ORM (Enum) para: {}", request.getNombreDispositivo());

		final Dispositivo dispositivo = obtenerOCrearDispositivo(request.getNombreDispositivo());
		final Ubicacion ubicacion = obtenerOCrearUbicacion(request);

		final Operacion operacion = Operacion.fromCodigo(request.getCodigoOperacion());

		final BitacoraEvento evento = BitacoraEvento.builder().dispositivo(dispositivo).ubicacion(ubicacion)
				.operacion(operacion).ipCliente(ipCliente).build();

		final BitacoraEvento eventoGuardado = bitacoraRepository.save(evento);

		final int operacionId = operacion.getId();
		final MovimientoNotification payload = new MovimientoNotification(request.getNombreDispositivo(),
				request.getPais(), request.getCiudad(), request.getLatitud(), request.getLongitud(), operacionId,
				request.getVelocidad());

		broadcastNotification(EVENT_TYPE_MOVIMIENTO, payload);

		return eventoGuardado.getIdEvento();
	}

	@Override
	@Transactional
	public Long registrarObstaculo(final ObstaculoRequest request, final String ipCliente) {
		log.debug("Registrando obstáculo ORM (Enum) para: {}", request.getNombreDispositivo());

		final Dispositivo dispositivo = obtenerOCrearDispositivo(request.getNombreDispositivo());
		final Ubicacion ubicacion = obtenerOCrearUbicacion(request);

		final Obstaculo obstaculo = Obstaculo.valueOf(request.getCodigoObstaculo().toUpperCase());

		final BitacoraEvento evento = BitacoraEvento.builder().dispositivo(dispositivo).ubicacion(ubicacion)
				.obstaculo(obstaculo).ipCliente(ipCliente).build();

		final BitacoraEvento eventoGuardado = bitacoraRepository.save(evento);
		broadcastNotification(EVENT_TYPE_OBSTACULO, request);

		return eventoGuardado.getIdEvento();
	}

	@Override
	@Transactional
	public void ejecutarSecuenciaDemo(final EjecutarSecuenciaRequest request, final String ipCliente) {
		log.info("Ejecutando secuencia ID: {}", request.getIdSecuencia());

		final SecuenciaDemo secuencia = secuenciaRepository.findById(request.getIdSecuencia())
				.orElseThrow(() -> new RuntimeException("Secuencia no encontrada ID: " + request.getIdSecuencia()));

		for (final PasoSecuenciaDemo paso : secuencia.getPasos()) {
			registrarMovimiento(crearRequestDesdePaso(paso, request), ipCliente);
		}

		final List<Integer> pasosIds = secuencia.getPasos().stream().map(p -> p.getOperacion().getId())
				.collect(Collectors.toList());

		final SecuenciaEjecutadaNotification payload = SecuenciaEjecutadaNotification.builder()
				.idSecuencia(secuencia.getIdSecuencia()).numeroPasos((long) secuencia.getPasos().size()).pasos(pasosIds)
				.velocidad(request.getVelocidad()).nombreDispositivo(request.getNombreDispositivo())
				.pais(request.getPais()).ciudad(request.getCiudad()).latitud(request.getLatitud())
				.longitud(request.getLongitud()).build();

		broadcastNotification(EVENT_TYPE_SECUENCIA_COMPLETADA, payload);
	}

	@Override
	@Transactional
	public Integer crearSecuenciaDemo(final SecuenciaDemoRequest request) {
		log.info("Creando secuencia ORM: {}", request.getNombreSecuencia());

		final SecuenciaDemo secuencia = SecuenciaDemo.builder().nombreSecuencia(request.getNombreSecuencia())
				.pasos(new ArrayList<>()).build();

		final Operacion[] todasLasOperaciones = Operacion.values();
		final Random random = new Random();

		for (int i = 0; i < request.getCantidadMovimientos(); i++) {
			final Operacion opAleatoria = todasLasOperaciones[random.nextInt(todasLasOperaciones.length)];
			final PasoSecuenciaDemo paso = PasoSecuenciaDemo.builder().secuencia(secuencia).numeroPaso((short) (i + 1))
					.operacion(opAleatoria).build();
			secuencia.getPasos().add(paso);
		}

		final SecuenciaDemo secuenciaGuardada = secuenciaRepository.save(secuencia);
		return secuenciaGuardada.getIdSecuencia();
	}

	@Override
	public List<UltimosMovimientosDto> obtenerUltimosMovimientos(final String nombreDispositivo, final int limite) {
		return bitacoraRepository.findLatestMovimientos(nombreDispositivo, PageRequest.of(0, limite)).stream()
				.map((final BitacoraEvento e) -> new UltimosMovimientosDto() {

					@Override
					public Timestamp getFechaEvento() {
						return e.getFechaEvento();
					}

					@Override
					public String getNombreDispositivo() {
						return e.getDispositivo().getNombreDispositivo();
					}

					@Override
					public String getMovimiento() {
						return e.getOperacion().getDescripcion();
					}

					@Override
					public String getIpCliente() {
						return e.getIpCliente();
					}
				}).collect(Collectors.toList());
	}

	@Override
	public List<UltimosObstaculosDto> obtenerUltimosObstaculos(final String nombreDispositivo, final int limite) {
		return bitacoraRepository.findLatestObstaculos(nombreDispositivo, PageRequest.of(0, limite)).stream()
				.map((final BitacoraEvento e) -> new UltimosObstaculosDto() {

					@Override
					public Timestamp getFechaEvento() {
						return e.getFechaEvento();
					}

					@Override
					public String getNombreDispositivo() {
						return e.getDispositivo().getNombreDispositivo();
					}

					@Override
					public String getObstaculoDetectado() {
						return e.getObstaculo().getDescripcion();
					}

					@Override
					public String getIpCliente() {
						return e.getIpCliente();
					}
				}).collect(Collectors.toList());
	}

	@Override
	public List<UltimasSecuenciasDto> obtenerUltimasSecuenciasDemo() {
		return secuenciaRepository.findTop20Recent().stream()
				.map((final SecuenciaDemo s) -> new UltimasSecuenciasDto() {

					@Override
					public int getIdSecuencia() {
						return s.getIdSecuencia();
					}

					@Override
					public String getNombreSecuencia() {
						return s.getNombreSecuencia();
					}

					@Override
					public Timestamp getFechaCreacion() {
						return s.getFechaCreacion();
					}

					@Override
					public long getNumeroPasos() {
						return s.getPasos().size();
					}

					@Override
					public String getPasos() {
						return s.getPasos().stream().map(p -> p.getOperacion().getDescripcion())
								.collect(Collectors.joining(" -> "));
					}
				}).collect(Collectors.toList());
	}

	private Dispositivo obtenerOCrearDispositivo(final String nombre) {
		return dispositivoRepository.findByNombreDispositivo(nombre)
				.orElseGet(() -> dispositivoRepository.save(Dispositivo.builder().nombreDispositivo(nombre).build()));
	}

	private Ubicacion obtenerOCrearUbicacion(final EventoBaseRequest req) {
		return ubicacionRepository
				.findByPaisAndCiudadAndLatitudAndLongitud(req.getPais(), req.getCiudad(), req.getLatitud(),
						req.getLongitud())
				.orElseGet(() -> ubicacionRepository.save(Ubicacion.builder().pais(req.getPais())
						.ciudad(req.getCiudad()).latitud(req.getLatitud()).longitud(req.getLongitud()).build()));
	}

	private MovimientoRequest crearRequestDesdePaso(final PasoSecuenciaDemo paso, final EjecutarSecuenciaRequest req) {
		final MovimientoRequest m = new MovimientoRequest();
		m.setNombreDispositivo(req.getNombreDispositivo());
		m.setPais(req.getPais());
		m.setCiudad(req.getCiudad());
		m.setLatitud(req.getLatitud());
		m.setLongitud(req.getLongitud());
		m.setCodigoOperacion(paso.getOperacion().name());
		m.setVelocidad(req.getVelocidad());
		return m;
	}

	private <T> void broadcastNotification(final String eventType, final T payload) {
		try {
			final Notification<T> notification = new Notification<>(eventType, payload);
			final String jsonMessage = objectMapper.writeValueAsString(notification);
			socketHandler.broadcast(jsonMessage);
		} catch (final JsonProcessingException e) {
			log.error("Error serializando WebSocket", e);
		}
	}
}
