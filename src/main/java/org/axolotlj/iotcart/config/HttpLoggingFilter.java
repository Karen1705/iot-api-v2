package org.axolotlj.iotcart.config;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

/**
 * Filtro para registrar todas las solicitudes y respuestas HTTP con formato
 * JSON estilizado.
 */
@Component
@Log4j2
@RequiredArgsConstructor
public class HttpLoggingFilter extends OncePerRequestFilter {

	private final ObjectMapper objectMapper;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		if (isAsyncDispatch(request)) {
			filterChain.doFilter(request, response);
		} else {
			doFilterWrapped(new ContentCachingRequestWrapper(request), new ContentCachingResponseWrapper(response),
					filterChain);
		}
	}

	protected void doFilterWrapped(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response,
			FilterChain filterChain) throws ServletException, IOException {
		try {
			filterChain.doFilter(request, response);
		} finally {
			logRequest(request);
			logResponse(response);
			response.copyBodyToResponse();
		}
	}

	private void logRequest(ContentCachingRequestWrapper request) {
		String queryString = request.getQueryString();
		log.info("HTTP Request  : [{} {}]{}", request.getMethod(), request.getRequestURI(),
				queryString != null ? "?" + queryString : "");

		byte[] content = request.getContentAsByteArray();
		if (content.length > 0) {
			log.info("Request Body :\n{}", formatJson(getPayload(content, request.getCharacterEncoding())));
		}
	}

	private void logResponse(ContentCachingResponseWrapper response) {
		log.info("HTTP Response : [Status {}]", response.getStatus());

		byte[] content = response.getContentAsByteArray();
		if (content.length > 0) {
			log.info("Response Body:\n{}", formatJson(getPayload(content, response.getCharacterEncoding())));
		}
	}

	/**
	 * Formatea un string JSON para que sea legible (pretty-print). Si no es un JSON
	 * válido, devuelve el string original.
	 */
	private String formatJson(String payload) {
		if (payload == null || payload.isBlank()) {
			return payload;
		}
		try {
			Object json = objectMapper.readValue(payload, Object.class);
			return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json);
		} catch (Exception e) {
			return payload;
		}
	}

	private String getPayload(byte[] content, String encoding) {
		try {
			return new String(content, encoding);
		} catch (UnsupportedEncodingException e) {
			return "[unsupported encoding]";
		}
	}
}
