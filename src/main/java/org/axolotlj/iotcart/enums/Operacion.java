package org.axolotlj.iotcart.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Operacion {

	ADELANTE(1, "Adelante", "ADELANTE"),
	ATRAS(2, "Atrás", "ATRAS"),
	DETENER(3, "Detener", "DETENER"),

	VUELTA_ADELANTE_DERECHA(4, "Vuelta adelante derecha", "VUELTA_ADELANTE_DER"),
	VUELTA_ADELANTE_IZQUIERDA(5, "Vuelta adelante izquierda", "VUELTA_ADELANTE_IZQ"),

	VUELTA_ATRAS_DERECHA(6, "Vuelta atrás derecha", "VUELTA_ATRAS_DER"),
	VUELTA_ATRAS_IZQUIERDA(7, "Vuelta atrás izquierda", "VUELTA_ATRAS_IZQ"),

	GIRO_90_DERECHA(8, "Giro 90° derecha", "GIRO_90_DER"),
	GIRO_90_IZQUIERDA(9, "Giro 90° izquierda", "GIRO_90_IZQ"),

	GIRO_360_DERECHA(10, "Giro 360° derecha", "GIRO_360_DER"),
	GIRO_360_IZQUIERDA(11, "Giro 360° izquierda", "GIRO_360_IZQ");

	private final int id;
	private final String descripcion;
	private final String codigoProtocolo;

	/**
	 * Obtiene la operación a partir de su código de protocolo o nombre.
	 *
	 * @param code Código a buscar.
	 * @return La operación encontrada.
	 * @throws IllegalArgumentException si no se encuentra la operación.
	 */
	public static Operacion fromCodigo(String code) {
		if (code == null) {
			throw new IllegalArgumentException("El código de operación no puede ser nulo");
		}
		for (Operacion op : values()) {
			if (op.name().equalsIgnoreCase(code) || op.codigoProtocolo.equalsIgnoreCase(code)) {
				return op;
			}
		}
		throw new IllegalArgumentException("No se encontró una operación para el código: " + code);
	}
}
