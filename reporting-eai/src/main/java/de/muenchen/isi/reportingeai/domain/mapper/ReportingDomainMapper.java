/*
 * Copyright (c): it@M - Dienstleister für Informations- und Telekommunikationstechnik
 * der Landeshauptstadt München, 2022
 */
package de.muenchen.isi.reportingeai.domain.mapper;

import de.muenchen.isi.reportingeai.configuration.MapstructConfiguration;
import de.muenchen.isi.reportingeai.domain.model.AbfrageModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteBaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteBauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteModel;
import de.muenchen.isi.reportingeai.domain.model.AbfragevarianteWeiteresVerfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BaugenehmigungsverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.BauleitplanverfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.InfrastrukturbedarfProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.LangfristigerBedarfModel;
import de.muenchen.isi.reportingeai.domain.model.LangfristigerSobonBedarfModel;
import de.muenchen.isi.reportingeai.domain.model.PersonenProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.WeiteresVerfahrenModel;
import de.muenchen.isi.reportingeai.domain.model.WohneinheitenProFoerderartProJahrModel;
import de.muenchen.isi.reportingeai.domain.model.bauratendatei.BauratendateiInputModel;
import de.muenchen.isi.reportingeai.domain.model.common.BearbeitungshistorieModel;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfrage;
import de.muenchen.isi.reportingeai.infrastructure.entity.Abfragevariante;
import de.muenchen.isi.reportingeai.infrastructure.entity.BedarfProJahr;
import de.muenchen.isi.reportingeai.infrastructure.entity.WohneinheitenProFoerderartProJahr;
import de.muenchen.isi.reportingeai.infrastructure.entity.bauratendatei.BauratendateiInput;
import de.muenchen.isi.reportingeai.infrastructure.entity.common.Bearbeitungshistorie;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.ArtBedarf;
import de.muenchen.isi.reportingeai.infrastructure.entity.enums.Ursaechlichkeit;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.collections4.ListUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.BeforeMapping;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.SubclassMapping;

@Mapper(config = MapstructConfiguration.class)
public interface ReportingDomainMapper {
    @BeanMapping(ignoreByDefault = true)
    @SubclassMapping(source = BauleitplanverfahrenModel.class, target = Abfrage.class)
    @SubclassMapping(source = BaugenehmigungsverfahrenModel.class, target = Abfrage.class)
    @SubclassMapping(source = WeiteresVerfahrenModel.class, target = Abfrage.class)
    Abfrage model2Entity(final AbfrageModel model);

    Bearbeitungshistorie model2Entity(final BearbeitungshistorieModel model);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(source = "id", target = "abfrageId", ignore = false),
                @Mapping(target = "aktenzeichenProLbk", ignore = true),
                @Mapping(target = "abfragevarianten", ignore = true),
                @Mapping(source = "bearbeitungshistorie", target = "bearbeitungshistorie"),
        }
    )
    Abfrage model2Entity(final BauleitplanverfahrenModel model);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(source = "id", target = "abfrageId", ignore = false),
                @Mapping(target = "abfragevarianten", ignore = true),
                @Mapping(source = "bearbeitungshistorie", target = "bearbeitungshistorie"),
        }
    )
    Abfrage model2Entity(final WeiteresVerfahrenModel model);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(source = "id", target = "abfrageId", ignore = false),
                @Mapping(target = "sobonRelevant", ignore = true),
                @Mapping(target = "sobonJahr", ignore = true),
                @Mapping(target = "mitzeichnungBeschlussentwurf", ignore = true),
                @Mapping(target = "abfragevarianten", ignore = true),
                @Mapping(source = "bearbeitungshistorie", target = "bearbeitungshistorie"),
        }
    )
    Abfrage model2Entity(final BaugenehmigungsverfahrenModel model);

    @AfterMapping
    default void afterMappingModelToEntity(final BauleitplanverfahrenModel model, @MappingTarget final Abfrage entity) {
        final var abfragevarianten = Stream.concat(
                ListUtils.defaultIfNull(model.getAbfragevariantenBauleitplanverfahren(), List.of()).stream(),
                ListUtils.defaultIfNull(model.getAbfragevariantenSachbearbeitungBauleitplanverfahren(), List.of()).stream())
                .map(this::model2Entity)
                .collect(Collectors.toList());
        entity.setAbfragevarianten(abfragevarianten);
    }

    @AfterMapping
    default void afterMappingModelToEntity(
            final BaugenehmigungsverfahrenModel model,
            @MappingTarget final Abfrage entity) {
        final var abfragevarianten = Stream.concat(
                ListUtils.defaultIfNull(model.getAbfragevariantenBaugenehmigungsverfahren(), List.of()).stream(),
                ListUtils.defaultIfNull(
                        model.getAbfragevariantenSachbearbeitungBaugenehmigungsverfahren(),
                        List.of()).stream())
                .map(this::model2Entity)
                .collect(Collectors.toList());
        entity.setAbfragevarianten(abfragevarianten);
    }

    @AfterMapping
    default void afterMappingModelToEntity(final WeiteresVerfahrenModel model, @MappingTarget final Abfrage entity) {
        final var abfragevarianten = Stream.concat(
                ListUtils.defaultIfNull(model.getAbfragevariantenWeiteresVerfahren(), List.of()).stream(),
                ListUtils.defaultIfNull(model.getAbfragevariantenSachbearbeitungWeiteresVerfahren(), List.of()).stream())
                .map(this::model2Entity)
                .collect(Collectors.toList());
        entity.setAbfragevarianten(abfragevarianten);
    }

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(source = "id", target = "abfragevarianteId", ignore = false),
                @Mapping(target = "gfWohnenBaurechtlichGenehmigt", ignore = true),
                @Mapping(target = "gfWohnenBaurechtlichFestgesetzt", ignore = true),
                @Mapping(target = "weBaurechtlichGenehmigt", ignore = true),
                @Mapping(target = "weBaurechtlichFestgesetzt", ignore = true),
                @Mapping(target = "wohneinheiten", ignore = true),
                @Mapping(target = "bedarfe", ignore = true),
                @Mapping(target = "wesentlicheRechtsgrundlage", ignore = true),
                @Mapping(target = "wesentlicheRechtsgrundlageFreieEingabe", ignore = true),
                @Mapping(target = "wesentlicheRechtsgrundlageAngabenZurBefreiung", ignore = true),
                @Mapping(target = "planart", ignore = false),
                @Mapping(target = "planartFreieEingabe", ignore = false),
        }
    )
    Abfragevariante model2Entity(final AbfragevarianteBauleitplanverfahrenModel model);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(source = "id", target = "abfragevarianteId", ignore = false),
                @Mapping(target = "satzungsbeschluss", ignore = true),
                @Mapping(target = "gfWohnenSobonUrsaechlich", ignore = true),
                @Mapping(target = "sobonBerechnung", ignore = true),
                @Mapping(target = "wohneinheiten", ignore = true),
                @Mapping(target = "bedarfe", ignore = true),
                @Mapping(target = "planart", ignore = true),
                @Mapping(target = "planartFreieEingabe", ignore = true),
        }
    )
    Abfragevariante model2Entity(final AbfragevarianteBaugenehmigungsverfahrenModel model);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(source = "id", target = "abfragevarianteId", ignore = false),
                @Mapping(target = "wohneinheiten", ignore = true),
                @Mapping(target = "bedarfe", ignore = true),
                @Mapping(target = "planart", ignore = true),
                @Mapping(target = "planartFreieEingabe", ignore = true),
                @Mapping(target = "wesentlicheRechtsgrundlageAngabenZurBefreiung", ignore = true),
        }
    )
    Abfragevariante model2Entity(final AbfragevarianteWeiteresVerfahrenModel model);

    @Mappings({ @Mapping(target = "wohneinheiten", qualifiedByName = "pureWohneinheitenModel2Entity") })
    BauratendateiInput model2Entity(final BauratendateiInputModel model);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(target = "ursaechlichkeit", ignore = true),
        }
    )
    @Named("pureWohneinheitenModel2Entity")
    WohneinheitenProFoerderartProJahr pureModel2Entity(final WohneinheitenProFoerderartProJahrModel model);

    @BeforeMapping
    default void beforeMappingModel2Entity(
            final AbfragevarianteModel model,
            @MappingTarget final Abfragevariante entity) {
        if (model.getLangfristigerPlanungsursaechlicherBedarf() == null) {
            model.setLangfristigerPlanungsursaechlicherBedarf(new LangfristigerBedarfModel());
        }
        if (model.getLangfristigerSobonursaechlicherBedarf() == null) {
            model.setLangfristigerSobonursaechlicherBedarf(new LangfristigerSobonBedarfModel());
        }
    }

    @AfterMapping
    default void afterMappingModel2Entity(
            final AbfragevarianteModel model,
            @MappingTarget final Abfragevariante entity) {
        // Wohneinheiten
        final var wohneinheitenPlanung = model2Entity(
                model.getLangfristigerPlanungsursaechlicherBedarf().getWohneinheiten(),
                Ursaechlichkeit.PLANUNGSURSAECHLICH);
        final var wohneinheitenSobon = model2Entity(
                model.getLangfristigerSobonursaechlicherBedarf().getWohneinheiten(),
                Ursaechlichkeit.SOBONURSAECHLICH);
        final var wohneinheiten = ListUtils.union(wohneinheitenPlanung, wohneinheitenSobon);
        entity.setWohneinheiten(wohneinheiten);

        // Bedarfe Kinderkrippe
        final var bedarfKinderkrippePlanung = infrastrukturbedarfProJahrModel2Entity(
                model.getLangfristigerPlanungsursaechlicherBedarf().getBedarfKinderkrippe(),
                Ursaechlichkeit.PLANUNGSURSAECHLICH,
                ArtBedarf.KINDERKRIPPE);
        final var bedarfKinderkrippeSobon = infrastrukturbedarfProJahrModel2Entity(
                model.getLangfristigerSobonursaechlicherBedarf().getBedarfKinderkrippe(),
                Ursaechlichkeit.SOBONURSAECHLICH,
                ArtBedarf.KINDERKRIPPE);

        // Bedarfe Kindergarten
        final var bedarfKindergartenPlanung = infrastrukturbedarfProJahrModel2Entity(
                model.getLangfristigerPlanungsursaechlicherBedarf().getBedarfKindergarten(),
                Ursaechlichkeit.PLANUNGSURSAECHLICH,
                ArtBedarf.KINDERGARTEN);
        final var bedarfKindergartenSobon = infrastrukturbedarfProJahrModel2Entity(
                model.getLangfristigerSobonursaechlicherBedarf().getBedarfKindergarten(),
                Ursaechlichkeit.SOBONURSAECHLICH,
                ArtBedarf.KINDERGARTEN);

        // Bedarfe GS-Nachmittagsbetreuung
        final var bedarfGsNachmittagBetreuung = infrastrukturbedarfProJahrModel2Entity(
                model.getLangfristigerSobonursaechlicherBedarf().getBedarfGsNachmittagBetreuung(),
                Ursaechlichkeit.SOBONURSAECHLICH,
                ArtBedarf.GS_NACHMITTAG_BETREUUNG);

        // Bedarfe Grundschule
        final var bedarfGrundschule = infrastrukturbedarfProJahrModel2Entity(
                model.getLangfristigerSobonursaechlicherBedarf().getBedarfGrundschule(),
                Ursaechlichkeit.SOBONURSAECHLICH,
                ArtBedarf.GRUNDSCHULE);

        // Alle Einwohner
        final var alleEinwohnerPlanung = personenProJahrModel2Entity(
                model.getLangfristigerPlanungsursaechlicherBedarf().getAlleEinwohner(),
                Ursaechlichkeit.PLANUNGSURSAECHLICH,
                ArtBedarf.ALLE_EINWOHNER);
        final var alleEinwohnerSobon = personenProJahrModel2Entity(
                model.getLangfristigerSobonursaechlicherBedarf().getAlleEinwohner(),
                Ursaechlichkeit.SOBONURSAECHLICH,
                ArtBedarf.ALLE_EINWOHNER);

        // Vereinigung Bedarfe
        final var bedarfe = new LinkedList<BedarfProJahr>();
        bedarfe.addAll(bedarfKinderkrippePlanung);
        bedarfe.addAll(bedarfKinderkrippeSobon);
        bedarfe.addAll(bedarfKindergartenPlanung);
        bedarfe.addAll(bedarfKindergartenSobon);
        bedarfe.addAll(bedarfGsNachmittagBetreuung);
        bedarfe.addAll(bedarfGrundschule);
        bedarfe.addAll(alleEinwohnerPlanung);
        bedarfe.addAll(alleEinwohnerSobon);
        entity.setBedarfe(bedarfe);
    }

    List<WohneinheitenProFoerderartProJahr> model2Entity(
            final List<WohneinheitenProFoerderartProJahrModel> models,
            @Context final Ursaechlichkeit ursaechlichkeit);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(target = "ursaechlichkeit", expression = "java(ursaechlichkeit)"),
        }
    )
    WohneinheitenProFoerderartProJahr model2Entity(
            final WohneinheitenProFoerderartProJahrModel model,
            @Context Ursaechlichkeit ursaechlichkeit);

    List<BedarfProJahr> personenProJahrModel2Entity(
            final List<PersonenProJahrModel> models,
            @Context Ursaechlichkeit ursaechlichkeit,
            @Context ArtBedarf artBedarf);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(target = "ursaechlichkeit", expression = "java(ursaechlichkeit)"),
                @Mapping(target = "artBedarf", expression = "java(artBedarf)"),
                @Mapping(target = "anzahlPersonenZuVersorgen", ignore = true),
                @Mapping(target = "anzahlGruppen", ignore = true),
        }
    )
    BedarfProJahr personenProJahrModel2Entity(
            final PersonenProJahrModel model,
            @Context Ursaechlichkeit ursaechlichkeit,
            @Context ArtBedarf artBedarf);

    List<BedarfProJahr> infrastrukturbedarfProJahrModel2Entity(
            final List<InfrastrukturbedarfProJahrModel> models,
            @Context Ursaechlichkeit ursaechlichkeit,
            @Context ArtBedarf artBedarf);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(target = "ursaechlichkeit", expression = "java(ursaechlichkeit)"),
                @Mapping(target = "artBedarf", expression = "java(artBedarf)"),
        }
    )
    BedarfProJahr infrastrukturbedarfProJahrModel2Entity(
            final InfrastrukturbedarfProJahrModel model,
            @Context Ursaechlichkeit ursaechlichkeit,
            @Context ArtBedarf artBedarf);

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(target = "abfragevarianten", ignore = true),
        }
    )
    Abfrage entity2TargetEntity(final Abfrage source, @MappingTarget final Abfrage target);

    /**
     * Gleicht die Abfragevarianten der bereits gespeicherten Abfrage mit denen der übergebenen Abfrage
     * ab.
     * <p>
     * Bestehende Abfragevarianten, Wohneinheiten und Bedarfe werden anhand ihres fachlichen Schlüssels
     * aktualisiert statt gelöscht und neu angelegt. Nicht mehr vorhandene Einträge werden entfernt und
     * neue Einträge hinzugefügt. Dadurch müssen bei einer Aktualisierung nicht alle abhängigen Zeilen
     * gelöscht und neu eingefügt werden.
     */
    @AfterMapping
    default void afterMappingEntity2TargetEntity(final Abfrage source, @MappingTarget final Abfrage target) {
        if (target.getAbfragevarianten() == null) {
            target.setAbfragevarianten(source.getAbfragevarianten());
        } else {
            mergeList(
                    target.getAbfragevarianten(),
                    source.getAbfragevarianten(),
                    abfragevariante -> Arrays.asList(abfragevariante.getAbfragevarianteId(), abfragevariante.getArtAbfragevariante()),
                    this::mergeAbfragevariante);
        }
    }

    @Mappings(
        {
                @Mapping(target = "id", ignore = true),
                @Mapping(target = "createdDateTime", ignore = true),
                @Mapping(target = "lastModifiedDateTime", ignore = true),
                @Mapping(target = "wohneinheiten", ignore = true),
                @Mapping(target = "bedarfe", ignore = true),
        }
    )
    void entity2TargetEntity(final Abfragevariante source, @MappingTarget final Abfragevariante target);

    default void mergeAbfragevariante(final Abfragevariante source, final Abfragevariante target) {
        entity2TargetEntity(source, target);
        if (target.getWohneinheiten() == null) {
            target.setWohneinheiten(source.getWohneinheiten());
        } else {
            mergeList(
                    target.getWohneinheiten(),
                    source.getWohneinheiten(),
                    wohneinheiten -> Arrays.asList(
                            wohneinheiten.getUrsaechlichkeit(),
                            wohneinheiten.getJahr(),
                            wohneinheiten.getFoerderart()),
                    (sourceWohneinheiten, targetWohneinheiten) -> targetWohneinheiten.setWohneinheiten(sourceWohneinheiten.getWohneinheiten()));
        }
        if (target.getBedarfe() == null) {
            target.setBedarfe(source.getBedarfe());
        } else {
            mergeList(
                    target.getBedarfe(),
                    source.getBedarfe(),
                    bedarf -> Arrays.asList(bedarf.getUrsaechlichkeit(), bedarf.getArtBedarf(), bedarf.getJahr()),
                    (sourceBedarf, targetBedarf) -> {
                        targetBedarf.setAnzahlPersonenGesamt(sourceBedarf.getAnzahlPersonenGesamt());
                        targetBedarf.setAnzahlPersonenZuVersorgen(sourceBedarf.getAnzahlPersonenZuVersorgen());
                        targetBedarf.setAnzahlGruppen(sourceBedarf.getAnzahlGruppen());
                    });
        }
    }

    /**
     * Gleicht die Zielliste anhand eines fachlichen Schlüssels mit der Quellliste ab: Einträge ohne
     * Gegenstück
     * in der Quellliste werden entfernt, vorhandene Einträge mit den Werten aus der Quellliste
     * aktualisiert
     * und neue Einträge hinzugefügt. Die Zielliste wird dabei in-place verändert.
     *
     * @param target zu aktualisierende Liste.
     * @param source Liste mit den aktuellen Einträgen.
     * @param keyExtractor ermittelt den fachlichen Schlüssel eines Eintrags.
     * @param update überträgt die Werte eines Quell-Eintrags auf den zugehörigen Ziel-Eintrag.
     */
    default <T> void mergeList(
            final List<T> target,
            final List<T> source,
            final Function<T, List<?>> keyExtractor,
            final BiConsumer<T, T> update) {
        final Map<List<?>, T> sourceByKey = new LinkedHashMap<>();
        ListUtils.emptyIfNull(source).forEach(element -> sourceByKey.put(keyExtractor.apply(element), element));

        target.removeIf(element -> !sourceByKey.containsKey(keyExtractor.apply(element)));

        final Map<List<?>, T> targetByKey = new HashMap<>();
        target.forEach(element -> targetByKey.put(keyExtractor.apply(element), element));

        sourceByKey.forEach((key, sourceElement) -> {
            final T targetElement = targetByKey.get(key);
            if (targetElement == null) {
                target.add(sourceElement);
            } else {
                update.accept(sourceElement, targetElement);
            }
        });
    }
}
