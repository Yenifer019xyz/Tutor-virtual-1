package com.tutorvirtual.tutorvirtual_backend.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tutorvirtual.tutorvirtual_backend.entity.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    // RF22: listar todas, ordenadas de más reciente a más antigua
    List<Consulta> findAllByOrderByFechaHoraDesc();

    // RF24: buscar consultas por palabra clave en la pregunta o respuesta
    // Se usa consulta nativa porque Hibernate 7 no permite LOWER() sobre columnas LONGTEXT/CLOB en JPQL
    @Query(value = "SELECT * FROM consultas WHERE LOWER(pregunta) LIKE LOWER(CONCAT('%', :palabra, '%')) " +
           "OR LOWER(respuesta) LIKE LOWER(CONCAT('%', :palabra, '%')) ORDER BY fecha_hora DESC",
           nativeQuery = true)
    List<Consulta> buscarPorPalabraClave(@Param("palabra") String palabra);

    // RF26: reporte de consultas por rango de fechas (dia, semana o mes segun lo que envie el front)
    List<Consulta> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime desde, LocalDateTime hasta);

    // RF25: agrupar por tramite relacionado para estadisticas
    @Query("SELECT c.tramiteRelacionado, COUNT(c) FROM Consulta c " +
           "WHERE c.tramiteRelacionado IS NOT NULL GROUP BY c.tramiteRelacionado ORDER BY COUNT(c) DESC")
    List<Object[]> contarConsultasPorTramite();

    // RF28: consultas que no pudieron ser respondidas correctamente
    List<Consulta> findByRespondidaCorrectamenteFalseOrderByFechaHoraDesc();
}
