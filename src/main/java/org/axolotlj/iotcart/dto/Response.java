package org.axolotlj.iotcart.dto;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Response<T>(
		String status,
		String message,
		T data,
		List<ErrorDetail> errors
) {

	public static final String STATUS_SUCCESS = "success";
	public static final String STATUS_ERROR = "error";

	private static <T> Response<T> success(final String message, final T data) {
		return new Response<>(STATUS_SUCCESS, message, data, null);
	}

	private static <T> Response<T> error(final String message, final List<ErrorDetail> errors) {
		return new Response<>(STATUS_ERROR, message, null, errors);
	}

	public static <T> ResponseEntity<Response<T>> ok(final T data) {
		return ResponseEntity.ok(success("Operación exitosa", data));
	}

	public static <T> ResponseEntity<Response<T>> ok(final String message, final T data) {
		return ResponseEntity.ok(success(message, data));
	}

	public static <T> ResponseEntity<Response<T>> ok() {
		return ResponseEntity.ok(success("Operación exitosa", null));
	}

	public static <T> ResponseEntity<Response<T>> created(final T data) {
		return ResponseEntity.status(HttpStatus.CREATED).body(success("Recurso creado con éxito", data));
	}

	public static <T> ResponseEntity<Response<T>> noContent() {
		return ResponseEntity.noContent().build();
	}

	public static <T> ResponseEntity<Response<T>> badRequest(final String message, final List<ErrorDetail> errors) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error(message, errors));
	}

	public static <T> ResponseEntity<Response<T>> unauthorized(final String message) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error(message, null));
	}

	public static <T> ResponseEntity<Response<T>> forbidden(final String message) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error(message, null));
	}

	public static <T> ResponseEntity<Response<T>> notFound(final String message) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error(message, null));
	}

	public static <T> ResponseEntity<Response<T>> internalServerError(final String message) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error(message, null));
	}

	public static <T> ResponseEntity<Response<T>> internalServerError() {
		return internalServerError("Error interno del servidor");
	}
}
