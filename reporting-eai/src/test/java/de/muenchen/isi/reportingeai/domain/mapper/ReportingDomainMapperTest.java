package de.muenchen.isi.reportingeai.domain.mapper;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;

import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteBaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteBauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteWeiteresVerfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.InfrastrukturbedarfProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.LangfristigerBedarfModel;
import de.muenchen.isi.reportingeai.domain.model.LangfristigerSobonBedarfModel;
import de.muenchen.isi.reportingeai.domain.model.PersonenProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.WeiteresVerfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.WohneinheitenProFoerderartProJahrModel;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfragevariante;
import de.muenchen.isi.reportingeai.infrastructure.entity.BedarfProJahr;
import de.muenchen.isi.reportingeai.infrastructure.entity.WohneinheitenProFoerderartProJahr;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtAbfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtBedarf;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.Ursaechlichkeit;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.assertj.core.api.Assertions;
import org.instancio.Instancio;
import org.instancio.Select;
import org.instancio.settings.Keys;
import org.instancio.settings.Settings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ReportingDomainMapperTest {

    private static final Settings SETTINGS = Settings.create()
            .set(Keys.COLLECTION_MIN_SIZE, 1)
            .set(Keys.COLLECTION_MAX_SIZE, 1)
            .lock();

    private ReportingDomainMapper reportingDomainMapper = new ReportingDomainMapperImpl();

    @Test
    void model2EntityBauleitplanverfahren() {
        final var modelAbfrage = Instancio.of(BauleitplanverfahrenModel.class)
                .withSettings(SETTINGS)
                .set(Select.field(BauleitplanverfahrenModel::getArtAbfrage), ArtAbfrage.BAULEITPLANVERFAHREN)
                .set(
                        Select.field(AbfragevarianteBauleitplanverfahrenModel::getArtAbfragevariante),
                        ArtAbfrage.BAULEITPLANVERFAHREN)
                .create();

        final var resultAbfrage = reportingDomainMapper.model2Entity(modelAbfrage);

        assertThat(resultAbfrage.getAbfrageId(), is(modelAbfrage.getId()));
        assertThat(resultAbfrage.getArtAbfrage(), is(modelAbfrage.getArtAbfrage()));
        assertThat(resultAbfrage.getName(), is(modelAbfrage.getName()));
        assertThat(resultAbfrage.getAnmerkung(), is(modelAbfrage.getAnmerkung()));
        assertThat(resultAbfrage.getBauvorhabenId(), is(modelAbfrage.getBauvorhabenId()));
        assertThat(resultAbfrage.getSub(), is(modelAbfrage.getSub()));
        assertThat(resultAbfrage.getLinkEakte(), is(modelAbfrage.getLinkEakte()));
        assertThat(resultAbfrage.getAktenzeichenProLbk(), is(nullValue()));
        assertThat(resultAbfrage.getBebauungsplannummer(), is(modelAbfrage.getBebauungsplannummer()));
        assertThat(resultAbfrage.getSobonRelevant(), is(modelAbfrage.getSobonRelevant()));
        assertThat(resultAbfrage.getSobonJahr(), is(modelAbfrage.getSobonJahr()));
        assertThat(resultAbfrage.getVerfahrensstand(), is(modelAbfrage.getVerfahrensstand()));
        assertThat(resultAbfrage.getVerfahrensstandFreieEingabe(), is(modelAbfrage.getVerfahrensstandFreieEingabe()));
        Assertions.assertThat(resultAbfrage.getAdresse())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfrage.getAdresse());
        Assertions.assertThat(resultAbfrage.getVerortung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfrage.getVerortung());
        assertThat(resultAbfrage.getFristBearbeitung(), is(modelAbfrage.getFristBearbeitung()));
        assertThat(resultAbfrage.getFristBearbeitung(), is(modelAbfrage.getFristBearbeitung()));
        assertThat(resultAbfrage.getMitzeichnungBeschlussentwurf(), is(modelAbfrage.getMitzeichnungBeschlussentwurf()));

        var resultAbfragevariante = resultAbfrage.getAbfragevarianten().get(0);
        var modelAbfragevariante = modelAbfrage.getAbfragevariantenBauleitplanverfahren().get(0);

        assertThat(resultAbfragevariante.getAbfragevarianteId(), is(modelAbfragevariante.getId()));
        assertThat(resultAbfragevariante.getArtAbfragevariante(), is(modelAbfragevariante.getArtAbfragevariante()));
        assertThat(resultAbfragevariante.getAbfragevariantenNr(), is(modelAbfragevariante.getAbfragevariantenNr()));
        assertThat(resultAbfragevariante.getName(), is(modelAbfragevariante.getName()));
        assertThat(resultAbfragevariante.getSatzungsbeschluss(), is(modelAbfragevariante.getSatzungsbeschluss()));
        assertThat(resultAbfragevariante.getPlanart(), is(modelAbfragevariante.getPlanart()));
        assertThat(resultAbfragevariante.getRealisierungVon(), is(modelAbfragevariante.getRealisierungVon()));
        assertThat(resultAbfragevariante.getGfWohnenGesamt(), is(modelAbfragevariante.getGfWohnenGesamt()));
        assertThat(
                resultAbfragevariante.getGfWohnenSobonUrsaechlich(),
                is(modelAbfragevariante.getGfWohnenSobonUrsaechlich()));
        assertThat(resultAbfragevariante.getGfWohnenBaurechtlichGenehmigt(), is(nullValue()));
        assertThat(resultAbfragevariante.getGfWohnenBaurechtlichFestgesetzt(), is(nullValue()));
        assertThat(
                resultAbfragevariante.getGfWohnenBestandswohnbaurecht(),
                is(modelAbfragevariante.getGfWohnenBestandswohnbaurecht()));
        assertThat(
                resultAbfragevariante.getGfWohnenSonderwohnformen(),
                is(modelAbfragevariante.getGfWohnenSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getGfWohnenStudentischesWohnen(),
                is(modelAbfragevariante.getGfWohnenStudentischesWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenSeniorinnenWohnen(),
                is(modelAbfragevariante.getGfWohnenSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(resultAbfragevariante.getWeGesamt(), is(modelAbfragevariante.getWeGesamt()));
        assertThat(resultAbfragevariante.getWeBaurechtlichGenehmigt(), is(nullValue()));
        assertThat(resultAbfragevariante.getWeBaurechtlichFestgesetzt(), is(nullValue()));
        assertThat(resultAbfragevariante.getWeSonderwohnformen(), is(modelAbfragevariante.getWeSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getWeStudentischesWohnen(),
                is(modelAbfragevariante.getWeStudentischesWohnen()));
        assertThat(resultAbfragevariante.getWeSeniorinnenWohnen(), is(modelAbfragevariante.getWeSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(
                resultAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich(),
                is(modelAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich()));
        Assertions.assertThat(resultAbfragevariante.getSobonBerechnung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getSobonBerechnung());
        assertThat(resultAbfragevariante.getStammdatenGueltigAb(), is(modelAbfragevariante.getStammdatenGueltigAb()));
        assertThat(resultAbfragevariante.getAnmerkung(), is(modelAbfragevariante.getAnmerkung()));
        assertThat(
                resultAbfragevariante.getHasBauratendateiInput(),
                is(modelAbfragevariante.getHasBauratendateiInput()));
        assertThat(
                resultAbfragevariante.getAnmerkungBauratendateiInput(),
                is(modelAbfragevariante.getAnmerkungBauratendateiInput()));
        var resultBaurateninput = resultAbfragevariante.getBauratendateiInput().get(0);
        var modelBaurateninput = modelAbfragevariante.getBauratendateiInput().get(0);
        assertThat(resultBaurateninput.getGrundschulsprengel(), is(modelBaurateninput.getGrundschulsprengel()));
        assertThat(resultBaurateninput.getMittelschulsprengel(), is(modelBaurateninput.getMittelschulsprengel()));
        assertThat(resultBaurateninput.getViertel(), is(modelBaurateninput.getViertel()));
        var resultWohneinheiten = resultBaurateninput.getWohneinheiten().get(0);
        var modelWohneinheiten = modelBaurateninput.getWohneinheiten().get(0);
        assertThat(resultWohneinheiten.getUrsaechlichkeit(), is(nullValue()));
        assertThat(resultWohneinheiten.getFoerderart(), is(modelWohneinheiten.getFoerderart()));
        assertThat(resultWohneinheiten.getJahr(), is(modelWohneinheiten.getJahr()));
        assertThat(resultWohneinheiten.getWohneinheiten(), is(modelWohneinheiten.getWohneinheiten()));
        Assertions.assertThat(resultAbfragevariante.getBauabschnitte())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getBauabschnitte());

        resultAbfragevariante = resultAbfrage.getAbfragevarianten().get(1);
        modelAbfragevariante = modelAbfrage.getAbfragevariantenSachbearbeitungBauleitplanverfahren().get(0);

        assertThat(resultAbfragevariante.getAbfragevarianteId(), is(modelAbfragevariante.getId()));
        assertThat(resultAbfragevariante.getArtAbfragevariante(), is(modelAbfragevariante.getArtAbfragevariante()));
        assertThat(resultAbfragevariante.getAbfragevariantenNr(), is(modelAbfragevariante.getAbfragevariantenNr()));
        assertThat(resultAbfragevariante.getName(), is(modelAbfragevariante.getName()));
        assertThat(resultAbfragevariante.getSatzungsbeschluss(), is(modelAbfragevariante.getSatzungsbeschluss()));
        assertThat(resultAbfragevariante.getPlanart(), is(modelAbfragevariante.getPlanart()));
        assertThat(resultAbfragevariante.getRealisierungVon(), is(modelAbfragevariante.getRealisierungVon()));
        assertThat(resultAbfragevariante.getGfWohnenGesamt(), is(modelAbfragevariante.getGfWohnenGesamt()));
        assertThat(
                resultAbfragevariante.getGfWohnenSobonUrsaechlich(),
                is(modelAbfragevariante.getGfWohnenSobonUrsaechlich()));
        assertThat(resultAbfragevariante.getGfWohnenBaurechtlichGenehmigt(), is(nullValue()));
        assertThat(resultAbfragevariante.getGfWohnenBaurechtlichFestgesetzt(), is(nullValue()));
        assertThat(
                resultAbfragevariante.getGfWohnenBestandswohnbaurecht(),
                is(modelAbfragevariante.getGfWohnenBestandswohnbaurecht()));
        assertThat(
                resultAbfragevariante.getGfWohnenSonderwohnformen(),
                is(modelAbfragevariante.getGfWohnenSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getGfWohnenStudentischesWohnen(),
                is(modelAbfragevariante.getGfWohnenStudentischesWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenSeniorinnenWohnen(),
                is(modelAbfragevariante.getGfWohnenSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(resultAbfragevariante.getWeGesamt(), is(modelAbfragevariante.getWeGesamt()));
        assertThat(resultAbfragevariante.getWeBaurechtlichGenehmigt(), is(nullValue()));
        assertThat(resultAbfragevariante.getWeBaurechtlichFestgesetzt(), is(nullValue()));
        assertThat(resultAbfragevariante.getWeSonderwohnformen(), is(modelAbfragevariante.getWeSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getWeStudentischesWohnen(),
                is(modelAbfragevariante.getWeStudentischesWohnen()));
        assertThat(resultAbfragevariante.getWeSeniorinnenWohnen(), is(modelAbfragevariante.getWeSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(
                resultAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich(),
                is(modelAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich()));
        Assertions.assertThat(resultAbfragevariante.getSobonBerechnung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getSobonBerechnung());
        assertThat(resultAbfragevariante.getStammdatenGueltigAb(), is(modelAbfragevariante.getStammdatenGueltigAb()));
        assertThat(resultAbfragevariante.getAnmerkung(), is(modelAbfragevariante.getAnmerkung()));
        assertThat(
                resultAbfragevariante.getHasBauratendateiInput(),
                is(modelAbfragevariante.getHasBauratendateiInput()));
        assertThat(
                resultAbfragevariante.getAnmerkungBauratendateiInput(),
                is(modelAbfragevariante.getAnmerkungBauratendateiInput()));
        resultBaurateninput = resultAbfragevariante.getBauratendateiInput().get(0);
        modelBaurateninput = modelAbfragevariante.getBauratendateiInput().get(0);
        assertThat(resultBaurateninput.getGrundschulsprengel(), is(modelBaurateninput.getGrundschulsprengel()));
        assertThat(resultBaurateninput.getMittelschulsprengel(), is(modelBaurateninput.getMittelschulsprengel()));
        assertThat(resultBaurateninput.getViertel(), is(modelBaurateninput.getViertel()));
        resultWohneinheiten = resultBaurateninput.getWohneinheiten().get(0);
        modelWohneinheiten = modelBaurateninput.getWohneinheiten().get(0);
        assertThat(resultWohneinheiten.getUrsaechlichkeit(), is(nullValue()));
        assertThat(resultWohneinheiten.getFoerderart(), is(modelWohneinheiten.getFoerderart()));
        assertThat(resultWohneinheiten.getJahr(), is(modelWohneinheiten.getJahr()));
        assertThat(resultWohneinheiten.getWohneinheiten(), is(modelWohneinheiten.getWohneinheiten()));
        Assertions.assertThat(resultAbfragevariante.getBauabschnitte())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getBauabschnitte());
    }

    @Test
    void model2EntityBaugenehmigungsverfahren() {
        final var modelAbfrage = Instancio.of(BaugenehmigungsverfahrenModel.class)
                .withSettings(SETTINGS)
                .set(Select.field(BauleitplanverfahrenModel::getArtAbfrage), ArtAbfrage.BAUGENEHMIGUNGSVERFAHREN)
                .set(
                        Select.field(AbfragevarianteBauleitplanverfahrenModel::getArtAbfragevariante),
                        ArtAbfrage.BAUGENEHMIGUNGSVERFAHREN)
                .create();

        final var resultAbfrage = reportingDomainMapper.model2Entity(modelAbfrage);

        assertThat(resultAbfrage.getAbfrageId(), is(modelAbfrage.getId()));
        assertThat(resultAbfrage.getArtAbfrage(), is(modelAbfrage.getArtAbfrage()));
        assertThat(resultAbfrage.getName(), is(modelAbfrage.getName()));
        assertThat(resultAbfrage.getAnmerkung(), is(modelAbfrage.getAnmerkung()));
        assertThat(resultAbfrage.getBauvorhabenId(), is(modelAbfrage.getBauvorhabenId()));
        assertThat(resultAbfrage.getSub(), is(modelAbfrage.getSub()));
        assertThat(resultAbfrage.getLinkEakte(), is(modelAbfrage.getLinkEakte()));
        assertThat(resultAbfrage.getAktenzeichenProLbk(), is(modelAbfrage.getAktenzeichenProLbk()));
        assertThat(resultAbfrage.getBebauungsplannummer(), is(modelAbfrage.getBebauungsplannummer()));
        assertThat(resultAbfrage.getSobonRelevant(), is(nullValue()));
        assertThat(resultAbfrage.getSobonJahr(), is(nullValue()));
        assertThat(resultAbfrage.getVerfahrensstand(), is(modelAbfrage.getVerfahrensstand()));
        assertThat(resultAbfrage.getVerfahrensstandFreieEingabe(), is(modelAbfrage.getVerfahrensstandFreieEingabe()));
        Assertions.assertThat(resultAbfrage.getAdresse())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfrage.getAdresse());
        Assertions.assertThat(resultAbfrage.getVerortung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfrage.getVerortung());
        assertThat(resultAbfrage.getFristBearbeitung(), is(modelAbfrage.getFristBearbeitung()));
        assertThat(resultAbfrage.getFristBearbeitung(), is(modelAbfrage.getFristBearbeitung()));
        assertThat(resultAbfrage.getMitzeichnungBeschlussentwurf(), is(nullValue()));

        var resultAbfragevariante = resultAbfrage.getAbfragevarianten().get(0);
        var modelAbfragevariante = modelAbfrage.getAbfragevariantenBaugenehmigungsverfahren().get(0);

        assertThat(resultAbfragevariante.getAbfragevarianteId(), is(modelAbfragevariante.getId()));
        assertThat(resultAbfragevariante.getArtAbfragevariante(), is(modelAbfragevariante.getArtAbfragevariante()));
        assertThat(resultAbfragevariante.getAbfragevariantenNr(), is(modelAbfragevariante.getAbfragevariantenNr()));
        assertThat(resultAbfragevariante.getName(), is(modelAbfragevariante.getName()));
        assertThat(resultAbfragevariante.getSatzungsbeschluss(), is(nullValue()));
        assertThat(
                resultAbfragevariante.getWesentlicheRechtsgrundlage(),
                is(modelAbfragevariante.getWesentlicheRechtsgrundlage()));
        assertThat(resultAbfragevariante.getRealisierungVon(), is(modelAbfragevariante.getRealisierungVon()));
        assertThat(resultAbfragevariante.getGfWohnenGesamt(), is(modelAbfragevariante.getGfWohnenGesamt()));
        assertThat(resultAbfragevariante.getGfWohnenSobonUrsaechlich(), is(nullValue()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichFestgesetzt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBestandswohnbaurecht(),
                is(modelAbfragevariante.getGfWohnenBestandswohnbaurecht()));
        assertThat(
                resultAbfragevariante.getGfWohnenSonderwohnformen(),
                is(modelAbfragevariante.getGfWohnenSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getGfWohnenStudentischesWohnen(),
                is(modelAbfragevariante.getGfWohnenStudentischesWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenSeniorinnenWohnen(),
                is(modelAbfragevariante.getGfWohnenSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(resultAbfragevariante.getWeGesamt(), is(modelAbfragevariante.getWeGesamt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getWeBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getWeBaurechtlichFestgesetzt()));
        assertThat(resultAbfragevariante.getWeSonderwohnformen(), is(modelAbfragevariante.getWeSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getWeStudentischesWohnen(),
                is(modelAbfragevariante.getWeStudentischesWohnen()));
        assertThat(resultAbfragevariante.getWeSeniorinnenWohnen(), is(modelAbfragevariante.getWeSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(
                resultAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich(),
                is(modelAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich()));
        assertThat(resultAbfragevariante.getSobonBerechnung(), is(nullValue()));
        assertThat(resultAbfragevariante.getStammdatenGueltigAb(), is(modelAbfragevariante.getStammdatenGueltigAb()));
        assertThat(resultAbfragevariante.getAnmerkung(), is(modelAbfragevariante.getAnmerkung()));
        assertThat(
                resultAbfragevariante.getHasBauratendateiInput(),
                is(modelAbfragevariante.getHasBauratendateiInput()));
        assertThat(
                resultAbfragevariante.getAnmerkungBauratendateiInput(),
                is(modelAbfragevariante.getAnmerkungBauratendateiInput()));
        var resultBaurateninput = resultAbfragevariante.getBauratendateiInput().get(0);
        var modelBaurateninput = modelAbfragevariante.getBauratendateiInput().get(0);
        assertThat(resultBaurateninput.getGrundschulsprengel(), is(modelBaurateninput.getGrundschulsprengel()));
        assertThat(resultBaurateninput.getMittelschulsprengel(), is(modelBaurateninput.getMittelschulsprengel()));
        assertThat(resultBaurateninput.getViertel(), is(modelBaurateninput.getViertel()));
        var resultWohneinheiten = resultBaurateninput.getWohneinheiten().get(0);
        var modelWohneinheiten = modelBaurateninput.getWohneinheiten().get(0);
        assertThat(resultWohneinheiten.getUrsaechlichkeit(), is(nullValue()));
        assertThat(resultWohneinheiten.getFoerderart(), is(modelWohneinheiten.getFoerderart()));
        assertThat(resultWohneinheiten.getJahr(), is(modelWohneinheiten.getJahr()));
        assertThat(resultWohneinheiten.getWohneinheiten(), is(modelWohneinheiten.getWohneinheiten()));
        Assertions.assertThat(resultAbfragevariante.getBauabschnitte())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getBauabschnitte());

        resultAbfragevariante = resultAbfrage.getAbfragevarianten().get(1);
        modelAbfragevariante = modelAbfrage.getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren().get(0);

        assertThat(resultAbfragevariante.getAbfragevarianteId(), is(modelAbfragevariante.getId()));
        assertThat(resultAbfragevariante.getArtAbfragevariante(), is(modelAbfragevariante.getArtAbfragevariante()));
        assertThat(resultAbfragevariante.getAbfragevariantenNr(), is(modelAbfragevariante.getAbfragevariantenNr()));
        assertThat(resultAbfragevariante.getName(), is(modelAbfragevariante.getName()));
        assertThat(resultAbfragevariante.getSatzungsbeschluss(), is(nullValue()));
        assertThat(
                resultAbfragevariante.getWesentlicheRechtsgrundlage(),
                is(modelAbfragevariante.getWesentlicheRechtsgrundlage()));
        assertThat(resultAbfragevariante.getRealisierungVon(), is(modelAbfragevariante.getRealisierungVon()));
        assertThat(resultAbfragevariante.getGfWohnenGesamt(), is(modelAbfragevariante.getGfWohnenGesamt()));
        assertThat(resultAbfragevariante.getGfWohnenSobonUrsaechlich(), is(nullValue()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichFestgesetzt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBestandswohnbaurecht(),
                is(modelAbfragevariante.getGfWohnenBestandswohnbaurecht()));
        assertThat(
                resultAbfragevariante.getGfWohnenSonderwohnformen(),
                is(modelAbfragevariante.getGfWohnenSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getGfWohnenStudentischesWohnen(),
                is(modelAbfragevariante.getGfWohnenStudentischesWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenSeniorinnenWohnen(),
                is(modelAbfragevariante.getGfWohnenSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(resultAbfragevariante.getWeGesamt(), is(modelAbfragevariante.getWeGesamt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getWeBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getWeBaurechtlichFestgesetzt()));
        assertThat(resultAbfragevariante.getWeSonderwohnformen(), is(modelAbfragevariante.getWeSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getWeStudentischesWohnen(),
                is(modelAbfragevariante.getWeStudentischesWohnen()));
        assertThat(resultAbfragevariante.getWeSeniorinnenWohnen(), is(modelAbfragevariante.getWeSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(
                resultAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich(),
                is(modelAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich()));
        assertThat(resultAbfragevariante.getSobonBerechnung(), is(nullValue()));
        assertThat(resultAbfragevariante.getStammdatenGueltigAb(), is(modelAbfragevariante.getStammdatenGueltigAb()));
        assertThat(resultAbfragevariante.getAnmerkung(), is(modelAbfragevariante.getAnmerkung()));
        assertThat(
                resultAbfragevariante.getHasBauratendateiInput(),
                is(modelAbfragevariante.getHasBauratendateiInput()));
        assertThat(
                resultAbfragevariante.getAnmerkungBauratendateiInput(),
                is(modelAbfragevariante.getAnmerkungBauratendateiInput()));
        resultBaurateninput = resultAbfragevariante.getBauratendateiInput().get(0);
        modelBaurateninput = modelAbfragevariante.getBauratendateiInput().get(0);
        assertThat(resultBaurateninput.getGrundschulsprengel(), is(modelBaurateninput.getGrundschulsprengel()));
        assertThat(resultBaurateninput.getMittelschulsprengel(), is(modelBaurateninput.getMittelschulsprengel()));
        assertThat(resultBaurateninput.getViertel(), is(modelBaurateninput.getViertel()));
        resultWohneinheiten = resultBaurateninput.getWohneinheiten().get(0);
        modelWohneinheiten = modelBaurateninput.getWohneinheiten().get(0);
        assertThat(resultWohneinheiten.getUrsaechlichkeit(), is(nullValue()));
        assertThat(resultWohneinheiten.getFoerderart(), is(modelWohneinheiten.getFoerderart()));
        assertThat(resultWohneinheiten.getJahr(), is(modelWohneinheiten.getJahr()));
        assertThat(resultWohneinheiten.getWohneinheiten(), is(modelWohneinheiten.getWohneinheiten()));
        Assertions.assertThat(resultAbfragevariante.getBauabschnitte())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getBauabschnitte());
    }

    @Test
    void model2EntityWeiteresVerfahren() {
        final var modelAbfrage = Instancio.of(WeiteresVerfahrenModel.class)
                .withSettings(SETTINGS)
                .set(Select.field(BauleitplanverfahrenModel::getArtAbfrage), ArtAbfrage.WEITERES_VERFAHREN)
                .set(
                        Select.field(AbfragevarianteBauleitplanverfahrenModel::getArtAbfragevariante),
                        ArtAbfrage.WEITERES_VERFAHREN)
                .create();

        final var resultAbfrage = reportingDomainMapper.model2Entity(modelAbfrage);

        assertThat(resultAbfrage.getAbfrageId(), is(modelAbfrage.getId()));
        assertThat(resultAbfrage.getArtAbfrage(), is(modelAbfrage.getArtAbfrage()));
        assertThat(resultAbfrage.getName(), is(modelAbfrage.getName()));
        assertThat(resultAbfrage.getAnmerkung(), is(modelAbfrage.getAnmerkung()));
        assertThat(resultAbfrage.getBauvorhabenId(), is(modelAbfrage.getBauvorhabenId()));
        assertThat(resultAbfrage.getSub(), is(modelAbfrage.getSub()));
        assertThat(resultAbfrage.getLinkEakte(), is(modelAbfrage.getLinkEakte()));
        assertThat(resultAbfrage.getAktenzeichenProLbk(), is(modelAbfrage.getAktenzeichenProLbk()));
        assertThat(resultAbfrage.getBebauungsplannummer(), is(modelAbfrage.getBebauungsplannummer()));
        assertThat(resultAbfrage.getSobonRelevant(), is(modelAbfrage.getSobonRelevant()));
        assertThat(resultAbfrage.getSobonJahr(), is(modelAbfrage.getSobonJahr()));
        assertThat(resultAbfrage.getVerfahrensstand(), is(modelAbfrage.getVerfahrensstand()));
        assertThat(resultAbfrage.getVerfahrensstandFreieEingabe(), is(modelAbfrage.getVerfahrensstandFreieEingabe()));
        Assertions.assertThat(resultAbfrage.getAdresse())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfrage.getAdresse());
        Assertions.assertThat(resultAbfrage.getVerortung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfrage.getVerortung());
        assertThat(resultAbfrage.getFristBearbeitung(), is(modelAbfrage.getFristBearbeitung()));
        assertThat(resultAbfrage.getFristBearbeitung(), is(modelAbfrage.getFristBearbeitung()));
        assertThat(resultAbfrage.getMitzeichnungBeschlussentwurf(), is(modelAbfrage.getMitzeichnungBeschlussentwurf()));

        var resultAbfragevariante = resultAbfrage.getAbfragevarianten().get(0);
        var modelAbfragevariante = modelAbfrage.getAbfragevariantenWeiteresVerfahren().get(0);

        assertThat(resultAbfragevariante.getAbfragevarianteId(), is(modelAbfragevariante.getId()));
        assertThat(resultAbfragevariante.getArtAbfragevariante(), is(modelAbfragevariante.getArtAbfragevariante()));
        assertThat(resultAbfragevariante.getAbfragevariantenNr(), is(modelAbfragevariante.getAbfragevariantenNr()));
        assertThat(resultAbfragevariante.getName(), is(modelAbfragevariante.getName()));
        assertThat(resultAbfragevariante.getSatzungsbeschluss(), is(modelAbfragevariante.getSatzungsbeschluss()));
        assertThat(
                resultAbfragevariante.getWesentlicheRechtsgrundlage(),
                is(modelAbfragevariante.getWesentlicheRechtsgrundlage()));
        assertThat(resultAbfragevariante.getRealisierungVon(), is(modelAbfragevariante.getRealisierungVon()));
        assertThat(resultAbfragevariante.getGfWohnenGesamt(), is(modelAbfragevariante.getGfWohnenGesamt()));
        assertThat(
                resultAbfragevariante.getGfWohnenSobonUrsaechlich(),
                is(modelAbfragevariante.getGfWohnenSobonUrsaechlich()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichFestgesetzt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBestandswohnbaurecht(),
                is(modelAbfragevariante.getGfWohnenBestandswohnbaurecht()));
        assertThat(
                resultAbfragevariante.getGfWohnenSonderwohnformen(),
                is(modelAbfragevariante.getGfWohnenSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getGfWohnenStudentischesWohnen(),
                is(modelAbfragevariante.getGfWohnenStudentischesWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenSeniorinnenWohnen(),
                is(modelAbfragevariante.getGfWohnenSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(resultAbfragevariante.getWeGesamt(), is(modelAbfragevariante.getWeGesamt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getWeBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getWeBaurechtlichFestgesetzt()));
        assertThat(resultAbfragevariante.getWeSonderwohnformen(), is(modelAbfragevariante.getWeSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getWeStudentischesWohnen(),
                is(modelAbfragevariante.getWeStudentischesWohnen()));
        assertThat(resultAbfragevariante.getWeSeniorinnenWohnen(), is(modelAbfragevariante.getWeSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(
                resultAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich(),
                is(modelAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich()));
        Assertions.assertThat(resultAbfragevariante.getSobonBerechnung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getSobonBerechnung());
        assertThat(resultAbfragevariante.getStammdatenGueltigAb(), is(modelAbfragevariante.getStammdatenGueltigAb()));
        assertThat(resultAbfragevariante.getAnmerkung(), is(modelAbfragevariante.getAnmerkung()));
        assertThat(
                resultAbfragevariante.getHasBauratendateiInput(),
                is(modelAbfragevariante.getHasBauratendateiInput()));
        assertThat(
                resultAbfragevariante.getAnmerkungBauratendateiInput(),
                is(modelAbfragevariante.getAnmerkungBauratendateiInput()));
        var resultBaurateninput = resultAbfragevariante.getBauratendateiInput().get(0);
        var modelBaurateninput = modelAbfragevariante.getBauratendateiInput().get(0);
        assertThat(resultBaurateninput.getGrundschulsprengel(), is(modelBaurateninput.getGrundschulsprengel()));
        assertThat(resultBaurateninput.getMittelschulsprengel(), is(modelBaurateninput.getMittelschulsprengel()));
        assertThat(resultBaurateninput.getViertel(), is(modelBaurateninput.getViertel()));
        var resultWohneinheiten = resultBaurateninput.getWohneinheiten().get(0);
        var modelWohneinheiten = modelBaurateninput.getWohneinheiten().get(0);
        assertThat(resultWohneinheiten.getUrsaechlichkeit(), is(nullValue()));
        assertThat(resultWohneinheiten.getFoerderart(), is(modelWohneinheiten.getFoerderart()));
        assertThat(resultWohneinheiten.getJahr(), is(modelWohneinheiten.getJahr()));
        assertThat(resultWohneinheiten.getWohneinheiten(), is(modelWohneinheiten.getWohneinheiten()));
        Assertions.assertThat(resultAbfragevariante.getBauabschnitte())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getBauabschnitte());

        resultAbfragevariante = resultAbfrage.getAbfragevarianten().get(1);
        modelAbfragevariante = modelAbfrage.getAbfragevariantenSachbearbeitungWeiteresVerfahren().get(0);

        assertThat(resultAbfragevariante.getAbfragevarianteId(), is(modelAbfragevariante.getId()));
        assertThat(resultAbfragevariante.getArtAbfragevariante(), is(modelAbfragevariante.getArtAbfragevariante()));
        assertThat(resultAbfragevariante.getAbfragevariantenNr(), is(modelAbfragevariante.getAbfragevariantenNr()));
        assertThat(resultAbfragevariante.getName(), is(modelAbfragevariante.getName()));
        assertThat(resultAbfragevariante.getSatzungsbeschluss(), is(modelAbfragevariante.getSatzungsbeschluss()));
        assertThat(
                resultAbfragevariante.getWesentlicheRechtsgrundlage(),
                is(modelAbfragevariante.getWesentlicheRechtsgrundlage()));
        assertThat(resultAbfragevariante.getRealisierungVon(), is(modelAbfragevariante.getRealisierungVon()));
        assertThat(resultAbfragevariante.getGfWohnenGesamt(), is(modelAbfragevariante.getGfWohnenGesamt()));
        assertThat(
                resultAbfragevariante.getGfWohnenSobonUrsaechlich(),
                is(modelAbfragevariante.getGfWohnenSobonUrsaechlich()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getGfWohnenBaurechtlichFestgesetzt()));
        assertThat(
                resultAbfragevariante.getGfWohnenBestandswohnbaurecht(),
                is(modelAbfragevariante.getGfWohnenBestandswohnbaurecht()));
        assertThat(
                resultAbfragevariante.getGfWohnenSonderwohnformen(),
                is(modelAbfragevariante.getGfWohnenSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getGfWohnenStudentischesWohnen(),
                is(modelAbfragevariante.getGfWohnenStudentischesWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenSeniorinnenWohnen(),
                is(modelAbfragevariante.getGfWohnenSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getGfWohnenWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(resultAbfragevariante.getWeGesamt(), is(modelAbfragevariante.getWeGesamt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichGenehmigt(),
                is(modelAbfragevariante.getWeBaurechtlichGenehmigt()));
        assertThat(
                resultAbfragevariante.getWeBaurechtlichFestgesetzt(),
                is(modelAbfragevariante.getWeBaurechtlichFestgesetzt()));
        assertThat(resultAbfragevariante.getWeSonderwohnformen(), is(modelAbfragevariante.getWeSonderwohnformen()));
        assertThat(
                resultAbfragevariante.getWeStudentischesWohnen(),
                is(modelAbfragevariante.getWeStudentischesWohnen()));
        assertThat(resultAbfragevariante.getWeSeniorinnenWohnen(), is(modelAbfragevariante.getWeSeniorinnenWohnen()));
        assertThat(
                resultAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen(),
                is(modelAbfragevariante.getWeWeiteresNichtInfrastrukturrelevantesWohnen()));
        assertThat(
                resultAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich(),
                is(modelAbfragevariante.getSobonOrientierungswertJahrPlanungsursaechlich()));
        Assertions.assertThat(resultAbfragevariante.getSobonBerechnung())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getSobonBerechnung());
        assertThat(resultAbfragevariante.getStammdatenGueltigAb(), is(modelAbfragevariante.getStammdatenGueltigAb()));
        assertThat(resultAbfragevariante.getAnmerkung(), is(modelAbfragevariante.getAnmerkung()));
        assertThat(
                resultAbfragevariante.getHasBauratendateiInput(),
                is(modelAbfragevariante.getHasBauratendateiInput()));
        assertThat(
                resultAbfragevariante.getAnmerkungBauratendateiInput(),
                is(modelAbfragevariante.getAnmerkungBauratendateiInput()));
        resultBaurateninput = resultAbfragevariante.getBauratendateiInput().get(0);
        modelBaurateninput = modelAbfragevariante.getBauratendateiInput().get(0);
        assertThat(resultBaurateninput.getGrundschulsprengel(), is(modelBaurateninput.getGrundschulsprengel()));
        assertThat(resultBaurateninput.getMittelschulsprengel(), is(modelBaurateninput.getMittelschulsprengel()));
        assertThat(resultBaurateninput.getViertel(), is(modelBaurateninput.getViertel()));
        resultWohneinheiten = resultBaurateninput.getWohneinheiten().get(0);
        modelWohneinheiten = modelBaurateninput.getWohneinheiten().get(0);
        assertThat(resultWohneinheiten.getUrsaechlichkeit(), is(nullValue()));
        assertThat(resultWohneinheiten.getFoerderart(), is(modelWohneinheiten.getFoerderart()));
        assertThat(resultWohneinheiten.getJahr(), is(modelWohneinheiten.getJahr()));
        assertThat(resultWohneinheiten.getWohneinheiten(), is(modelWohneinheiten.getWohneinheiten()));
        Assertions.assertThat(resultAbfragevariante.getBauabschnitte())
                .usingRecursiveComparison()
                .isEqualTo(modelAbfragevariante.getBauabschnitte());
    }

    @Test
    void afterMappingModelToEntityBauleitplanverfahren() {
        final var model = new BauleitplanverfahrenModel();

        var varianten = new ArrayList<AbfragevarianteBauleitplanverfahrenModel>();
        var varianteModel = new AbfragevarianteBauleitplanverfahrenModel();
        varianteModel.setName("Var 1");
        varianten.add(varianteModel);
        varianteModel = new AbfragevarianteBauleitplanverfahrenModel();
        varianteModel.setName("Var 2");
        varianten.add(varianteModel);
        model.setAbfragevariantenBauleitplanverfahren(varianten);

        varianten = new ArrayList<>();
        varianteModel = new AbfragevarianteBauleitplanverfahrenModel();
        varianteModel.setName("Var 1 Sach");
        varianten.add(varianteModel);
        varianteModel = new AbfragevarianteBauleitplanverfahrenModel();
        varianteModel.setName("Var 2 Sach");
        varianten.add(varianteModel);
        model.setAbfragevariantenSachbearbeitungBauleitplanverfahren(varianten);

        final var entity = new Abfrage();
        reportingDomainMapper.afterMappingModelToEntity(model, entity);

        final var expected = new Abfrage();
        final var vaiantenEntities = new ArrayList<Abfragevariante>();
        var varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 1");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 2");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 1 Sach");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 2 Sach");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);

        expected.setAbfragevarianten(vaiantenEntities);

        assertThat(entity, is(expected));
    }

    @Test
    void afterMappingModelToEntityBaugenehmigungsverfahren() {
        final var model = new BaugenehmigungsverfahrenModel();

        var varianten = new ArrayList<AbfragevarianteBaugenehmigungsverfahrenModel>();
        var varianteModel = new AbfragevarianteBaugenehmigungsverfahrenModel();
        varianteModel.setName("Var 1");
        varianten.add(varianteModel);
        varianteModel = new AbfragevarianteBaugenehmigungsverfahrenModel();
        varianteModel.setName("Var 2");
        varianten.add(varianteModel);
        model.setAbfragevariantenBaugenehmigungsverfahren(varianten);

        varianten = new ArrayList<>();
        varianteModel = new AbfragevarianteBaugenehmigungsverfahrenModel();
        varianteModel.setName("Var 1 Sach");
        varianten.add(varianteModel);
        varianteModel = new AbfragevarianteBaugenehmigungsverfahrenModel();
        varianteModel.setName("Var 2 Sach");
        varianten.add(varianteModel);
        model.setAbfragevariantenSachbearbeitungBaugenehmigungsverfahren(varianten);

        final var entity = new Abfrage();
        reportingDomainMapper.afterMappingModelToEntity(model, entity);

        final var expected = new Abfrage();
        final var vaiantenEntities = new ArrayList<Abfragevariante>();
        var varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 1");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 2");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 1 Sach");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 2 Sach");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);

        expected.setAbfragevarianten(vaiantenEntities);

        assertThat(entity, is(expected));
    }

    @Test
    void afterMappingModelToEntityWeiteresVerfahren() {
        final var model = new WeiteresVerfahrenModel();

        var varianten = new ArrayList<AbfragevarianteWeiteresVerfahrenModel>();
        var varianteModel = new AbfragevarianteWeiteresVerfahrenModel();
        varianteModel.setName("Var 1");
        varianten.add(varianteModel);
        varianteModel = new AbfragevarianteWeiteresVerfahrenModel();
        varianteModel.setName("Var 2");
        varianten.add(varianteModel);
        model.setAbfragevariantenWeiteresVerfahren(varianten);

        varianten = new ArrayList<>();
        varianteModel = new AbfragevarianteWeiteresVerfahrenModel();
        varianteModel.setName("Var 1 Sach");
        varianten.add(varianteModel);
        varianteModel = new AbfragevarianteWeiteresVerfahrenModel();
        varianteModel.setName("Var 2 Sach");
        varianten.add(varianteModel);
        model.setAbfragevariantenSachbearbeitungWeiteresVerfahren(varianten);

        final var entity = new Abfrage();
        reportingDomainMapper.afterMappingModelToEntity(model, entity);

        final var expected = new Abfrage();
        final var vaiantenEntities = new ArrayList<Abfragevariante>();
        var varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 1");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 2");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 1 Sach");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);
        varianteEntity = new Abfragevariante();
        varianteEntity.setName("Var 2 Sach");
        varianteEntity.setBauratendateiInput(List.of());
        varianteEntity.setBauabschnitte(List.of());
        varianteEntity.setBedarfe(List.of());
        varianteEntity.setWohneinheiten(List.of());
        vaiantenEntities.add(varianteEntity);

        expected.setAbfragevarianten(vaiantenEntities);

        assertThat(entity, is(expected));
    }

    @Test
    void beforeMappingModel2EntityAbfragevariante() {
        final var model = new AbfragevarianteBauleitplanverfahrenModel();
        model.setLangfristigerPlanungsursaechlicherBedarf(null);
        model.setLangfristigerSobonursaechlicherBedarf(null);
        final var entity = new Abfragevariante();

        reportingDomainMapper.beforeMappingModel2Entity(model, entity);

        final var modelExpected = new AbfragevarianteBauleitplanverfahrenModel();
        modelExpected.setLangfristigerPlanungsursaechlicherBedarf(new LangfristigerBedarfModel());
        modelExpected.setLangfristigerSobonursaechlicherBedarf(new LangfristigerSobonBedarfModel());
        assertThat(model, is(modelExpected));
        assertThat(entity, is(new Abfragevariante()));
    }

    @Test
    void afterMappingModel2EntityAbfragevariante() {
        final var plan = new LangfristigerBedarfModel();
        var wohneinheiten = new ArrayList<WohneinheitenProFoerderartProJahrModel>();
        var wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2020");
        wohneinheitProJahr.setFoerderart("Foerderart 1");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(100));
        wohneinheiten.add(wohneinheitProJahr);
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2021");
        wohneinheitProJahr.setFoerderart("Foerderart 1");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(101));
        wohneinheiten.add(wohneinheitProJahr);
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2020");
        wohneinheitProJahr.setFoerderart("Foerderart 2");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(102));
        wohneinheiten.add(wohneinheitProJahr);
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2021");
        wohneinheitProJahr.setFoerderart("Foerderart 2");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(103));
        wohneinheiten.add(wohneinheitProJahr);
        plan.setWohneinheiten(wohneinheiten);

        var bedarfe = new ArrayList<InfrastrukturbedarfProJahrModel>();
        var bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2022");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(200));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(201));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(203));
        bedarfe.add(bedarfProJahr);
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2024");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(204));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(205));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(206));
        bedarfe.add(bedarfProJahr);
        plan.setBedarfKinderkrippe(bedarfe);

        bedarfe = new ArrayList<>();
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2025");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(207));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(208));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(209));
        bedarfe.add(bedarfProJahr);
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2026");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(210));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(211));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(212));
        bedarfe.add(bedarfProJahr);
        plan.setBedarfKindergarten(bedarfe);

        var personen = new ArrayList<PersonenProJahrModel>();
        var personProJahr = new PersonenProJahrModel();
        personProJahr.setJahr("2027");
        personProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(213));
        personen.add(personProJahr);
        personProJahr = new PersonenProJahrModel();
        personProJahr.setJahr("2028");
        personProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(214));
        personen.add(personProJahr);
        plan.setAlleEinwohner(personen);

        final var sobon = new LangfristigerSobonBedarfModel();
        wohneinheiten = new ArrayList<>();
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2029");
        wohneinheitProJahr.setFoerderart("Foerderart 3");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(215));
        wohneinheiten.add(wohneinheitProJahr);
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2030");
        wohneinheitProJahr.setFoerderart("Foerderart 4");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(216));
        wohneinheiten.add(wohneinheitProJahr);
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2029");
        wohneinheitProJahr.setFoerderart("Foerderart 3");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(217));
        wohneinheiten.add(wohneinheitProJahr);
        wohneinheitProJahr = new WohneinheitenProFoerderartProJahrModel();
        wohneinheitProJahr.setJahr("2030");
        wohneinheitProJahr.setFoerderart("Foerderart 4");
        wohneinheitProJahr.setWohneinheiten(BigDecimal.valueOf(218));
        wohneinheiten.add(wohneinheitProJahr);
        sobon.setWohneinheiten(wohneinheiten);

        bedarfe = new ArrayList<>();
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2031");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(219));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(220));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(221));
        bedarfe.add(bedarfProJahr);
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2032");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(222));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(223));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(224));
        bedarfe.add(bedarfProJahr);
        sobon.setBedarfKinderkrippe(bedarfe);

        bedarfe = new ArrayList<>();
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2033");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(225));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(226));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(227));
        bedarfe.add(bedarfProJahr);
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2034");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(228));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(229));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(230));
        bedarfe.add(bedarfProJahr);
        sobon.setBedarfKindergarten(bedarfe);

        bedarfe = new ArrayList<>();
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2035");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(231));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(232));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(233));
        bedarfe.add(bedarfProJahr);
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2036");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(234));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(235));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(236));
        bedarfe.add(bedarfProJahr);
        sobon.setBedarfGsNachmittagBetreuung(bedarfe);

        bedarfe = new ArrayList<>();
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2037");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(237));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(238));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(239));
        bedarfe.add(bedarfProJahr);
        bedarfProJahr = new InfrastrukturbedarfProJahrModel();
        bedarfProJahr.setJahr("2038");
        bedarfProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(240));
        bedarfProJahr.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(241));
        bedarfProJahr.setAnzahlGruppen(BigDecimal.valueOf(242));
        bedarfe.add(bedarfProJahr);
        sobon.setBedarfGrundschule(bedarfe);

        personen = new ArrayList<>();
        personProJahr = new PersonenProJahrModel();
        personProJahr.setJahr("2039");
        personProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(243));
        personen.add(personProJahr);
        personProJahr = new PersonenProJahrModel();
        personProJahr.setJahr("2040");
        personProJahr.setAnzahlPersonenGesamt(BigDecimal.valueOf(244));
        personen.add(personProJahr);
        sobon.setAlleEinwohner(personen);

        final var abfragavariante = new AbfragevarianteWeiteresVerfahrenModel();
        abfragavariante.setLangfristigerPlanungsursaechlicherBedarf(plan);
        abfragavariante.setLangfristigerSobonursaechlicherBedarf(sobon);

        final var entity = new Abfragevariante();

        reportingDomainMapper.afterMappingModel2Entity(abfragavariante, entity);

        final var expected = new Abfragevariante();

        var wohneinheitenEntity = new ArrayList<WohneinheitenProFoerderartProJahr>();
        var wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2020");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 1");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(100));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2021");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 1");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(101));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2020");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 2");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(102));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2021");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 2");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(103));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2029");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 3");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(215));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2030");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 4");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(216));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2029");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 3");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(217));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        wohneinheitProJahrEntity = new WohneinheitenProFoerderartProJahr();
        wohneinheitProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        wohneinheitProJahrEntity.setJahr("2030");
        wohneinheitProJahrEntity.setFoerderart("Foerderart 4");
        wohneinheitProJahrEntity.setWohneinheiten(BigDecimal.valueOf(218));
        wohneinheitenEntity.add(wohneinheitProJahrEntity);
        expected.setWohneinheiten(wohneinheitenEntity);

        var bedarfeEntity = new ArrayList<BedarfProJahr>();
        // Kinderkrippe
        var bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERKRIPPE);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        bedarfProJahrEntity.setJahr("2022");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(200));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(201));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(203));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERKRIPPE);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        bedarfProJahrEntity.setJahr("2024");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(204));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(205));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(206));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERKRIPPE);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2031");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(219));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(220));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(221));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERKRIPPE);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2032");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(222));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(223));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(224));
        bedarfeEntity.add(bedarfProJahrEntity);
        // Kindergarten
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERGARTEN);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        bedarfProJahrEntity.setJahr("2025");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(207));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(208));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(209));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERGARTEN);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        bedarfProJahrEntity.setJahr("2026");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(210));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(211));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(212));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERGARTEN);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2033");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(225));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(226));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(227));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.KINDERGARTEN);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2034");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(228));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(229));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(230));
        bedarfeEntity.add(bedarfProJahrEntity);
        // GS-Nachmittagsbetreuung
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.GS_NACHMITTAG_BETREUUNG);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2035");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(231));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(232));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(233));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.GS_NACHMITTAG_BETREUUNG);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2036");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(234));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(235));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(236));
        bedarfeEntity.add(bedarfProJahrEntity);
        // Grundschule
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.GRUNDSCHULE);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2037");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(237));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(238));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(239));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.GRUNDSCHULE);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2038");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(240));
        bedarfProJahrEntity.setAnzahlPersonenZuVersorgen(BigDecimal.valueOf(241));
        bedarfProJahrEntity.setAnzahlGruppen(BigDecimal.valueOf(242));
        bedarfeEntity.add(bedarfProJahrEntity);
        // Alle Einwohner
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.ALLE_EINWOHNER);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        bedarfProJahrEntity.setJahr("2027");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(213));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.ALLE_EINWOHNER);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.PLANUNGSURSAECHLICH);
        bedarfProJahrEntity.setJahr("2028");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(214));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.ALLE_EINWOHNER);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2039");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(243));
        bedarfeEntity.add(bedarfProJahrEntity);
        bedarfProJahrEntity = new BedarfProJahr();
        bedarfProJahrEntity.setArtBedarf(ArtBedarf.ALLE_EINWOHNER);
        bedarfProJahrEntity.setUrsaechlichkeit(Ursaechlichkeit.SOBONURSAECHLICH);
        bedarfProJahrEntity.setJahr("2040");
        bedarfProJahrEntity.setAnzahlPersonenGesamt(BigDecimal.valueOf(244));
        bedarfeEntity.add(bedarfProJahrEntity);
        expected.setBedarfe(bedarfeEntity);

        assertThat(entity, is(expected));
    }
}
