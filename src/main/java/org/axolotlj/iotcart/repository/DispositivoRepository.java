package org.axolotlj.iotcart.repository;

import java.util.Optional;

import org.axolotlj.iotcart.entity.Dispositivo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DispositivoRepository extends JpaRepository<Dispositivo, Integer> {

	Optional<Dispositivo> findByNombreDispositivo(String nombreDispositivo);
}
