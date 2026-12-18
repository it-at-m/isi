# Einführung

## Worum geht es?

Wenn in München neue Wohnungen entstehen, ziehen Familien zu, und die Stadt muss rechtzeitig genug Plätze in
Kinderkrippen, Kindergärten, Grundschulen und in der Nachmittagsbetreuung schaffen. Das ist eine Pflichtaufgabe der
Kommune. Das **Informationssystem für soziale Infrastrukturplanung (ISI)** unterstützt das Referat für Stadtplanung und
Bauordnung dabei und löst die bisherigen Planungsinstrumente ab.

Kurz gesagt beantwortet ISI die Frage: _Wie viele Betreuungs- und Schulplätze braucht ein neues Wohngebiet, wann, und
reichen die vorhandenen Einrichtungen in der Umgebung dafür aus?_

## Was man mit ISI macht

**Abfragen** sind der Einstieg. Ein Planungsverfahren, das neue Wohnungen ermöglicht, wird in ISI als Abfrage erfasst:

- Bauleitplanverfahren (z. B. ein neuer Bebauungsplan)
- Baugenehmigungsverfahren
- weitere Verfahren

Zu einer Abfrage gehören unter anderem die Lage, die geplanten Wohneinheiten bzw. Geschossflächen und der Zeitplan,
in dem gebaut wird (Bauraten). Eine Abfrage kann mehrere Varianten haben, z. B. für unterschiedliche Planungsstände.

**Bedarfsmeldung.** Die zuständigen Fachstellen für Kitas, Schulen und die Sozialplanung melden zu einer Abfrage
ihre Bedarfe, z. B. wie viele Plätze sie in welcher Einrichtung vorsehen. Die Abfrageerstellung übernimmt diese
gemeldeten Bedarfe anschließend in die Abfrage.

**Sachbearbeitung.** Fachleute prüfen die Angaben der Abfrageerstellung und bearbeiten sie. Aus den Wohneinheiten und
Bauraten berechnet ISI mit hinterlegten Orientierungswerten, wie viele Kinder in welchem Alter zu erwarten sind und
welche Plätze daraus folgen. Unterschieden wird zwischen Bedarfen, die das Planungsverfahren selbst verursacht
(planungsursächlich), und solchen nach der Sozialgerechten Bodennutzung (SoBoN). Die Sachbearbeitung legt außerdem
fest, welche Variante einer Abfrage maßgeblich ist, und gibt die Werte für die Berichte an.

**Bauvorhaben** fassen mehrere Abfragen zusammen, die zum selben Bauprojekt gehören. Die Sachbearbeitung verknüpft die
Abfragen mit dem passenden Bauvorhaben.

**Infrastruktureinrichtungen** sind die bestehenden und geplanten Einrichtungen: Kinderkrippen, Kindergärten, Häuser
für Kinder, Nachmittagsbetreuung an Grundschulen, Grund- und Mittelschulen sowie Nachbarschaftstreffs. Gepflegt werden
sie von den jeweils zuständigen Fachstellen. Sie lassen sich auf der Karte zusammen mit den Abfragen anzeigen.

**Auswertungen.** Die Ergebnisse gehen in ein Reporting, aus dem Berichte z. B. je Kitaplanungsbereich oder je
Schulsprengel entstehen.

Jede Abfrage durchläuft einen festen Ablauf von der Anlage über die Sachbearbeitung bis zur Erledigung.

### Rollen

Was eine Person in ISI sehen und bearbeiten darf, hängt von ihrer Rolle ab:

| Rolle                        | Aufgabe                                                                                                                                                                      |
| ---------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Abfrageerstellung            | legt Abfragen an und übernimmt später die gemeldeten Bedarfe der Fachstellen                                                                                                 |
| Sachbearbeitung              | prüft und bearbeitet die Angaben der Abfrageerstellung, verknüpft Abfragen mit Bauvorhaben, legt die maßgebliche Abfragevariante fest und gibt die Werte für die Berichte an |
| Bedarfsmeldung Kita          | pflegt Kinderkrippen und Kindergärten als Einrichtungen und meldet bei Abfragen die Bedarfe                                                                                  |
| Bedarfsmeldung Schule        | pflegt Schulen als Einrichtungen und meldet bei Abfragen die Bedarfe                                                                                                         |
| Bedarfsmeldung Sozialplanung | pflegt Nachbarschaftstreffs als Einrichtungen und meldet bei Abfragen die Bedarfe                                                                                            |
| Flächenbedarfsmeldung        | trägt künftig bei der Bedarfsmeldung eigene Werte ein                                                                                                                        |
| Anwender                     | sieht die Daten, ohne sie zu ändern                                                                                                                                          |
| Admin                        | administrative Aufgaben                                                                                                                                                      |

Für die lokale Entwicklung gibt es zu jeder Rolle einen Testbenutzer, siehe [Technischer Setup](/technical_setup).

## Wie ISI aufgebaut ist

ISI besteht aus mehreren Anwendungen, die zusammen laufen. Alle liegen im Repository
[it-at-m/isi](https://github.com/it-at-m/isi), jede in einem eigenen Ordner.

```text
Browser ──► Gateway ──► frontend
              │  Anmeldung über Keycloak
              ├──► backend ──► Datenbank (PostgreSQL/PostGIS), Suche (Elasticsearch), Dokumente (S3), E-Mail
              │       └──► reporting-eai ──► Reporting-Datenbank ──► pentaho (ETL) ──► Metabase (Berichte)
              ├──► geodata-eai ──► Geodatendienst der Stadt   (extern)
              └──► master-eai  ──► Adressdienst der Stadt     (extern)
```

Das **Gateway** ist der einzige Einstiegspunkt für den Browser. Es übernimmt die Anmeldung und leitet Anfragen an die
Anwendungen weiter. ISI verwendet dafür das Gateway der [Referenzarchitektur von it@M](https://refarch.oss.muenchen.de/).

### Die Ordner im Repository

| Ordner                                                                    | Was es ist                             | Was es macht                                                                                                                                                                                                |
| ------------------------------------------------------------------------- | -------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| [`frontend`](https://github.com/it-at-m/isi/tree/main/frontend)           | Weboberfläche (Vue 3, Vuetify)         | Alles, was Nutzerinnen und Nutzer sehen: Formulare für Abfragen, Bauvorhaben und Einrichtungen, Karte, Suche, Startseiten je Rolle.                                                                         |
| [`backend`](https://github.com/it-at-m/isi/tree/main/backend)             | zentrale Anwendung (Java, Spring Boot) | Speichert alle Daten, prüft Rechte, steuert den Ablauf der Abfragen, berechnet Wohneinheiten und Bedarfe, stellt die Suche bereit, legt Dokumente ab und verschickt Benachrichtigungen.                     |
| [`geodata-eai`](https://github.com/it-at-m/isi/tree/main/geodata-eai)     | Schnittstelle zu Geodaten              | Liefert zu einem Punkt oder einer Fläche auf der Karte die betroffenen Flurstücke, Gemarkungen, Stadtbezirke, Viertel, Kitaplanungsbereiche und Schulsprengel. Fragt dafür den Geodatendienst der Stadt an. |
| [`master-eai`](https://github.com/it-at-m/isi/tree/main/master-eai)       | Schnittstelle zu Adressen              | Sucht Münchner Adressen für die Eingabe der Lage. Fragt dafür den Adressdienst der Stadt an.                                                                                                                |
| [`reporting-eai`](https://github.com/it-at-m/isi/tree/main/reporting-eai) | Schnittstelle zum Reporting            | Übernimmt die Ergebnisse der Sachbearbeitung in eine eigene Reporting-Datenbank und startet die Aufbereitung in Pentaho.                                                                                    |
| [`pentaho`](https://github.com/it-at-m/isi/tree/main/pentaho)             | ETL-Jobs                               | Bereitet die Daten aus Backend und Reporting für die Berichte in Metabase auf.                                                                                                                              |
| [`stack`](https://github.com/it-at-m/isi/tree/main/stack)                 | lokale Umgebung                        | Startet mit Podman oder Docker alles, was ISI lokal braucht: Keycloak mit Testbenutzern, Datenbanken, S3, Mailserver, Gateway und auf Wunsch alle Anwendungen.                                              |
| [`loadtest`](https://github.com/it-at-m/isi/tree/main/loadtest)           | Lasttest                               | Prüft mit vielen gleichzeitigen Nutzern, wie sich Backend und Reporting unter Last verhalten.                                                                                                               |
| [`docs`](https://github.com/it-at-m/isi/tree/main/docs)                   | Dokumentation                          | Diese Seiten.                                                                                                                                                                                               |

Eine **EAI** (_Enterprise Application Integration_) ist bei ISI eine kleine Anwendung, die genau eine fremde
Schnittstelle anbindet. So bleibt das Backend unabhängig davon, wie die Dienste der Stadt aufgebaut sind.

## Was davon man selbst betreiben kann

Alles im Repository ist frei verfügbar und läuft lokal ohne Zugang zum Netz der Stadt. Nur der Adress- und der
Geodatendienst sowie einige Kartenebenen gehören der Stadt und sind von außen nicht erreichbar. ISI läuft auch ohne sie,
einzelne Funktionen fehlen dann. Was genau, steht unter [Externe Dienste](/externe-dienste).

Wie man ISI startet, steht unter [Technischer Setup](/technical_setup).
