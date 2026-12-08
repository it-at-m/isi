package de.muenchen.isi.reportingeai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.comparesEqualTo;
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
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfragevariante;
import de.muenchen.isi.reportingeai.infrastructure.entity.BedarfProJahr;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtBedarf;
import de.muenchen.isi.reportingeai.infrastructure.repository.AbfrageReportingRepository;
import jakarta.persistence.EntityManager;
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

    @Autowired
    EntityManager entityManager;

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
                is(abfrage.getAbfragevariantenBauleitplanverfahren().get(0).getAbfragevariantenNr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getName(),
                is(abfrage.getAbfragevariantenBauleitplanverfahren().get(0).getName()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getFoerderart(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getFoerderart()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getWohneinheiten(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getWohneinheiten()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenGesamt(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenGesamt()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenZuVersorgen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlGruppen(),
                is(
                        abfrage
                                .getAbfragevariantenBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlGruppen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getFoerderart(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getFoerderart()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getWohneinheiten(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getWohneinheiten()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenGesamt(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenGesamt()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenZuVersorgen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlGruppen(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBauleitplanverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlGruppen()));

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
                is(abfrage.getAbfragevariantenBaugenehmigungsverfahren().get(0).getAbfragevariantenNr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getName(),
                is(abfrage.getAbfragevariantenBaugenehmigungsverfahren().get(0).getName()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getFoerderart(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getFoerderart()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getWohneinheiten(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getWohneinheiten()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenGesamt(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenGesamt()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenZuVersorgen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlGruppen(),
                is(
                        abfrage
                                .getAbfragevariantenBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlGruppen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getFoerderart(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getFoerderart()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getWohneinheiten(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getWohneinheiten()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenGesamt(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenGesamt()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenZuVersorgen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlGruppen(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlGruppen()));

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
                is(abfrage.getAbfragevariantenWeiteresVerfahren().get(0).getAbfragevariantenNr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getName(),
                is(abfrage.getAbfragevariantenWeiteresVerfahren().get(0).getName()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getFoerderart(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getFoerderart()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getWohneinheiten().get(0).getWohneinheiten(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getWohneinheiten()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenGesamt(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenGesamt()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenZuVersorgen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(0).getBedarfe().get(0).getAnzahlGruppen(),
                is(
                        abfrage
                                .getAbfragevariantenWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlGruppen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getFoerderart(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getFoerderart()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getWohneinheiten().get(0).getWohneinheiten(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getWohneinheiten()
                                .get(0)
                                .getWohneinheiten()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getJahr(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getJahr()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenGesamt(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenGesamt()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlPersonenZuVersorgen(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlPersonenZuVersorgen()));
        assertThat(
                foundSavedEntity.getAbfragevarianten().get(1).getBedarfe().get(0).getAnzahlGruppen(),
                is(
                        abfrage
                                .getAbfragevariantenSachbearbeitungWeiteresVerfahren()
                                .get(0)
                                .getLangfristigerPlanungsursaechlicherBedarf()
                                .getBedarfKinderkrippe()
                                .get(0)
                                .getAnzahlGruppen()));

        abfrageReportingService.deleteById(abfrage.getId(), abfrage.getArtAbfrage());

        assertThat(abfrageReportingRepository.findById(abfrage.getId()), is(Optional.empty()));
    }

    @Test
    @Transactional
    void saveExistingAbfrageUpdatesAbfragevariantenInPlace() {
        final var abfrage = new BauleitplanverfahrenModel();
        abfrage.setId(UUID.randomUUID());
        abfrage.setArtAbfrage(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfrage.setName("Das Bauleitplanverfahren");

        final var varianteA = createAbfragevariante(1);
        final var bedarfA = varianteA.getLangfristigerPlanungsursaechlicherBedarf();
        bedarfA.setWohneinheiten(List.of(createWohneinheiten("2023", "förderart 1", BigDecimal.TEN)));
        bedarfA.setBedarfKinderkrippe(
                List.of(
                        createInfrastrukturbedarf("2023", BigDecimal.ONE),
                        createInfrastrukturbedarf("2024", BigDecimal.TWO)));
        final var varianteB = createAbfragevariante(2);
        abfrage.setAbfragevariantenBauleitplanverfahren(List.of(varianteA, varianteB));

        abfrageReportingService.save(abfrage);
        entityManager.clear();

        final var savedVarianteA = findAbfragevariante(abfrage, varianteA.getId());
        final var savedVarianteAId = savedVarianteA.getId();
        final var savedWohneinheitenId = savedVarianteA.getWohneinheiten().get(0).getId();
        final var savedKinderkrippe2023Id = findBedarf(savedVarianteA, ArtBedarf.KINDERKRIPPE, "2023").getId();
        assertThat(savedVarianteA.getBedarfe().size(), is(2));

        // Änderungen: Werte von Variante A ändern, Bedarf 2024 entfernen, Kindergarten hinzufügen,
        // Variante B entfernen und Variante C hinzufügen.
        varianteA.setName("Geänderte Variante A");
        bedarfA.setWohneinheiten(List.of(createWohneinheiten("2023", "förderart 1", BigDecimal.valueOf(20))));
        bedarfA.setBedarfKinderkrippe(List.of(createInfrastrukturbedarf("2023", BigDecimal.valueOf(5))));
        bedarfA.setBedarfKindergarten(List.of(createInfrastrukturbedarf("2023", BigDecimal.valueOf(7))));
        final var varianteC = createAbfragevariante(3);
        abfrage.setAbfragevariantenBauleitplanverfahren(List.of(varianteA, varianteC));

        abfrageReportingService.save(abfrage);
        entityManager.clear();

        final var updatedAbfrage = abfrageReportingRepository
                .findByAbfrageIdAndArtAbfrage(abfrage.getId(), abfrage.getArtAbfrage())
                .orElseThrow();
        assertThat(updatedAbfrage.getAbfragevarianten().size(), is(2));
        assertThat(
                updatedAbfrage
                        .getAbfragevarianten()
                        .stream()
                        .anyMatch(variante -> variante.getAbfragevarianteId().equals(varianteB.getId())),
                is(false));
        assertThat(
                updatedAbfrage
                        .getAbfragevarianten()
                        .stream()
                        .anyMatch(variante -> variante.getAbfragevarianteId().equals(varianteC.getId())),
                is(true));

        final var updatedVarianteA = findAbfragevariante(abfrage, varianteA.getId());
        assertThat(updatedVarianteA.getId(), is(savedVarianteAId));
        assertThat(updatedVarianteA.getName(), is("Geänderte Variante A"));

        assertThat(updatedVarianteA.getWohneinheiten().size(), is(1));
        assertThat(updatedVarianteA.getWohneinheiten().get(0).getId(), is(savedWohneinheitenId));
        assertThat(
                updatedVarianteA.getWohneinheiten().get(0).getWohneinheiten(),
                comparesEqualTo(BigDecimal.valueOf(20)));

        assertThat(updatedVarianteA.getBedarfe().size(), is(2));
        final var updatedKinderkrippe2023 = findBedarf(updatedVarianteA, ArtBedarf.KINDERKRIPPE, "2023");
        assertThat(updatedKinderkrippe2023.getId(), is(savedKinderkrippe2023Id));
        assertThat(updatedKinderkrippe2023.getAnzahlPersonenGesamt(), comparesEqualTo(BigDecimal.valueOf(5)));
        assertThat(
                findBedarf(updatedVarianteA, ArtBedarf.KINDERGARTEN, "2023").getAnzahlPersonenGesamt(),
                comparesEqualTo(BigDecimal.valueOf(7)));
        assertThat(
                updatedVarianteA
                        .getBedarfe()
                        .stream()
                        .anyMatch(bedarf -> bedarf.getArtBedarf() == ArtBedarf.KINDERKRIPPE && "2024".equals(bedarf.getJahr())),
                is(false));
    }

    private AbfragevarianteBauleitplanverfahrenModel createAbfragevariante(final int abfragevariantenNr) {
        final var abfragevariante = new AbfragevarianteBauleitplanverfahrenModel();
        abfragevariante.setId(UUID.randomUUID());
        abfragevariante.setArtAbfragevariante(ArtAbfrage.BAULEITPLANVERFAHREN);
        abfragevariante.setName("Variante " + abfragevariantenNr);
        abfragevariante.setAbfragevariantenNr(abfragevariantenNr);
        abfragevariante.setLangfristigerPlanungsursaechlicherBedarf(new LangfristigerBedarfModel());
        return abfragevariante;
    }

    private WohneinheitenProFoerderartProJahrModel createWohneinheiten(
            final String jahr,
            final String foerderart,
            final BigDecimal anzahl) {
        final var wohneinheiten = new WohneinheitenProFoerderartProJahrModel();
        wohneinheiten.setJahr(jahr);
        wohneinheiten.setFoerderart(foerderart);
        wohneinheiten.setWohneinheiten(anzahl);
        return wohneinheiten;
    }

    private InfrastrukturbedarfProJahrModel createInfrastrukturbedarf(final String jahr, final BigDecimal anzahl) {
        final var bedarf = new InfrastrukturbedarfProJahrModel();
        bedarf.setJahr(jahr);
        bedarf.setAnzahlPersonenGesamt(anzahl);
        bedarf.setAnzahlPersonenZuVersorgen(anzahl);
        bedarf.setAnzahlGruppen(anzahl);
        return bedarf;
    }

    private Abfragevariante findAbfragevariante(final BauleitplanverfahrenModel abfrage, final UUID abfragevarianteId) {
        return abfrageReportingRepository
                .findByAbfrageIdAndArtAbfrage(abfrage.getId(), abfrage.getArtAbfrage())
                .orElseThrow()
                .getAbfragevarianten()
                .stream()
                .filter(variante -> variante.getAbfragevarianteId().equals(abfragevarianteId))
                .findFirst()
                .orElseThrow();
    }

    private BedarfProJahr findBedarf(
            final Abfragevariante abfragevariante,
            final ArtBedarf artBedarf,
            final String jahr) {
        return abfragevariante
                .getBedarfe()
                .stream()
                .filter(bedarf -> bedarf.getArtBedarf() == artBedarf && jahr.equals(bedarf.getJahr()))
                .findFirst()
                .orElseThrow();
    }
}
