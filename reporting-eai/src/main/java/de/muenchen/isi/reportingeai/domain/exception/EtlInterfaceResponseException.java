package de.muenchen.isi.reportingeai.domain.exception;

public class EtlInterfaceResponseException extends Exception {

    public EtlInterfaceResponseException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public EtlInterfaceResponseException(final String message) {
        super(message);
    }
}
