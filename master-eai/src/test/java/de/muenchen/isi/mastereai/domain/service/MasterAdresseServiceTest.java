package de.muenchen.isi.mastereai.domain.service;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.muenchen.isi.mastereai.domain.exception.MasterClientRequestException;
import de.muenchen.isi.mastereai.domain.mapper.ResponseDomainMapper;
import de.muenchen.isi.mastereai.domain.mapper.ResponseDomainMapperImpl;
import de.muenchen.isi.mastereai.domain.model.request.AdressSucheModel;
import de.muenchen.isi.mastereai.domain.model.response.MuenchenAdresseGeoZuordnungModel;
import de.muenchen.isi.mastereai.domain.model.response.MuenchenAdresseModel;
import de.muenchen.isi.mastereai.gen.master.api.AdressenMnchenApi;
import de.muenchen.isi.mastereai.gen.master.model.MuenchenAdresse;
import de.muenchen.isi.mastereai.gen.master.model.MuenchenAdresseGeozuordnungen;
import de.muenchen.isi.mastereai.gen.master.model.MuenchenAdresseResponse;
import de.muenchen.isi.mastereai.gen.master.model.MuenchenAdresseResponseItem;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MasterAdresseServiceTest {

    @Mock
    private AdressenMnchenApi adressenMnchenApi;

    private final ResponseDomainMapper responseDomainMapper = new ResponseDomainMapperImpl();

    private MasterAdresseService masterAdresseService;

    @BeforeEach
    void beforeEach() {
        this.masterAdresseService = new MasterAdresseService(this.adressenMnchenApi, this.responseDomainMapper);
        Mockito.reset(this.adressenMnchenApi);
    }

    @Test
    void getAdressenWithResult() throws MasterClientRequestException {
        final var adresseModel = new AdressSucheModel("Test-Strasse 1", 0, 20);

        final var response = new MuenchenAdresseResponse();
        response.setContent(new ArrayList<>());
        final var adresse = new MuenchenAdresseResponseItem();
        adresse.setAdresse(new MuenchenAdresse());
        adresse.getAdresse().setAdressId("R2D2");
        adresse.getAdresse().setAdresse("81927 Johanneskirchner Str. 132");
        adresse.getAdresse().setStrassenname("Johanneskirchner Str. 132");
        adresse.getAdresse().setHausnummer(132L);
        adresse.getAdresse().setBuchstabe("a");
        adresse.getAdresse().setOrtsname("Johanneskirchen");
        adresse.getAdresse().setGeozuordnungen(new MuenchenAdresseGeozuordnungen());
        adresse.getAdresse().getGeozuordnungen().setPostleitzahl("81927");
        response.getContent().add(adresse);

        Mockito.when(
                this.adressenMnchenApi.searchAdressen1(
                        adresseModel.getQuery(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        adresseModel.getPage(),
                        adresseModel.getPagesize()))
                .thenReturn(Mono.just(response));

        final var result = this.masterAdresseService.getAdressen(adresseModel);

        Mockito.verify(this.adressenMnchenApi, Mockito.times(1)).searchAdressen1(
                adresseModel.getQuery(),
                null,
                null,
                null,
                null,
                null,
                null,
                adresseModel.getPage(),
                adresseModel.getPagesize());

        final List<MuenchenAdresseModel> expected = new ArrayList<>();
        final var muenchenAdresseModel = new MuenchenAdresseModel(
                "81927 Johanneskirchner Str. 132",
                "R2D2",
                132L,
                "a",
                "Johanneskirchen",
                "Johanneskirchner Str. 132",
                null,
                new MuenchenAdresseGeoZuordnungModel("81927"));
        expected.add(muenchenAdresseModel);
        assertFalse(result.getAdressen().isEmpty());
        assertTrue(result.getAdressen().size() == 1);
        assertThat(result.getAdressen(), is(expected));
    }

    @Test
    void getAdressenResultIsEmpty() throws MasterClientRequestException {
        final var adresseModel = new AdressSucheModel("xxxxx", 0, 20);

        final var response = new MuenchenAdresseResponse();
        response.setContent(new ArrayList<>());

        Mockito.when(
                this.adressenMnchenApi.searchAdressen1(
                        adresseModel.getQuery(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        adresseModel.getPage(),
                        adresseModel.getPagesize()))
                .thenReturn(Mono.just(response));

        final var result = this.masterAdresseService.getAdressen(adresseModel);

        Mockito.verify(this.adressenMnchenApi, Mockito.times(1)).searchAdressen1(
                adresseModel.getQuery(),
                null,
                null,
                null,
                null,
                null,
                null,
                adresseModel.getPage(),
                adresseModel.getPagesize());

        assertTrue(result.getAdressen().isEmpty());
    }
}
