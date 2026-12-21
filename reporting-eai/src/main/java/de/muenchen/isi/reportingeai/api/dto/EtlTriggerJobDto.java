package de.muenchen.isi.reportingeai.api.dto;

import java.util.List;
import lombok.Data;

@Data
public class EtlTriggerJobDto {

    private String jobname;

    private List<KeyValueDto> parameters;
}
