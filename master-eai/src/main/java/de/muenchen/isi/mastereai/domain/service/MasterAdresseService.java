package de.muenchen.isi.mastereai.domain.service;

import de.muenchen.isi.mastereai.domain.exception.MasterClientRequestException;
import de.muenchen.isi.mastereai.domain.mapper.ResponseDomainMapper;
import de.muenchen.isi.mastereai.domain.model.request.AdressSucheModel;
import de.muenchen.isi.mastereai.domain.model.response.MuenchenAdressenModel;
import de.muenchen.isi.mastereai.gen.master.api.AdressenMnchenApi;
import de.muenchen.isi.mastereai.gen.master.model.MuenchenAdresseResponseItem;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Service
@RequiredArgsConstructor
@Slf4j
public class MasterAdresseService {

    private final AdressenMnchenApi adressenMnchenApi;

    private final ResponseDomainMapper responseDomainMapper;

    /**
     * Sucht Münchner Adressen für die angegebene Adress-Suche.
     *
     * @param adressSuche {@link AdressSucheModel} Suchtext mit Adressteilen.
     * @return die Adressen {@link MuenchenAdressenModel} bei denen die Suchkriterien zutreffen.
     * @throws WebClientResponseException falls der Request an sich nicht ausgeführt werden kann.
     * @throws WebClientResponseException falls der Service nicht verfügbar ist.
     */
    public MuenchenAdressenModel getAdressen(final AdressSucheModel adressSuche) throws MasterClientRequestException {
        try {
            return new MuenchenAdressenModel(
                    this.adressenMnchenApi
                            .searchAdressen1(
                                    adressSuche.getQuery(),
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    null,
                                    adressSuche.getPage(),
                                    adressSuche.getPagesize())
                            .block()
                            .getContent()
                            .stream()
                            .map(MuenchenAdresseResponseItem::getAdresse)
                            .map(this.responseDomainMapper::master2Model)
                            .collect(Collectors.toList()));
        } catch (final WebClientResponseException | WebClientRequestException exception) {
            throw new MasterClientRequestException(
                    "Es ist ein schwerwiegender Fehler beim Aufruf des MAstER Adress-Service aufgetreten",
                    exception);
        }
    }
}
