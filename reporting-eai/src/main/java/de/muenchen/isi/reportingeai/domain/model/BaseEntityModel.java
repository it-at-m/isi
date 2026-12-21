package de.muenchen.isi.reportingeai.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Data
public abstract class BaseEntityModel {

    private UUID id;

    private LocalDateTime createdDateTime;

    private LocalDateTime lastModifiedDateTime;
}
