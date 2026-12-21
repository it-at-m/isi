package de.muenchen.isi.reportingeai.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Data;

@Data
public abstract class BaseEntityDto {

    private UUID id;

    private LocalDateTime createdDateTime;

    private LocalDateTime lastModifiedDateTime;
}
