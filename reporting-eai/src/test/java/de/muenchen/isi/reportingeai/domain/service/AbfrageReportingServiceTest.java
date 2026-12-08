package de.muenchen.isi.reportingeai.domain.service;

import de.muenchen.isi.reportingeai.domain.mapper.ReportingDomainMapper;
import de.muenchen.isi.reportingeai.domain.mapper.ReportingDomainMapperImpl;
import de.muenchen.isi.reportingeai.domain.model.BauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import de.muenchen.isi.reportingeai.infrastructure.repository.AbfrageReportingRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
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
class AbfrageReportingServiceTest {

    private ReportingDomainMapper reportingDomainMapper = new ReportingDomainMapperImpl();

    @Mock
    private AbfrageReportingRepository abfrageReportingRepository;

    private AbfrageReportingService abfrageReportingService;

    @BeforeEach
    public void beforeEach() {
        this.abfrageReportingService = new AbfrageReportingService(abfrageReportingRepository, reportingDomainMapper);
        Mockito.reset(abfrageReportingRepository);
    }

    @Test
    void saveAbfrageIsNotPresent() {
        final var abfrage = new BauleitplanverfahrenModel();
        abfrage.setId(UUID.randomUUID());
        abfrage.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfrage.setName("Name der Abfrage");
        abfrage.setFristBearbeitung(LocalDate.of(2022, 1, 1));

        Mockito.when(
                abfrageReportingRepository.findByAbfrageIdAndArtAbfrage(abfrage.getId(), ArtAbfrage.BAULEITPLANVERFAHREN)).thenReturn(Optional.empty());

        abfrageReportingService.save(abfrage);

        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).findByAbfrageIdAndArtAbfrage(
                abfrage.getId(),
                ArtAbfrage.BAULEITPLANVERFAHREN);
        Mockito.verify(abfrageReportingRepository, Mockito.times(0)).delete(Mockito.any());

        final var entity = new Abfrage();
        entity.setAbfrageId(abfrage.getId());
        entity.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        entity.setName("Name der Abfrage");
        entity.setAbfragevarianten(List.of());
        entity.setFristBearbeitung(LocalDate.of(2022, 1, 1));
        entity.setBearbeitungshistorie(List.of());
        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).saveAndFlush(entity);
    }

    @Test
    void saveAbfrageIsPresent() {
        final var abfrage = new BauleitplanverfahrenModel();
        abfrage.setId(UUID.randomUUID());
        abfrage.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfrage.setName("Name der Abfrage");

        var entity = new Abfrage();
        entity.setId(UUID.randomUUID());
        entity.setAbfrageId(abfrage.getId());
        entity.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        entity.setName("Name der Abfrage Saved");
        entity.setAbfragevarianten(new ArrayList<>());
        entity.setBearbeitungshistorie(new ArrayList<>());
        Mockito.when(
                abfrageReportingRepository.findByAbfrageIdAndArtAbfrage(abfrage.getId(), ArtAbfrage.BAULEITPLANVERFAHREN)).thenReturn(Optional.of(entity));

        abfrageReportingService.save(abfrage);

        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).findByAbfrageIdAndArtAbfrage(
                abfrage.getId(),
                ArtAbfrage.BAULEITPLANVERFAHREN);
        Mockito.verify(abfrageReportingRepository, Mockito.times(0)).delete(entity);

        var expected = new Abfrage();
        expected.setId(entity.getId());
        expected.setAbfrageId(abfrage.getId());
        expected.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        expected.setName("Name der Abfrage");
        expected.setAbfragevarianten(List.of());
        expected.setBearbeitungshistorie(List.of());
        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).saveAndFlush(expected);
    }

    @Test
    void deleteByIdAbfrageIsNotPresent() {
        var entity = new Abfrage();
        entity.setId(UUID.randomUUID());
        entity.setAbfrageId(UUID.randomUUID());
        Mockito.when(
                abfrageReportingRepository.findByAbfrageIdAndArtAbfrage(
                        entity.getAbfrageId(),
                        ArtAbfrage.BAULEITPLANVERFAHREN))
                .thenReturn(Optional.empty());

        abfrageReportingService.deleteById(entity.getAbfrageId(), ArtAbfrage.BAULEITPLANVERFAHREN);

        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).findByAbfrageIdAndArtAbfrage(
                entity.getAbfrageId(),
                ArtAbfrage.BAULEITPLANVERFAHREN);
        Mockito.verify(abfrageReportingRepository, Mockito.times(0)).delete(Mockito.any());
    }

    @Test
    void deleteByIdAbfrageIsPresent() {
        var entity = new Abfrage();
        entity.setId(UUID.randomUUID());
        entity.setAbfrageId(UUID.randomUUID());
        entity.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        entity.setName("Name der Abfrage Saved");
        entity.setAbfragevarianten(List.of());
        Mockito.when(
                abfrageReportingRepository.findByAbfrageIdAndArtAbfrage(
                        entity.getAbfrageId(),
                        ArtAbfrage.BAULEITPLANVERFAHREN))
                .thenReturn(Optional.of(entity));

        abfrageReportingService.deleteById(entity.getAbfrageId(), ArtAbfrage.BAULEITPLANVERFAHREN);

        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).findByAbfrageIdAndArtAbfrage(
                entity.getAbfrageId(),
                ArtAbfrage.BAULEITPLANVERFAHREN);
        Mockito.verify(abfrageReportingRepository, Mockito.times(1)).delete(entity);
    }
}
