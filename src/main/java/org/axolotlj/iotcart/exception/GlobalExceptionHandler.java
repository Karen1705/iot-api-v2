package org.axolotlj.iotcart.exception;

import org.axolotlj.iotcart.dto.Response;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import lombok.extern.log4j.Log4j2;

@ControllerAdvice
@Log4j2
public class GlobalExceptionHandler {

	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<Response<Object>> handleDataAccessException(final DataAccessException ex,
			final WebRequest request) {

		log.error("Excepción de acceso a datos [DataAccessException] en la solicitud: {}. Causa raíz: {}",
				request.getDescription(false), ex.getMostSpecificCause().getMessage(), ex);

		return Response.internalServerError("Ocurrió un error al procesar la solicitud en la base de datos.");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Response<Object>> handleGlobalException(final Exception ex, final WebRequest request) {

		log.error("Excepción genérica no controlada [Exception] en la solicitud: {}", request.getDescription(false),
				ex);

		return Response.internalServerError("Ocurrió un error inesperado.");
	}
}
