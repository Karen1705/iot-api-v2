package org.axolotlj.iotcart.repository;

import java.util.List;

import org.axolotlj.iotcart.entity.BitacoraEvento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BitacoraEventoRepository extends JpaRepository<BitacoraEvento, Long> {

	@Query("SELECT be FROM BitacoraEvento be WHERE be.dispositivo.nombreDispositivo = :nombre AND be.operacion IS NOT NULL ORDER BY be.fechaEvento DESC")
	List<BitacoraEvento> findLatestMovimientos(@Param("nombre")
	String nombreDispositivo, Pageable pageable);

	@Query("SELECT be FROM BitacoraEvento be WHERE be.dispositivo.nombreDispositivo = :nombre AND be.obstaculo IS NOT NULL ORDER BY be.fechaEvento DESC")
	List<BitacoraEvento> findLatestObstaculos(@Param("nombre")
	String nombreDispositivo, Pageable pageable);
}
