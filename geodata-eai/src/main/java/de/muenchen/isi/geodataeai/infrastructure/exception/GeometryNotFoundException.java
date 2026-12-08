package de.muenchen.isi.geodataeai.infrastructure.exception;

public class GeometryNotFoundException extends Exception {

    public GeometryNotFoundException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public GeometryNotFoundException(final String message) {
        super(message);
    }
}
