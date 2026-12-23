package com.petcare.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.petcare.auth.entity.Sesion;

public interface SesionRepository extends JpaRepository<Sesion, Long> {

	@EntityGraph(attributePaths = {"usuario", "usuario.rol"})
	Optional<Sesion> findByTokenHash(String tokenHash);
}
