package de.muenchen.isi.reportingeai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import de.muenchen.isi.reportingeai.domain.exception.EtlInterfaceResponseException;
import de.muenchen.isi.reportingeai.domain.model.EtlInterface.EtlInterfaceResponseModel;
import de.muenchen.isi.reportingeai.domain.model.EtlInterface.EtlTriggerJobModel;
import de.muenchen.isi.reportingeai.etlinterface.PentahoApi;
import java.util.Arrays;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EtlInterfaceServiceTest {

    private EtlInterfaceService etlInterfaceService;

    @Mock
    private PentahoApi pentahoApi;

    @BeforeEach
    public void beforeEach() {
        this.etlInterfaceService = new EtlInterfaceService(this.pentahoApi);
        Mockito.reset(pentahoApi);
    }

    @Test
    void triggerJob() throws EtlInterfaceResponseException {
        final String JOBS_HOME = "/home/jobs";
        final String TRIGGER_JOB = "executeJob";

        final var jobInfo = new EtlTriggerJobModel();
        final var responseExpected = new EtlInterfaceResponseModel();
        final MultiValueMap<String, String> queryParametersExpected = new LinkedMultiValueMap<>();

        jobInfo.setJobname("path/jobname");

        responseExpected.setResult("OK");
        responseExpected.setId("26d57792-8d03-4c00-bcd3-53a763885ee0");
        responseExpected.setMessage("Job started");

        queryParametersExpected.put("job", Arrays.asList(JOBS_HOME + "/path/jobname"));

        final var queryParameter = etlInterfaceService.prepareQueryParameters(JOBS_HOME, jobInfo);

        assertThat(queryParameter, is(queryParametersExpected));

        final var result = etlInterfaceService.checkResponse(
            "<webresult><result>OK</result><message>Job started</message><id>26d57792-8d03-4c00-bcd3-53a763885ee0</id></webresult>"
        );
        assertThat(result, is(responseExpected));
    }

    @Test
    void triggerJobEtlInterfaceInvalidXmlResponse() {
        Assertions.assertThrows(EtlInterfaceResponseException.class, () ->
            etlInterfaceService.checkResponse("invalid xml")
        ); //JsonProcessingException
    }

    @Test
    void triggerJobEtlInterfaceNoResponse() {
        Assertions.assertThrows(EtlInterfaceResponseException.class, () -> etlInterfaceService.checkResponse(null)); // IllegalArgumentException
    }
}
