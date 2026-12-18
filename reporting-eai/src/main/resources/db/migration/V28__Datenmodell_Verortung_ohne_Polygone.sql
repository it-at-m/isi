--
-- Entfernt alle Polygone aus den jsonb-Spalten verortung. Kein Report nutzt sie, der Bericht zu Kita-Plätzen liest nur
-- kitaplanungsbereiche -> 0 ->> kitaPlbT. Die JSON-Struktur bleibt sonst gleich. Das Backend überträgt künftig ebenfalls keine Polygone mehr.
--
SET LOCAL search_path = isidbuser, public;

-- Entfernt multiPolygon aus den Elementen eines Arrays. Andere Werte (z. B. null) bleiben unverändert.
CREATE FUNCTION pg_temp.ohne_polygon(gebiete jsonb) RETURNS jsonb AS
$$
SELECT CASE
           WHEN jsonb_typeof(gebiete) = 'array' THEN
               COALESCE((SELECT jsonb_agg(e - 'multiPolygon') FROM jsonb_array_elements(gebiete) e), '[]'::jsonb)
           ELSE gebiete
           END
$$ LANGUAGE sql IMMUTABLE;

CREATE FUNCTION pg_temp.gemarkungen_ohne_polygon(gemarkungen jsonb) RETURNS jsonb AS
$$
SELECT CASE
           WHEN jsonb_typeof(gemarkungen) = 'array' THEN
               COALESCE((SELECT jsonb_agg(
                                    CASE
                                        WHEN g ? 'flurstuecke' THEN
                                            jsonb_set(g - 'multiPolygon', '{flurstuecke}', pg_temp.ohne_polygon(g -> 'flurstuecke'))
                                        ELSE g - 'multiPolygon'
                                        END)
                         FROM jsonb_array_elements(gemarkungen) g), '[]'::jsonb)
           ELSE gemarkungen
           END
$$ LANGUAGE sql IMMUTABLE;

-- Der Report zu Kita-Plätzen liest den ersten Eintrag (-> 0). Die feste Reihenfolge macht das Ergebnis eindeutig.
CREATE FUNCTION pg_temp.kitaplanungsbereiche_ohne_polygon(bereiche jsonb) RETURNS jsonb AS
$$
SELECT CASE
           WHEN jsonb_typeof(bereiche) = 'array' THEN
               COALESCE((SELECT jsonb_agg(e - 'multiPolygon' ORDER BY (e ->> 'kitaPlb')::bigint NULLS LAST)
                         FROM jsonb_array_elements(bereiche) e), '[]'::jsonb)
           ELSE bereiche
           END
$$ LANGUAGE sql IMMUTABLE;

-- Fügt keine Schlüssel hinzu, die es in der Verortung nicht gibt.
CREATE FUNCTION pg_temp.schlank(v jsonb) RETURNS jsonb AS
$$
SELECT (v - 'multiPolygon')
           || (SELECT COALESCE(jsonb_object_agg(a.schluessel, pg_temp.ohne_polygon(v -> a.schluessel)), '{}'::jsonb)
               FROM unnest(ARRAY ['stadtbezirke', 'bezirksteile', 'viertel', 'grundschulsprengel', 'mittelschulsprengel']) a(schluessel)
               WHERE v ? a.schluessel)
           || CASE WHEN v ? 'gemarkungen' THEN jsonb_build_object('gemarkungen', pg_temp.gemarkungen_ohne_polygon(v -> 'gemarkungen')) ELSE '{}'::jsonb END
           || CASE WHEN v ? 'kitaplanungsbereiche' THEN jsonb_build_object('kitaplanungsbereiche', pg_temp.kitaplanungsbereiche_ohne_polygon(v -> 'kitaplanungsbereiche')) ELSE '{}'::jsonb END
$$ LANGUAGE sql IMMUTABLE;

UPDATE abfrage SET verortung = pg_temp.schlank(verortung) WHERE verortung IS NOT NULL;
UPDATE bauvorhaben SET verortung = pg_temp.schlank(verortung) WHERE verortung IS NOT NULL;
UPDATE infrastruktureinrichtung SET verortung = pg_temp.schlank(verortung) WHERE verortung IS NOT NULL;
