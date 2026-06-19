package com.tutorvirtual.tutorvirtual_backend.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.tutorvirtual.tutorvirtual_backend.entity.Documento;
import com.tutorvirtual.tutorvirtual_backend.service.documento.DocumentoService;



@RestController
@RequestMapping("/api/documentos")
@CrossOrigin(origins = "*")
public class DocumentoController {

    private final DocumentoService documentoService;

    public DocumentoController(DocumentoService documentoService) {
        this.documentoService = documentoService;
    }

    // 📌 1️⃣ LISTAR DOCUMENTOS
    @GetMapping
    public ResponseEntity<List<Documento>> listarDocumentos() {
        return ResponseEntity.ok(documentoService.listarDocumentos());
    }

    // 📌 2️⃣ SUBIR DOCUMENTO PDF
    @PostMapping("/upload")
    public ResponseEntity<?> subirDocumento(
            @RequestParam("file") MultipartFile file,
            @RequestParam("categoria") String categoria
    ) {
        try {
            if (!"application/pdf".equals(file.getContentType())) {
                return ResponseEntity.badRequest().body("Solo se permiten archivos PDF");
            }

            String uploadDir = "uploads/documentos/";
            String nombreArchivo = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path rutaCompleta = Paths.get(uploadDir, nombreArchivo);

            Files.createDirectories(rutaCompleta.getParent());
            Files.write(rutaCompleta, file.getBytes());

            Documento documento = new Documento();
            documento.setNombreArchivo(nombreArchivo);
            documento.setCategoria(categoria);
            documento.setRutaArchivo(rutaCompleta.toString());
            documento.setFechaSubida(LocalDate.now().toString());
            documento.setTamañoArchivo(file.getSize() / (1024f * 1024f));

            documentoService.guardarDocumento(documento);

            return ResponseEntity.ok().body(
    Map.of(
        "mensaje", "Documento subido correctamente"
    )
);


        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error al subir el documento");
        }
    }

    // 📌 3️⃣ ELIMINAR DOCUMENTO
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarDocumento(@PathVariable Long id) {
        documentoService.eliminarDocumento(id);
        return ResponseEntity.ok().body(
    Map.of(
        "mensaje", "Documento eliminado correctamente"
    )
);

    }
   @GetMapping("/ver/{id}")
public ResponseEntity<?> verDocumento(@PathVariable Long id) {
    Documento doc = documentoService.buscarPorId(id);

    if (doc == null) {
        return ResponseEntity.notFound().build();
    }

    Path ruta = Paths.get(doc.getRutaArchivo());

    if (!Files.exists(ruta)) {
        return ResponseEntity.notFound().build();
    }

    try {
        byte[] archivo = Files.readAllBytes(ruta);

        return ResponseEntity.ok()
            .header("Content-Type", "application/pdf")
            .body(archivo);

    } catch (Exception e) {
        return ResponseEntity.internalServerError().build();
    }
}


@GetMapping("/descargar/{id}")
public ResponseEntity<?> descargarDocumento(@PathVariable Long id) {
    try {
        Documento documento = documentoService.obtenerPorId(id);

        java.nio.file.Path path = java.nio.file.Paths.get(documento.getRutaArchivo());

        if (!Files.exists(path)) {
            return ResponseEntity.notFound().build();
        }

        byte[] archivo = Files.readAllBytes(path);

        return ResponseEntity.ok()
                .header("Content-Disposition",
                        "attachment; filename=\"" + documento.getNombreArchivo() + "\"")
                .body(archivo);

    } catch (Exception e) {
        return ResponseEntity.internalServerError()
                .body("No se pudo descargar el documento");
    }
}
@PutMapping("/{id}")
public ResponseEntity<?> actualizarDocumento(
        @PathVariable Long id,
        @RequestParam("file") MultipartFile file,
        @RequestParam("categoria") String categoria
) {
    Documento doc = documentoService.buscarPorId(id);

    if (doc == null) {
        return ResponseEntity.notFound().build();
    }

    try {
        // 🗑️ eliminar archivo anterior
        Path rutaAnterior = Paths.get(doc.getRutaArchivo());
        if (Files.exists(rutaAnterior)) {
            Files.delete(rutaAnterior);
        }

        // 📁 guardar nuevo archivo
        String uploadDir = "uploads/documentos/";
        String nuevoNombre = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path nuevaRuta = Paths.get(uploadDir + nuevoNombre);

        Files.createDirectories(nuevaRuta.getParent());
        Files.write(nuevaRuta, file.getBytes());

        // ✏️ actualizar datos
        doc.setNombreArchivo(nuevoNombre);
        doc.setRutaArchivo(nuevaRuta.toString());
        doc.setCategoria(categoria);
        doc.setFechaSubida(LocalDate.now().toString());

        float tamañoMB = file.getSize() / (1024f * 1024f);
        doc.setTamañoArchivo(tamañoMB);

        documentoService.guardarDocumento(doc);

        return ResponseEntity.ok(
    Map.of("mensaje", "Documento actualizado correctamente")
);


    } catch (Exception e) {
        return ResponseEntity.internalServerError()
                .body("Error al actualizar documento");
    }
}
@GetMapping("/count/hoy")
public ResponseEntity<Long> contarDocumentosHoy() {
    return ResponseEntity.ok(
        documentoService.contarDocumentosHoy()
    );
}


}
