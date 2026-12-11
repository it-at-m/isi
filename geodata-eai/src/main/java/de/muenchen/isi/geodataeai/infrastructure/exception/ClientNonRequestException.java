package de.muenchen.isi.geodataeai.infrastructure.exception;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ClientNonRequestException extends Exception {

    public ClientNonRequestException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public ClientNonRequestException(final String message) {
        super(message);
    }
}
