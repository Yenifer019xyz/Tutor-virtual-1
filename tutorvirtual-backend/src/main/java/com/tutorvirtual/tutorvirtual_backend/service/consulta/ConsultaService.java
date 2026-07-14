package com.tutorvirtual.tutorvirtual_backend.service.consulta;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.tutorvirtual.tutorvirtual_backend.entity.Consulta;
import com.tutorvirtual.tutorvirtual_backend.entity.Documento;
import com.tutorvirtual.tutorvirtual_backend.repository.ConsultaRepository;
import com.tutorvirtual.tutorvirtual_backend.service.documento.DocumentoService;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final DocumentoService documentoService;

    // Frases que indican que el tutor NO pudo responder correctamente (RF28)
    private static final String[] MARCADORES_DE_ERROR = {
        "Lo siento, aún no tengo información",
        "Error de comunicación con la IA",
        "Error en el formato de respuesta",
        "Error al procesar la respuesta",
        "Estoy recibiendo muchas consultas en este momento"
    };

    public ConsultaService(ConsultaRepository consultaRepository, DocumentoService documentoService) {
        this.consultaRepository = consultaRepository;
        this.documentoService = documentoService;
    }

    // RF21 / RF23: registra cada consulta realizada, con fecha/hora automatica
    public void guardarConsulta(String pregunta, String respuesta) {
        Consulta consulta = new Consulta();
        consulta.setPregunta(pregunta);
        consulta.setRespuesta(respuesta);
        consulta.setFechaHora(LocalDateTime.now());
        consulta.setRespondidaCorrectamente(esRespuestaValida(respuesta));
        consulta.setTramiteRelacionado(inferirTramiteRelacionado(pregunta));

        consultaRepository.save(consulta);
    }

    private boolean esRespuestaValida(String respuesta) {
        if (respuesta == null || respuesta.isBlank()) return false;

        for (String marcador : MARCADORES_DE_ERROR) {
            if (respuesta.contains(marcador)) {
                return false;
            }
        }
        return true;
    }

    // Asocia la consulta al documento/tramite cuyo nombre coincide mejor con la pregunta
    private String inferirTramiteRelacionado(String pregunta) {
        List<Documento> documentos = documentoService.listarDocumentos();
        String preguntaLower = pregunta.toLowerCase();

        String mejorTramite = null;
        int mejorScore = 0;

        for (Documento doc : documentos) {
            if (doc.getNombreArchivo() == null) continue;
            String nombre = doc.getNombreArchivo().toLowerCase();
            int score = 0;

            for (String palabra : preguntaLower.split("\\s+")) {
                if (palabra.length() > 3 && nombre.contains(palabra)) {
                    score++;
                }
            }

            if (score > mejorScore) {
                mejorScore = score;
                mejorTramite = doc.getNombreArchivo();
            }
        }

        return mejorTramite;
    }

    // RF22: listar todas las consultas
    public List<Consulta> listarTodas() {
        return consultaRepository.findAllByOrderByFechaHoraDesc();
    }

    // RF24: buscar por palabra clave
    public List<Consulta> buscarPorPalabraClave(String palabra) {
        return consultaRepository.buscarPorPalabraClave(palabra);
    }

    // RF25: estadisticas de tramites mas consultados
    public List<Map<String, Object>> obtenerEstadisticasPorTramite() {
        List<Object[]> resultados = consultaRepository.contarConsultasPorTramite();
        return resultados.stream().map(fila -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("tramite", fila[0]);
            item.put("totalConsultas", fila[1]);
            return item;
        }).toList();
    }

    // RF26: reporte de consultas por periodo (dia, semana, mes)
    public List<Consulta> generarReportePorPeriodo(String periodo) {
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime desde;

        switch (periodo.toLowerCase()) {
            case "dia":
                desde = LocalDate.now().atStartOfDay();
                break;
            case "semana":
                desde = LocalDate.now().minusDays(7).atStartOfDay();
                break;
            case "mes":
                desde = LocalDate.now().minusMonths(1).atStartOfDay();
                break;
            default:
                throw new IllegalArgumentException("Periodo inválido. Usa: dia, semana o mes");
        }

        return consultaRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(desde, ahora.with(LocalTime.MAX));
    }

    // RF27: eliminar un registro de consulta
    public void eliminarConsulta(Long id) {
        if (!consultaRepository.existsById(id)) {
            throw new RuntimeException("La consulta no existe");
        }
        consultaRepository.deleteById(id);
    }

    // RF28: consultas no respondidas correctamente
    public List<Consulta> listarNoRespondidasCorrectamente() {
        return consultaRepository.findByRespondidaCorrectamenteFalseOrderByFechaHoraDesc();
    }
}
