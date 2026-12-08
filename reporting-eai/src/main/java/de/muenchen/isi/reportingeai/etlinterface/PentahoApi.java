package de.muenchen.isi.reportingeai.etlinterface;

import lombok.Data;
import org.springframework.web.reactive.function.client.WebClient;

@Data
public class PentahoApi {

    private WebClient apiClient;
}
