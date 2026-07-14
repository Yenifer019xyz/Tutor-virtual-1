package com.tutorvirtual.tutorvirtual_backend.service.gemini;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.tutorvirtual.tutorvirtual_backend.entity.Documento;
import com.tutorvirtual.tutorvirtual_backend.service.documento.DocumentoService;


@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    // Cuántos documentos máximo se incluyen en el contexto por consulta
    private static final int MAX_DOCUMENTOS_CONTEXTO = 2;
    // Cuántos caracteres máximo de cada documento se incluyen
    private static final int MAX_CHARS_POR_DOCUMENTO = 700;
    // Reintentos ante error 429 (rate limit)
    private static final int MAX_REINTENTOS = 2;
    private static final long ESPERA_ENTRE_REINTENTOS_MS = 3000;

    private final RestTemplate restTemplate = new RestTemplate();
    private final DocumentoService documentoService;

    public GeminiService(DocumentoService documentoService) {
        this.documentoService = documentoService;
    }

    public String generarRespuesta(String pregunta) {

        List<Documento> documentos = documentoService.listarDocumentos();

        if (documentos.isEmpty()) {
            return "Lo siento, aún no tengo información cargada sobre trámites.";
        }

        String contexto = construirContexto(documentos, pregunta);
        String preguntaLimpia = pregunta.replaceAll("[\\r\\n]+", " ").replace("\"", "\\\"").trim();

        String prompt = """
        Eres un asistente virtual amigable de la UNAMBA llamado "Tutor Virtual".
        Tu objetivo es ayudar a estudiantes con sus trámites de forma cálida y profesional.

        INFORMACIÓN DISPONIBLE:
        %s

        INSTRUCCIONES:
        - Sé conversacional y amigable. Usa emojis ocasionalmente
        - Si te saludan, saluda de vuelta cálidamente
        - Si preguntan por un trámite, explica los pasos de forma clara y estructurada.
        - Si no tienes información, sé honesto y sugiere alternativas.

        PREGUNTA DEL ESTUDIANTE:
        %s
        """.formatted(contexto, preguntaLimpia);

        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> contentMap = Map.of("parts", List.of(part));
        Map<String, Object> body = Map.of("contents", List.of(contentMap));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        // Construimos la URL a partir de la propiedad configurada (ya no hardcodeada)
        String url = apiUrl + (apiUrl.contains("?") ? "&" : "?") + "key=" + apiKey;

        return ejecutarConReintentos(url, request, 0);
    }

    private String ejecutarConReintentos(String url, HttpEntity<Map<String, Object>> request, int intento) {
        try {
            System.out.println("🚀 Enviando petición a Gemini (intento " + (intento + 1) + ")...");
            Map response = restTemplate.postForObject(url, request, Map.class);
            return extraerTexto(response);

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode().value() == 429) {
                System.err.println("⚠️ 429 recibido (cuota/rate limit). Intento " + (intento + 1));

                if (intento < MAX_REINTENTOS) {
                    try {
                        Thread.sleep(ESPERA_ENTRE_REINTENTOS_MS);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                    return ejecutarConReintentos(url, request, intento + 1);
                }

                return "Estoy recibiendo muchas consultas en este momento (límite de cuota de la IA). "
                     + "Por favor intenta de nuevo en unos segundos 🙏";
            }

            System.err.println("❌ Error HTTP detallado: " + e.getResponseBodyAsString());
            return "Error de comunicación con la IA: " + e.getStatusCode();

        } catch (org.springframework.web.client.HttpServerErrorException e) {
            // 503 (modelo sobrecargado) u otros errores 5xx del lado de Google
            System.err.println("⚠️ Error " + e.getStatusCode() + " del servidor de Gemini (posible sobrecarga). Intento " + (intento + 1));

            if (intento < MAX_REINTENTOS) {
                try {
                    Thread.sleep(ESPERA_ENTRE_REINTENTOS_MS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                return ejecutarConReintentos(url, request, intento + 1);
            }

            return "El servicio de IA está temporalmente sobrecargado. Por favor intenta de nuevo en unos momentos 🙏";

        } catch (Exception e) {
            System.err.println("❌ Error crítico: " + e.getMessage());
            e.printStackTrace();
            return "Error al procesar la respuesta con IA.";
        }
    }

    private String extraerTexto(Map response) {
        if (response != null && response.containsKey("candidates")) {
            List candidates = (List) response.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map candidate = (Map) candidates.get(0);
                if (candidate.containsKey("content")) {
                    Map content = (Map) candidate.get("content");
                    List parts = (List) content.get("parts");
                    if (parts != null && !parts.isEmpty()) {
                        Map partObj = (Map) parts.get(0);
                        Object texto = partObj.get("text");
                        if (texto != null) {
                            System.out.println("✅ ¡Respuesta generada con éxito!");
                            return texto.toString();
                        }
                    }
                }
            }
        }

        System.err.println("❌ Estructura JSON inesperada: " + response);
        return "Error en el formato de respuesta del servidor de IA.";
    }

    /**
     * Construye el contexto limitando cuántos documentos y cuántos caracteres
     * de cada uno se envían, para reducir el consumo de tokens por consulta.
     * Prioriza documentos cuyo nombre coincide con palabras de la pregunta.
     */
    private String construirContexto(List<Documento> documentos, String pregunta) {
        String preguntaLower = pregunta.toLowerCase();

        List<Documento> ordenados = documentos.stream()
            .sorted((a, b) -> {
                int score = relevancia(b, preguntaLower) - relevancia(a, preguntaLower);
                return score;
            })
            .limit(MAX_DOCUMENTOS_CONTEXTO)
            .toList();

        StringBuilder contexto = new StringBuilder();
        contexto.append("Base de conocimientos de trámites UNAMBA: ");

        for (Documento doc : ordenados) {
            contexto.append(" Fuente: ").append(doc.getNombreArchivo()).append(" -> ");

            String contenido = doc.getContenidoTexto();
            if (contenido != null && !contenido.isBlank()) {
                String textoLimpio = contenido.replaceAll("[\\r\\n]+", " ")
                                              .replace("\"", "\\\"")
                                              .trim();

                if (textoLimpio.length() > MAX_CHARS_POR_DOCUMENTO) {
                    contexto.append(textoLimpio.substring(0, MAX_CHARS_POR_DOCUMENTO)).append("... ");
                } else {
                    contexto.append(textoLimpio).append(" ");
                }
            }
        }

        return contexto.toString();
    }

    private int relevancia(Documento doc, String preguntaLower) {
        if (doc.getNombreArchivo() == null) return 0;
        String nombre = doc.getNombreArchivo().toLowerCase();
        int score = 0;
        for (String palabra : preguntaLower.split("\\s+")) {
            if (palabra.length() > 3 && nombre.contains(palabra)) {
                score++;
            }
        }
        return score;
    }
}
