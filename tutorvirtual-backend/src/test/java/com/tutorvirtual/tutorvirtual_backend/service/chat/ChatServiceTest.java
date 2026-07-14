package com.tutorvirtual.tutorvirtual_backend.service.chat;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.tutorvirtual.tutorvirtual_backend.service.consulta.ConsultaService;
import com.tutorvirtual.tutorvirtual_backend.service.gemini.GeminiService;

public class ChatServiceTest {

    @Mock
    private GeminiService geminiService;

    @Mock
    private ConsultaService consultaService;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        chatService = new ChatService(geminiService, consultaService);
    }

    // ======================================================
    // RESPUESTA CORRECTA
    // ======================================================

    @Test
    void deberiaResponderPreguntaCorrectamente() {

        String pregunta = "¿Cómo me matriculo?";
        String respuestaEsperada = "Debes ingresar al sistema académico.";

        when(geminiService.generarRespuesta(pregunta))
                .thenReturn(respuestaEsperada);

        String respuesta = chatService.responderPregunta(pregunta);

        assertNotNull(respuesta);
        assertEquals(respuestaEsperada, respuesta);

        verify(geminiService).generarRespuesta(pregunta);
        verify(consultaService).guardarConsulta(pregunta, respuestaEsperada);
    }

    // ======================================================
    // PREGUNTA VACÍA
    // ======================================================

    @Test
    void deberiaResponderPreguntaVacia() {

        String pregunta = "";
        String respuestaEsperada = "Pregunta vacía.";

        when(geminiService.generarRespuesta(pregunta))
                .thenReturn(respuestaEsperada);

        String respuesta = chatService.responderPregunta(pregunta);

        assertEquals(respuestaEsperada, respuesta);
    }

    // ======================================================
    // PREGUNTA NULL
    // ======================================================

    @Test
    void deberiaResponderPreguntaNull() {

        when(geminiService.generarRespuesta(null))
                .thenReturn("Pregunta inválida");

        String respuesta = chatService.responderPregunta(null);

        assertEquals("Pregunta inválida", respuesta);
    }

    // ======================================================
    // RESPUESTA VACÍA
    // ======================================================

    @Test
    void deberiaRetornarRespuestaVacia() {

        String pregunta = "Hola";

        when(geminiService.generarRespuesta(pregunta))
                .thenReturn("");

        String respuesta = chatService.responderPregunta(pregunta);

        assertTrue(respuesta.isEmpty());
    }

    // ======================================================
    // ERROR EN GEMINI
    // ======================================================

    @Test
    void deberiaLanzarExcepcionCuandoGeminiFalla() {

        String pregunta = "Hola";

        when(geminiService.generarRespuesta(pregunta))
                .thenThrow(new RuntimeException("Error en Gemini"));

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> chatService.responderPregunta(pregunta));

        assertEquals("Error en Gemini", error.getMessage());
    }
}
