package com.tutorvirtual.tutorvirtual_backend.service.chat;

import org.springframework.stereotype.Service;

import com.tutorvirtual.tutorvirtual_backend.service.consulta.ConsultaService;
import com.tutorvirtual.tutorvirtual_backend.service.gemini.GeminiService;



@Service
public class ChatService {

    private final GeminiService geminiService;
    private final ConsultaService consultaService;

    public ChatService(GeminiService geminiService, ConsultaService consultaService) {
        this.geminiService = geminiService;
        this.consultaService = consultaService;
    }

    public String responderPregunta(String pregunta) {

    System.out.println("PREGUNTA RECIBIDA: " + pregunta);

    String respuesta = geminiService.generarRespuesta(pregunta);

    System.out.println("RESPUESTA DE GEMINI: " + respuesta);

    // RF21: registrar la consulta en el historial (Modulo 5)
    try {
        consultaService.guardarConsulta(pregunta, respuesta);
    } catch (Exception e) {
        System.err.println("⚠️ No se pudo guardar la consulta en el historial: " + e.getMessage());
    }

    return respuesta;
}

}
