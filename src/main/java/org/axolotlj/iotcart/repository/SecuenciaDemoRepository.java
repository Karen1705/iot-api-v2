package org.axolotlj.iotcart.repository;

import java.util.List;

import org.axolotlj.iotcart.entity.SecuenciaDemo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SecuenciaDemoRepository extends JpaRepository<SecuenciaDemo, Integer> {

	@Query("SELECT s FROM SecuenciaDemo s ORDER BY s.fechaCreacion DESC LIMIT 20")
	List<SecuenciaDemo> findTop20Recent();
}
