package com.tutorvirtual.tutorvirtual_backend.repository;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tutorvirtual.tutorvirtual_backend.entity.Documento;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    long countBy(); 
    long countByFechaSubida(LocalDate fechaSubida);
}
