package com.tutorvirtual.tutorvirtual_backend.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tutorvirtual.tutorvirtual_backend.entity.Consulta;
import com.tutorvirtual.tutorvirtual_backend.service.consulta.ConsultaService;

@RestController
@RequestMapping("/api/consultas")
@CrossOrigin(origins = "*")
public class ConsultaController {

    private final ConsultaService consultaService;

    public ConsultaController(ConsultaService consultaService) {
        this.consultaService = consultaService;
    }

    // RF22 / RF23: listar todas las consultas con fecha y hora
    @GetMapping
    public ResponseEntity<List<Consulta>> listarConsultas() {
        return ResponseEntity.ok(consultaService.listarTodas());
    }

    // RF24: buscar consultas mediante palabra clave
    @GetMapping("/buscar")
    public ResponseEntity<?> buscarPorPalabraClave(@RequestParam String palabra) {
        if (palabra == null || palabra.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Debes indicar una palabra clave"));
        }
        return ResponseEntity.ok(consultaService.buscarPorPalabraClave(palabra));
    }

    // RF25: estadisticas de tramites mas consultados
    @GetMapping("/estadisticas")
    public ResponseEntity<List<Map<String, Object>>> estadisticasPorTramite() {
        return ResponseEntity.ok(consultaService.obtenerEstadisticasPorTramite());
    }

    // RF26: reporte de consultas por periodo (dia | semana | mes)
    @GetMapping("/reporte")
    public ResponseEntity<?> reportePorPeriodo(@RequestParam String periodo) {
        try {
            return ResponseEntity.ok(consultaService.generarReportePorPeriodo(periodo));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // RF27: eliminar un registro de consulta
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarConsulta(@PathVariable Long id) {
        try {
            consultaService.eliminarConsulta(id);
            return ResponseEntity.ok(Map.of("mensaje", "Consulta eliminada correctamente"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // RF28: consultas que no pudieron ser respondidas correctamente
    @GetMapping("/no-respondidas")
    public ResponseEntity<List<Consulta>> listarNoRespondidas() {
        return ResponseEntity.ok(consultaService.listarNoRespondidasCorrectamente());
    }
}
