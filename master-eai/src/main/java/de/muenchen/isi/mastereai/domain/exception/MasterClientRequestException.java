package de.muenchen.isi.mastereai.domain.exception;

import lombok.EqualsAndHashCode;
import lombok.ToString;

@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class MasterClientRequestException extends Exception {

    public MasterClientRequestException(final String message, final Throwable cause) {
        super(message, cause);
    }

    public MasterClientRequestException(final String message) {
        super(message);
    }
}
