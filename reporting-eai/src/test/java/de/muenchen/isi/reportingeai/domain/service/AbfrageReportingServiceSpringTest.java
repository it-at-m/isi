package de.muenchen.isi.reportingeai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

import de.muenchen.isi.TestConstants;
import de.muenchen.isi.reportingeai.IsiReportingEaiApplication;
import de.muenchen.isi.reportingeai.domain.mapper.ReportingDomainMapper;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteBaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteBauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteWeiteresVerfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.InfrastrukturbedarfProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.LangfristigerBedarfModel;
import de.muenchen.isi.reportingeai.domain.model.PersonenProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.WeiteresVerfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.WohneinheitenProFoerderartProJahrModel;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import de.muenchen.isi.reportingeai.infrastructure.repository.AbfrageReportingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@ExtendWith(MockitoExtension.class)
@SpringBootTest(
    classes = { IsiReportingEaiApplication.class },
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles(profiles = { TestConstants.SPRING_UNIT_TEST_PROFILE, TestConstants.SPRING_NO_SECURITY_PROFILE })
@MockitoSettings(strictness = Strictness.LENIENT)
class AbfrageReportingServiceSpringTest {

    @Autowired
    private AbfrageReportingService abfrageReportingService;

    @Autowired
    AbfrageReportingRepository abfrageReportingRepository;

    @Autowired
    ReportingDomainMapper reportingDomainMapper;

    @Test
    @Transactional
    void saveAndDeleteBauleitplanverfahren() {
        final var abfrage = new BauleitplanverfahrenModel();
        abfrage.setId(UUID.randomUUID());
        abfrage.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfrage.setName("Das Bauleitplanverfahren");
        abfrage.setFristBearbeitung(LocalDate.of(2022, 1, 1));

        var abfragevariante = new AbfragevarianteBauleitplanverfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfragevariante.setName("Variante Bauleitplanverfahren");
        abfragevariante.setAbfragevariantenNr(1);

        var planungsurschlicherBedarf = new LangfristigerBedarfModel();

        var wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setWohneinheiten(BigDecimal.TEN);
        wohneinheiten.setFoerderart("förderart 1");
        wohneinheiten.setJahr("2023");
        planungsurschlicherBedarf.setWohneinheiten(List.of(wohneinheiten));

        var kinderkrippe = new InfrastrukturbedarfProJahrModel();
        kinderkrippe.setJahr("2023");
        kinderkrippe.setAnzahlPersonenGesamt(BigDecimal.valueOf(31));
        kinderkrippe.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(21));
        kinderkrippe.setAnzahlGruppen(BigDecimal.valueOf(2.543217898741236));
        planungsurschlicherBedarf.setBedarfKinderkrippe(List.of(kinderkrippe));

        var kindergarten = new InfrastrukturbedarfProJahrModel();
        kindergarten.setJahr("2023");
        kindergarten.setAnzahlPersonenGesamt(BigDecimal.valueOf(32));
        kindergarten.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(22));
        kindergarten.setAnzahlGruppen(BigDecimal.valueOf(3.543217898741236));
        planungsurschlicherBedarf.setBedarfKindergarten(List.of(kindergarten));

        var alleEinwohner = new PersonenProJahrModel();
        alleEinwohner.setJahr("2023");
        alleEinwohner.setAnzahlPersonenGesamt(BigDecimal.valueOf(30));
        planungsurschlicherBedarf.setAlleEinwohner(List.of(alleEinwohner));

        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(planungsurschlicherBedarf);

        abfrage.setAbfragevariantenBauleitplanverfahren(List.of(abfragevariante));

        abfragevariante = new AbfragevarianteBauleitplanverfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfragevariante.setName("Variante Bauleitplanverfahren");
        abfragevariante.setAbfragevariantenNr(1);

        planungsurschlicherBedarf = new LangfristigerBedarfModel();

        wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setWohneinheiten(BigDecimal.TEN);
        wohneinheiten.setFoerderart("förderart 1");
        wohneinheiten.setJahr("2024");
        planungsurschlicherBedarf.setWohneinheiten(List.of(wohneinheiten));

        kinderkrippe = new InfrastrukturbedarfProJahrModel();
        kinderkrippe.setJahr("2024");
        kinderkrippe.setAnzahlPersonenGesamt(BigDecimal.valueOf(31));
        kinderkrippe.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(21));
        kinderkrippe.setAnzahlGruppen(BigDecimal.valueOf(2.543217898741236));
        planungsurschlicherBedarf.setBedarfKinderkrippe(List.of(kinderkrippe));

        kindergarten = new InfrastrukturbedarfProJahrModel();
        kindergarten.setJahr("2024");
        kindergarten.setAnzahlPersonenGesamt(BigDecimal.valueOf(32));
        kindergarten.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(22));
        kindergarten.setAnzahlGruppen(BigDecimal.valueOf(3.543217898741236));
        planungsurschlicherBedarf.setBedarfKindergarten(List.of(kindergarten));

        alleEinwohner = new PersonenProJahrModel();
        alleEinwohner.setJahr("2024");
        alleEinwohner.setAnzahlPersonenGesamt(BigDecimal.valueOf(30));
        planungsurschlicherBedarf.setAlleEinwohner(List.of(alleEinwohner));

        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(planungsurschlicherBedarf);

        abfrage.setAbfragevariantenSachbearbeitungBauleitplanverfahren(List.of(abfragevariante));

        abfrageReportingService.save(abfrage);

        var foundSavedEntity = (Abfrage) abfrageReportingRepository
            .findByAbfrageIdAndArtAbfrage(abfrage.getId(), abfrage.getArtAbfrage())
            .get();

        assertThat(foundSavedEntity.getAbfrageId(), is(abfrage.getId()));
        assertThat(foundSavedEntity.getName(), is(abfrage.getName()));
        assertThat(foundSavedEntity.getFristBearbeitung(), is(abfrage.getFristBearbeitung()));
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getAbfragevariantenNr(),
            is(abfrage.getAbfragevariantenBauleitplanverfahren().get(0).getAbfragevariantenNr())
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getName(),
            is(abfrage.getAbfragevariantenBauleitplanverfahren().get(0).getName())
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getFoerderart(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getFoerderart()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getWohneinheiten(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getWohneinheiten()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenGesamt(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenGesamt()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenZuVersorgen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlGruppen(),
            is(
                abfrage
                    .getAbfragevariantenBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlGruppen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getFoerderart(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getFoerderart()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getWohneinheiten(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getWohneinheiten()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenGesamt(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenGesamt()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenZuVersorgen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlGruppen(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlGruppen()
            )
        );

        abfrageReportingService.deleteById(abfrage.getId(), abfrage.getArtAbfrage());

        assertThat(abfrageReportingRepository.findById(abfrage.getId()), is(Optional.empty()));
    }

    @Test
    @Transactional
    void saveAndDeleteBaugenehmigungsverfahren() {
        final var abfrage = new BaugenehmigungsverfahrenModel();
        abfrage.setId(UUID.randomUUID());
        abfrage.setArtAbfrage(ArtAbfrage.BAUGENEHMIGUNGSVERFAHREN);
        abfrage.setName("Das Baugenehmigungsverfahren");
        abfrage.setFristBearbeitung(LocalDate.of(2022, 1, 1));

        var abfragevariante = new AbfragevarianteBaugenehmigungsverfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.BAUGENEHMIGUNGSVERFAHREN);
        abfragevariante.setName("Var Baugenehmigungsverfahren");
        abfragevariante.setAbfragevariantenNr(1);

        var planungsurschlicherBedarf = new LangfristigerBedarfModel();

        var wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setWohneinheiten(BigDecimal.TEN);
        wohneinheiten.setFoerderart("förderart 1");
        wohneinheiten.setJahr("2023");
        planungsurschlicherBedarf.setWohneinheiten(List.of(wohneinheiten));

        var kinderkrippe = new InfrastrukturbedarfProJahrModel();
        kinderkrippe.setJahr("2023");
        kinderkrippe.setAnzahlPersonenGesamt(BigDecimal.valueOf(31));
        kinderkrippe.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(21));
        kinderkrippe.setAnzahlGruppen(BigDecimal.valueOf(2.543217898741236));
        planungsurschlicherBedarf.setBedarfKinderkrippe(List.of(kinderkrippe));

        var kindergarten = new InfrastrukturbedarfProJahrModel();
        kindergarten.setJahr("2023");
        kindergarten.setAnzahlPersonenGesamt(BigDecimal.valueOf(32));
        kindergarten.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(22));
        kindergarten.setAnzahlGruppen(BigDecimal.valueOf(3.543217898741236));
        planungsurschlicherBedarf.setBedarfKindergarten(List.of(kindergarten));

        var alleEinwohner = new PersonenProJahrModel();
        alleEinwohner.setJahr("2023");
        alleEinwohner.setAnzahlPersonenGesamt(BigDecimal.valueOf(30));
        planungsurschlicherBedarf.setAlleEinwohner(List.of(alleEinwohner));

        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(planungsurschlicherBedarf);

        abfrage.setAbfragevariantenBaugenehmigungsverfahren(List.of(abfragevariante));

        abfragevariante = new AbfragevarianteBaugenehmigungsverfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.BAUGENEHMIGUNGSVERFAHREN);
        abfragevariante.setName("Variante Bauleitplanverfahren");
        abfragevariante.setAbfragevariantenNr(1);

        planungsurschlicherBedarf = new LangfristigerBedarfModel();

        wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setWohneinheiten(BigDecimal.TEN);
        wohneinheiten.setFoerderart("förderart 1");
        wohneinheiten.setJahr("2024");
        planungsurschlicherBedarf.setWohneinheiten(List.of(wohneinheiten));

        kinderkrippe = new InfrastrukturbedarfProJahrModel();
        kinderkrippe.setJahr("2024");
        kinderkrippe.setAnzahlPersonenGesamt(BigDecimal.valueOf(31));
        kinderkrippe.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(21));
        kinderkrippe.setAnzahlGruppen(BigDecimal.valueOf(2.543217898741236));
        planungsurschlicherBedarf.setBedarfKinderkrippe(List.of(kinderkrippe));

        kindergarten = new InfrastrukturbedarfProJahrModel();
        kindergarten.setJahr("2024");
        kindergarten.setAnzahlPersonenGesamt(BigDecimal.valueOf(32));
        kindergarten.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(22));
        kindergarten.setAnzahlGruppen(BigDecimal.valueOf(3.543217898741236));
        planungsurschlicherBedarf.setBedarfKindergarten(List.of(kindergarten));

        alleEinwohner = new PersonenProJahrModel();
        alleEinwohner.setJahr("2024");
        alleEinwohner.setAnzahlPersonenGesamt(BigDecimal.valueOf(30));
        planungsurschlicherBedarf.setAlleEinwohner(List.of(alleEinwohner));

        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(planungsurschlicherBedarf);

        abfrage.setAbfragevariantenSachbearbeitungBaugenehmigungsverfahren(List.of(abfragevariante));

        abfrageReportingService.save(abfrage);

        var foundSavedEntity = (Abfrage) abfrageReportingRepository
            .findByAbfrageIdAndArtAbfrage(abfrage.getId(), abfrage.getArtAbfrage())
            .get();

        assertThat(foundSavedEntity.getAbfrageId(), is(abfrage.getId()));
        assertThat(foundSavedEntity.getName(), is(abfrage.getName()));
        assertThat(foundSavedEntity.getName(), is(abfrage.getName()));
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getAbfragevariantenNr(),
            is(abfrage.getAbfragevariantenBaugenehmigungsverfahren().get(0).getAbfragevariantenNr())
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getName(),
            is(abfrage.getAbfragevariantenBaugenehmigungsverfahren().get(0).getName())
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getFoerderart(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getFoerderart()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getWohneinheiten(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getWohneinheiten()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenGesamt(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenGesamt()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenZuVersorgen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlGruppen(),
            is(
                abfrage
                    .getAbfragevariantenBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlGruppen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getFoerderart(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getFoerderart()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getWohneinheiten(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getWohneinheiten()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenGesamt(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenGesamt()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenZuVersorgen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlGruppen(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlGruppen()
            )
        );

        abfrageReportingService.deleteById(abfrage.getId(), abfrage.getArtAbfrage());

        assertThat(abfrageReportingRepository.findById(abfrage.getId()), is(Optional.empty()));
    }

    @Test
    @Transactional
    void saveAndDeleteWeitersVerfahren() {
        final var abfrage = new WeiteresVerfahrenModel();
        abfrage.setId(UUID.randomUUID());
        abfrage.setArtAbfrage(ArtAbfrage.WEITERES_VERFAHREN);
        abfrage.setName("Das Weiteres Verfahren");
        abfrage.setFristBearbeitung(LocalDate.of(2022, 1, 1));

        var abfragevariante = new AbfragevarianteWeiteresVerfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.WEITERES_VERFAHREN);
        abfragevariante.setName("Var Weiteres Verfahren");
        abfragevariante.setAbfragevariantenNr(1);

        var planungsurschlicherBedarf = new LangfristigerBedarfModel();

        var wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setWohneinheiten(BigDecimal.TEN);
        wohneinheiten.setFoerderart("förderart 1");
        wohneinheiten.setJahr("2023");
        planungsurschlicherBedarf.setWohneinheiten(List.of(wohneinheiten));

        var kinderkrippe = new InfrastrukturbedarfProJahrModel();
        kinderkrippe.setJahr("2023");
        kinderkrippe.setAnzahlPersonenGesamt(BigDecimal.valueOf(31));
        kinderkrippe.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(21));
        kinderkrippe.setAnzahlGruppen(BigDecimal.valueOf(2.543217898741236));
        planungsurschlicherBedarf.setBedarfKinderkrippe(List.of(kinderkrippe));

        var kindergarten = new InfrastrukturbedarfProJahrModel();
        kindergarten.setJahr("2023");
        kindergarten.setAnzahlPersonenGesamt(BigDecimal.valueOf(32));
        kindergarten.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(22));
        kindergarten.setAnzahlGruppen(BigDecimal.valueOf(3.543217898741236));
        planungsurschlicherBedarf.setBedarfKindergarten(List.of(kindergarten));

        var alleEinwohner = new PersonenProJahrModel();
        alleEinwohner.setJahr("2023");
        alleEinwohner.setAnzahlPersonenGesamt(BigDecimal.valueOf(30));
        planungsurschlicherBedarf.setAlleEinwohner(List.of(alleEinwohner));

        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(planungsurschlicherBedarf);

        abfrage.setAbfragevariantenWeiteresVerfahren(List.of(abfragevariante));

        abfragevariante = new AbfragevarianteWeiteresVerfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfragevariante.setName("Variante Bauleitplanverfahren");
        abfragevariante.setAbfragevariantenNr(1);

        planungsurschlicherBedarf = new LangfristigerBedarfModel();

        wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setWohneinheiten(BigDecimal.TEN);
        wohneinheiten.setFoerderart("förderart 1");
        wohneinheiten.setJahr("2024");
        planungsurschlicherBedarf.setWohneinheiten(List.of(wohneinheiten));

        kinderkrippe = new InfrastrukturbedarfProJahrModel();
        kinderkrippe.setJahr("2024");
        kinderkrippe.setAnzahlPersonenGesamt(BigDecimal.valueOf(31));
        kinderkrippe.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(21));
        kinderkrippe.setAnzahlGruppen(BigDecimal.valueOf(2.543217898741236));
        planungsurschlicherBedarf.setBedarfKinderkrippe(List.of(kinderkrippe));

        kindergarten = new InfrastrukturbedarfProJahrModel();
        kindergarten.setJahr("2024");
        kindergarten.setAnzahlPersonenGesamt(BigDecimal.valueOf(32));
        kindergarten.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(22));
        kindergarten.setAnzahlGruppen(BigDecimal.valueOf(3.543217898741236));
        planungsurschlicherBedarf.setBedarfKindergarten(List.of(kindergarten));

        alleEinwohner = new PersonenProJahrModel();
        alleEinwohner.setJahr("2024");
        alleEinwohner.setAnzahlPersonenGesamt(BigDecimal.valueOf(30));
        planungsurschlicherBedarf.setAlleEinwohner(List.of(alleEinwohner));

        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(planungsurschlicherBedarf);

        abfrage.setAbfragevariantenSachbearbeitungWeiteresVerfahren(List.of(abfragevariante));

        abfrageReportingService.save(abfrage);

        var foundSavedEntity = (Abfrage) abfrageReportingRepository
            .findByAbfrageIdAndArtAbfrage(abfrage.getId(), abfrage.getArtAbfrage())
            .get();

        assertThat(foundSavedEntity.getAbfrageId(), is(abfrage.getId()));
        assertThat(foundSavedEntity.getName(), is(abfrage.getName()));
        assertThat(foundSavedEntity.getName(), is(abfrage.getName()));
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getAbfragevariantenNr(),
            is(abfrage.getAbfragevariantenWeiteresVerfahren().get(0).getAbfragevariantenNr())
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getName(),
            is(abfrage.getAbfragevariantenWeiteresVerfahren().get(0).getName())
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getFoerderart(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getFoerderart()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getWohneinheiten(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getWohneinheiten()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenGesamt(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenGesamt()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenZuVersorgen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlGruppen(),
            is(
                abfrage
                    .getAbfragevariantenWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlGruppen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getFoerderart(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getFoerderart()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getWohneinheiten(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getWohneinheiten()
                    .get(0)
                    .getWohneinheiten()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getJahr(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getJahr()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenGesamt(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenGesamt()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlPersonenZuVersorgen()
            )
        );
        assertThat(
            foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlGruppen(),
            is(
                abfrage
                    .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                    .get(0)
                    .getLangfristigerPlanungsursaechlicherBedarf()
                    .getBedarfKinderkrippe()
                    .get(0)
                    .getAnzahlGruppen()
            )
        );

        abfrageReportingService.deleteById(abfrage.getId(), abfrage.getArtAbfrage());

        assertThat(abfrageReportingRepository.findById(abfrage.getId()), is(Optional.empty()));
    }
}
