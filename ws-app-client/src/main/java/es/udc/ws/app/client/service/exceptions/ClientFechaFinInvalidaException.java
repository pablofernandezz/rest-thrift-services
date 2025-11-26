package es.udc.ws.app.client.service.exceptions;

public class ClientFechaFinInvalidaException extends Exception {

    private final String fechaFin;

    public ClientFechaFinInvalidaException(String fechaFin) {
        super("La fecha de fin \"" + fechaFin + "\" debe ser una fecha futura.");
        this.fechaFin = fechaFin;
    }

    public String getFechaFin() {
        return fechaFin;
    }
}