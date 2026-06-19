package com.tutorvirtual.tutorvirtual_backend.service.documento;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.tutorvirtual.tutorvirtual_backend.entity.Documento;
import com.tutorvirtual.tutorvirtual_backend.repository.DocumentoRepository;

@Service
public class DocumentoService {

    private final DocumentoRepository documentoRepository;

    public DocumentoService(DocumentoRepository documentoRepository) {
        this.documentoRepository = documentoRepository;
    }

    public Documento guardarDocumento(Documento documento) {
        return documentoRepository.save(documento);
    }

    public List<Documento> listarDocumentos() {
        return documentoRepository.findAll();
    }
    public void eliminarDocumento(Long id) {
    documentoRepository.deleteById(id);
}
public Documento obtenerPorId(Long id) {
    return documentoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Documento no encontrado"));
}
public Documento buscarPorId(Long id) {
    return documentoRepository.findById(id).orElse(null);
}
public long contarDocumentosHoy() {
    return documentoRepository.countByFechaSubida(LocalDate.now());
}

}
