package com.tutorvirtual.tutorvirtual_backend.service.documento;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.tutorvirtual.tutorvirtual_backend.entity.Documento;
import com.tutorvirtual.tutorvirtual_backend.repository.DocumentoRepository;

public class DocumentoServiceTest {

    @Mock
    private DocumentoRepository documentoRepository;

    private DocumentoService documentoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        documentoService = new DocumentoService(documentoRepository);
    }

    // ======================================================
    // GUARDAR DOCUMENTO
    // ======================================================

    @Test
    void deberiaGuardarDocumento() {

        Documento documento = new Documento();
        documento.setId(1L);

        when(documentoRepository.save(documento))
                .thenReturn(documento);

        Documento resultado = documentoService.guardarDocumento(documento);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());

        verify(documentoRepository).save(documento);
    }

    @Test
    void deberiaGuardarDocumentoNull() {

        when(documentoRepository.save(null))
                .thenReturn(null);

        Documento resultado = documentoService.guardarDocumento(null);

        assertNull(resultado);
    }

    // ======================================================
    // OBTENER POR ID
    // ======================================================

    @Test
    void deberiaObtenerDocumentoPorId() {

        Documento documento = new Documento();
        documento.setId(1L);

        when(documentoRepository.findById(1L))
                .thenReturn(Optional.of(documento));

        Documento resultado = documentoService.obtenerPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void deberiaLanzarErrorSiNoExisteDocumento() {

        when(documentoRepository.findById(1L))
                .thenReturn(Optional.empty());

        RuntimeException error = assertThrows(
                RuntimeException.class,
                () -> documentoService.obtenerPorId(1L));

        assertEquals("Documento no encontrado", error.getMessage());
    }

    // ======================================================
    // BUSCAR POR ID
    // ======================================================

    @Test
    void deberiaBuscarDocumentoPorId() {

        Documento documento = new Documento();
        documento.setId(1L);

        when(documentoRepository.findById(1L))
                .thenReturn(Optional.of(documento));

        Documento resultado = documentoService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void deberiaRetornarNullSiNoExisteDocumento() {

        when(documentoRepository.findById(1L))
                .thenReturn(Optional.empty());

        Documento resultado = documentoService.buscarPorId(1L);

        assertNull(resultado);
    }

    // ======================================================
    // LISTAR DOCUMENTOS
    // ======================================================

    @Test
    void deberiaListarDocumentos() {

        Documento doc1 = new Documento();
        Documento doc2 = new Documento();

        when(documentoRepository.findAll())
                .thenReturn(Arrays.asList(doc1, doc2));

        var lista = documentoService.listarDocumentos();

        assertEquals(2, lista.size());
    }

    @Test
    void deberiaRetornarListaVacia() {

        when(documentoRepository.findAll())
                .thenReturn(Collections.emptyList());

        var lista = documentoService.listarDocumentos();

        assertTrue(lista.isEmpty());
    }

    // ======================================================
    // ELIMINAR DOCUMENTO
    // ======================================================

    @Test
    void deberiaEliminarDocumento() {

        documentoService.eliminarDocumento(1L);

        verify(documentoRepository).deleteById(1L);
    }

    // ======================================================
    // CONTAR DOCUMENTOS HOY
    // ======================================================

    @Test
    void deberiaContarDocumentosHoyConQuery() {

        String fechaHoy = LocalDate.now().toString();

        when(documentoRepository.contarPorFecha(fechaHoy))
                .thenReturn(5L);

        long resultado = documentoService.contarDocumentosHoy();

        assertEquals(5L, resultado);
    }

    @Test
    void deberiaContarDocumentosHoyConFallbackManual() {

        String fechaHoy = LocalDate.now().toString();

        Documento doc1 = new Documento();
        doc1.setFechaSubida(fechaHoy + " 10:00:00");

        Documento doc2 = new Documento();
        doc2.setFechaSubida(fechaHoy + " 12:00:00");

        Documento doc3 = new Documento();
        doc3.setFechaSubida("2025-01-01 09:00:00");

        when(documentoRepository.contarPorFecha(fechaHoy))
                .thenReturn(0L);

        when(documentoRepository.findAll())
                .thenReturn(Arrays.asList(doc1, doc2, doc3));

        long resultado = documentoService.contarDocumentosHoy();

        assertEquals(2L, resultado);
    }

    @Test
    void deberiaRetornarCeroSiNoHayDocumentosHoy() {

        String fechaHoy = LocalDate.now().toString();

        when(documentoRepository.contarPorFecha(fechaHoy))
                .thenReturn(0L);

        when(documentoRepository.findAll())
                .thenReturn(Collections.emptyList());

        long resultado = documentoService.contarDocumentosHoy();

        assertEquals(0L, resultado);
    }
}