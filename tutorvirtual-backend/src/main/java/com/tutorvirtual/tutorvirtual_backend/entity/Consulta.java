package com.tutorvirtual.tutorvirtual_backend.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "consultas")
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(name = "pregunta", columnDefinition = "LONGTEXT", nullable = false)
    private String pregunta;

    @Lob
    @Column(name = "respuesta", columnDefinition = "LONGTEXT")
    private String respuesta;

    // RF23: fecha y hora de cada consulta
    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    // RF28: identificar consultas que no pudieron ser respondidas correctamente
    @Column(name = "respondida_correctamente", nullable = false)
    private boolean respondidaCorrectamente;

    // RF25: para estadisticas de tramites mas consultados (nombre del documento/fuente usado como contexto)
    @Column(name = "tramite_relacionado")
    private String tramiteRelacionado;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPregunta() { return pregunta; }
    public void setPregunta(String pregunta) { this.pregunta = pregunta; }

    public String getRespuesta() { return respuesta; }
    public void setRespuesta(String respuesta) { this.respuesta = respuesta; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public boolean isRespondidaCorrectamente() { return respondidaCorrectamente; }
    public void setRespondidaCorrectamente(boolean respondidaCorrectamente) { this.respondidaCorrectamente = respondidaCorrectamente; }

    public String getTramiteRelacionado() { return tramiteRelacionado; }
    public void setTramiteRelacionado(String tramiteRelacionado) { this.tramiteRelacionado = tramiteRelacionado; }
}
