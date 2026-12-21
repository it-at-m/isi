package de.muenchen.isi.reportingeai.domain.model.EtlInterface;

import java.util.List;
import lombok.Data;

@Data
public class EtlTriggerJobModel {

    private String jobname;

    private List<KeyValueModel> parameters;
}
