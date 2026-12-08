package de.muenchen.isi.reportingeai.domain.service;

import de.muenchen.isi.reportingeai.domain.mapper.ReportingDomainMapper;
import de.muenchen.isi.reportingeai.domain.model.AbfrageModel;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import de.muenchen.isi.reportingeai.infrastructure.repository.AbfrageReportingRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AbfrageReportingService {

    private final AbfrageReportingRepository abfrageReportingRepository;

    private final ReportingDomainMapper reportingDomainMapper;

    /**
     * Speichert die Abfrage mit den reportingrelevanten Informationen.
     *
     * @param abfrage {@link AbfrageModel} mit den reportingrelevanten Informationen.
     */
    public void save(final AbfrageModel abfrage) {
        final var abfrageOpt = abfrageReportingRepository.findByAbfrageIdAndArtAbfrage(
            abfrage.getId(),
            abfrage.getArtAbfrage()
        );
        Abfrage entity;
        if (abfrageOpt.isEmpty()) {
            entity = reportingDomainMapper.model2Entity(abfrage);
        } else {
            final var source = reportingDomainMapper.model2Entity(abfrage);
            final var target = abfrageOpt.get();
            entity = reportingDomainMapper.entity2TargetEntity(source, target);
        }
        abfrageReportingRepository.saveAndFlush(entity);
    }

    /**
     * Löscht die Abfrage mit den reportingrelevanten Informationen.
     *
     * @param id         der zu löschenden Abfrage.
     * @param artAbfrage zur Identifizierung des Abfragetyps.
     */
    public void deleteById(final UUID id, final ArtAbfrage artAbfrage) {
        abfrageReportingRepository.findByAbfrageIdAndArtAbfrage(id, artAbfrage).ifPresent(abfrage -> {
            abfrageReportingRepository.delete(abfrage);
            abfrageReportingRepository.flush();
        });
    }
}
