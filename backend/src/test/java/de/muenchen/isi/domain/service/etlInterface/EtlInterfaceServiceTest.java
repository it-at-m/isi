package de.muenchen.isi.domain.service.etlInterface;

import de.muenchen.isi.domain.exception.ReportingException;

import de.muenchen.isi.infrastructure.repository.etlInterface.EtlInterfaceRepository;
import de.muenchen.isi.reporting.client.model.EtlTriggerJobDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EtlInterfaceServiceTest {

    private EtlInterfaceService etlInterfaceService;

    @Mock
    private EtlInterfaceRepository etlInterfaceRepository;

    @BeforeEach
    public void beforeEach() {
        this.etlInterfaceService = Mockito.spy(new EtlInterfaceService(etlInterfaceRepository));
        Mockito.reset(etlInterfaceRepository);
    }

    @Test
    void triggerJob() throws ReportingException {
        var etlTriggerJobDto = new EtlTriggerJobDto();
        etlTriggerJobDto.setJobname(
                "bevoelkerungsdatenFuerKitaPlBs/Job_Bevoelkerungsdaten_fuer_KitaPlanungsbereiche.kjb");
        etlInterfaceService.etlInterfaceTriggerJob(etlTriggerJobDto);
        Mockito.verify(etlInterfaceService, Mockito.times(1)).etlInterfaceTriggerJob(etlTriggerJobDto);
    }
}
