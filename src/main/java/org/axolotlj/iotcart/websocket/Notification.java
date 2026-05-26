package org.axolotlj.iotcart.websocket;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Notification<T> {

	private String eventType;

	private T payload;
}
