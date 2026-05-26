package org.axolotlj.iotcart.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Obstaculo {

	OBS_ADELANTE("Adelante"),
	OBS_ADELANTE_IZQ("Adelante-Izquierda"),
	OBS_ADELANTE_DER("Adelante-Derecha"),
	OBS_ADELANTE_IZQ_DER("Adelante-Izquierda-Derecha"),
	OBS_RETROCEDE("Retrocede");

	private final String descripcion;
}
