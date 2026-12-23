package com.petcare.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.petcare.auth.entity.Auditoria;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
}
