package com.tutorvirtual.tutorvirtual_backend.service.categoria;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.tutorvirtual.tutorvirtual_backend.entity.Categoria;
import com.tutorvirtual.tutorvirtual_backend.entity.Documento;
import com.tutorvirtual.tutorvirtual_backend.repository.CategoriaRepository;
import com.tutorvirtual.tutorvirtual_backend.repository.DocumentoRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final DocumentoRepository documentoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, DocumentoRepository documentoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.documentoRepository = documentoRepository;
    }

    // Listar categorías junto con la cantidad de documentos asociados
    public List<Map<String, Object>> listarConConteo() {
        List<Categoria> categorias = categoriaRepository.findAllByOrderByNombreAsc();

        return categorias.stream().map(cat -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", cat.getId());
            item.put("nombre", cat.getNombre());
            item.put("fechaCreacion", cat.getFechaCreacion());
            item.put("totalDocumentos", documentoRepository.countByCategoriaIgnoreCase(cat.getNombre()));
            return item;
        }).toList();
    }

    public Categoria crear(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio");
        }

        String nombreLimpio = nombre.trim();

        if (categoriaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(nombreLimpio);
        categoria.setFechaCreacion(LocalDateTime.now());

        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(Long id, String nuevoNombre) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("La categoría no existe"));

        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio");
        }

        String nombreLimpio = nuevoNombre.trim();
        String nombreAnterior = categoria.getNombre();

        if (!nombreAnterior.equalsIgnoreCase(nombreLimpio)
                && categoriaRepository.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        categoria.setNombre(nombreLimpio);
        Categoria actualizada = categoriaRepository.save(categoria);

        // Actualiza también el texto de categoría en los documentos ya asociados
        List<Documento> documentos = documentoRepository.findByCategoriaIgnoreCase(nombreAnterior);
        for (Documento doc : documentos) {
            doc.setCategoria(nombreLimpio);
            documentoRepository.save(doc);
        }

        return actualizada;
    }

    // Al eliminar una categoría, los documentos asociados quedan sin categoría ("Sin categoría")
    public void eliminar(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("La categoría no existe"));

        List<Documento> documentos = documentoRepository.findByCategoriaIgnoreCase(categoria.getNombre());
        for (Documento doc : documentos) {
            doc.setCategoria("Sin categoría");
            documentoRepository.save(doc);
        }

        categoriaRepository.deleteById(id);
    }
}
