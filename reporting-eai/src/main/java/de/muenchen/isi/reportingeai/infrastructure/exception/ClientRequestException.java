package de.muenchen.isi.reportingeai.infrastructure.exception;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ClientRequestException extends Exception {

    public ClientRequestException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public ClientRequestException(final String message) {
        super(message);
    }
}
