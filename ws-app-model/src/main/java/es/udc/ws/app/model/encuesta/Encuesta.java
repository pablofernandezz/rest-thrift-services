package es.udc.ws.app.model.encuesta;

import java.time.LocalDateTime;
import java.util.Objects;

public class Encuesta {

    private Long encuestaId;
    private String pregunta;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaFinalizacion;
    private boolean cancelado;
    private int respPositivas;
    private int respNegativas;

    public Encuesta(String pregunta, LocalDateTime fechaFinalizacion) {
        this.pregunta = pregunta;
        this.fechaFinalizacion = (fechaFinalizacion != null) ? fechaFinalizacion.withNano(0) : null;
        this.fechaCreacion = LocalDateTime.now().withNano(0);
        this.cancelado = false;
        this.respPositivas = 0;
        this.respNegativas = 0;
    }

    public Encuesta(Long encuestaId, String pregunta, LocalDateTime fechaCreacion, LocalDateTime fechaFinalizacion, boolean cancelado, int respPositivas, int respNegativas) {
        this(pregunta, fechaFinalizacion);
        this.encuestaId = encuestaId;
        this.fechaCreacion = (fechaCreacion != null) ? fechaCreacion.withNano(0) : null;
        this.cancelado = cancelado;
        this.respPositivas = respPositivas;
        this.respNegativas = respNegativas;   }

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

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = (fechaCreacion != null) ? fechaCreacion.withNano(0) : null;
    }

    public LocalDateTime getFechaFinalizacion() {
        return fechaFinalizacion;
    }

    public void setFechaFinalizacion(LocalDateTime fechaFinalizacion) {
        this.fechaFinalizacion = (fechaFinalizacion != null) ? fechaFinalizacion.withNano(0) : null;
    }

    public boolean isCancelado() {
        return cancelado;
    }

    public void setCancelado(boolean cancelado) {
        this.cancelado = cancelado;
    }

    public int getRespuestasPositivas() {
        return respPositivas;
    }

    public void setRespuestasPositivas(int respPositivas) {
        this.respPositivas = respPositivas;
    }

    public int getRespuestasNegativas() {
        return respNegativas;
    }

    public void setRespuestasNegativas(int respNegativas) {
        this.respNegativas = respNegativas;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Encuesta encuesta = (Encuesta) o;
        return cancelado == encuesta.cancelado &&
                respPositivas == encuesta.respPositivas &&
                respNegativas == encuesta.respNegativas &&
                Objects.equals(encuestaId, encuesta.encuestaId) &&
                Objects.equals(pregunta, encuesta.pregunta) &&
                Objects.equals(fechaCreacion, encuesta.fechaCreacion) &&
                Objects.equals(fechaFinalizacion, encuesta.fechaFinalizacion);
    }

    @Override
    public int hashCode() {
        return Objects.hash(encuestaId, pregunta, fechaCreacion, fechaFinalizacion, cancelado, respPositivas, respNegativas);
    }
}
