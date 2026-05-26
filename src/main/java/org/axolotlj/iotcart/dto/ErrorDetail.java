package org.axolotlj.iotcart.dto;

public record ErrorDetail(
		String field,
		String message
) {
}
