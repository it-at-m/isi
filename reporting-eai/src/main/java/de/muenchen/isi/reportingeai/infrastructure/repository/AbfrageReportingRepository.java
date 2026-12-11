package de.muenchen.isi.reportingeai.infrastructure.repository;

import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AbfrageReportingRepository extends JpaRepository<Abfrage, UUID> {
    Optional<Abfrage> findByAbfrageIdAndArtAbfrage(final UUID abfrageId, final ArtAbfrage artAbfrage);
}
