package org.axolotlj.iotcart.websocket;

import java.io.IOException;
import java.nio.channels.ClosedChannelException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class IotEventSocketHandler extends TextWebSocketHandler {

	@SuppressWarnings("PMD.CloseResource")

	private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

	@Override
	public void afterConnectionEstablished(final WebSocketSession session) {
		sessions.add(session);
		log.info("Nueva conexión WebSocket establecida: [ID: {}, RemoteAddress: {}]", session.getId(),
				session.getRemoteAddress());
	}

	@Override
	public void afterConnectionClosed(final WebSocketSession session, final CloseStatus status) {
		sessions.remove(session);
		log.info("Conexión WebSocket cerrada: [ID: {}, Status: {}]", session.getId(), status);
	}

	@Override
	public void handleTransportError(final WebSocketSession session, final Throwable exception) {
		if (exception instanceof ClosedChannelException) {
			log.warn("Ws cerrado incorrectamente");
			return;
		}
		log.error("Error de transporte en WebSocket: [ID: {}]", session.getId());
	}

	public void broadcast(final String message) {
		if (sessions.isEmpty()) {
			log.debug("No hay sesiones de monitoreo activas para transmitir.");
			return;
		}

		final TextMessage textMessage = new TextMessage(message);

		for (WebSocketSession session : sessions) {
			try {
				if (session.isOpen()) {
					session.sendMessage(textMessage);
				}
			} catch (final IOException e) {
				log.warn("No se pudo enviar mensaje a la sesión WebSocket: [ID: {}]", session.getId(), e);
			}
		}
	}
}
