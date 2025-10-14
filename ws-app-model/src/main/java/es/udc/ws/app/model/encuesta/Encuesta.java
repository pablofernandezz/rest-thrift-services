package es.udc.ws.app.model.encuesta;

import java.time.LocalDateTime;
import java.util.Objects;

public class Encuesta {

    private Long encuestaId;
    private String pregunta;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaFinalizacion;
    private boolean cancelado;
    private boolean positiva;

    public Encuesta(String pregunta, LocalDateTime fechaFinalizacion) {
        this.pregunta = pregunta;
        this.fechaFinalizacion = fechaFinalizacion;
        this.fechaCreacion = LocalDateTime.now().withNano(0);
        this.cancelado = false;
    }

    public Encuesta(Long encuestaId, String pregunta, LocalDateTime fechaCreacion, LocalDateTime fechaFinalizacion, boolean cancelado, boolean positiva) {
        this(pregunta, fechaFinalizacion);
        this.encuestaId = encuestaId;
        this.fechaCreacion = fechaCreacion;
        this.cancelado = cancelado;
        this.positiva = positiva;
    }

    //Getters-Setters
    public Long getEncuestaId() {
        return encuestaId;
    }

    public void setEncuestaId(Long encuestaId) {
        this.encuestaId = encuestaId;
    }

    public String getPregunta() {
        return pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public LocalDateTime getfechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    public void setFechaFinalizacion(LocalDateTime fechaFinalizacion) {
        this.fechaFinalizacion = fechaFinalizacion;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public void setCancelado(boolean cancelado) {
        this.cancelado = cancelado;
    }

    public boolean isPositiva() {
        return positiva;
    }

    public void setPositiva(boolean positiva) {
        this.positiva = positiva;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Encuesta encuesta = (Encuesta) o;
        return cancelado == encuesta.cancelado && positiva == encuesta.positiva &&
                Objects.equals(encuestaId, encuesta.encuestaId) &&
                Objects.equals(pregunta, encuesta.pregunta) &&
                Objects.equals(fechaCreacion, encuesta.fechaCreacion) &&
                Objects.equals(fechaFinalizacion, encuesta.fechaFinalizacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(encuestaId, pregunta, fechaCreacion, fechaFinalizacion, cancelado, positiva);
    }
}
