package org.axolotlj.iotcart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class IotcartApplication {

	protected IotcartApplication() {

	}

	public static void main(final String[] args) {
		SpringApplication.run(IotcartApplication.class, args);
	}

}
