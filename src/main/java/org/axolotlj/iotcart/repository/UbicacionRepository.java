package org.axolotlj.iotcart.repository;

import java.math.BigDecimal;
import java.util.Optional;

import org.axolotlj.iotcart.entity.Ubicacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UbicacionRepository extends JpaRepository<Ubicacion, Integer> {

	Optional<Ubicacion> findByPaisAndCiudadAndLatitudAndLongitud(String pais, String ciudad, BigDecimal latitud,
			BigDecimal longitud);
}
