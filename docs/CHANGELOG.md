# Changelog

Alle nennenswerten Änderungen. Format nach
[Keep a Changelog](https://keepachangelog.com/).

## [Unreleased]

(noch nichts)

---

## [1.4] – 2026-12-06 (versionCode 6)

### Added
- **Undo/Rückgängig:** „↩" in der Top-Leiste macht die letzte Änderung rückgängig –
  Bauteile einfügen/löschen, Leitungen ziehen, Verschieben, Umbenennen, Verknüpfen
  (per Antippen und aus der Liste), Verzögerung/Schwelle ändern. Stapel bis zu
  60 Schritte; die Simulation muss dafür gestoppt sein
- **Kurzschluss-Warnung:** Die Engine prüft pro Tick, ob die L-/0-Seite (bzw. L1/2/3
  und 0) über leitende Kontakte direkt verbunden ist – beim ersten Auftreten erscheint
  eine Meldung, Spulen dazwischen lösen nichts aus
- **Unverdrahtete Ports:** Jeder Anschluss, an dem keine Leitung endet, bekommt im
  Entwurf einen dezenten orangen Ring (Pneumatik-Auslässe 3/5 bleiben ausgenommen,
  die dürfen offen entlüften; während der Simulation wird nichts gezeichnet)
- **Grenzschalter B (Schließer) und B-Öffner:** Rollenschalter, der an einer
  verknüpften Zylinderposition aus- bzw. zurückfährt (Schwelle 25/50/75 % einstellbar,
  Verknüpfen über „Zylinder antippen"), Name = „B1/B2"
- **Sim-Start räumt auf:** Beim ▶-Start werden Motorschutzschalter zurückgestellt,
  Taster/Ventile losgelassen, Zylinder in Grundstellung und Zeitrelais auf Null gesetzt
  (Störungen latchten zuvor über das Datei-Laden hinaus)
- **Beispiel „Wendeschütz":** K1/K2 mit Gegensprech-Verriegelung, Selbsthaltung,
  Not-Halt (S0) und Phasentausch für die Rückwärtsdrehung
- **Beispiel „Grenzschalter":** Zylinder mit 3/2-Ventil meldet seine Position in den
  Stromlaufplan (B1 = angedockt, B2 = Grundstellung)

### Tests
- `EngineTest` auf 61 Checks erweitert (u. a. vier Kurzschluss-Fälle und der
  Grenzschalter inkl. Schwelle), `ExSanity` auf 43 Checks (Wendeschütz-Folge:
  vorwärts → Sperre → Not-Halt → rückwärts → Sperre; Grenzschalter-Meldung in
  beiden Zylinderlagen; offene Ports)

---

## [1.3] – 2026-11-12 (versionCode 4)

### Added
- **Motorschutzschalter F (Bimetall):** drei Pole 1‑2/3‑4/5‑6 + Hilfsöffner 95‑96 in
  einem Bauteil – schaltet Leistung UND Steuerstromkreis; im Simulationsbetrieb
  antippen = auslösen (latcht, „Störung"-Anzeige), nochmal antippen = zurückstellen
- **Motor 3~ mit 6 Klemmen:** U1/V1/W1 + U2/V2/W2 – läuft im Stern (Endklemmen
  gebrückt) oder im Dreieck (Endklemmen an den Phasen)
- **Beispiel „Stern-Dreieck-Anlauf":** F1 + Netzschiene K1 + Zeitrelais KT (2 s) +
  Stern- und Dreieckschütz mit Gegensprech-Verriegelung

### Fixed
- Stern-Erkennung in der Engine prüft jetzt die Kontakt-Netzwerk-Graphen statt
  reine Netz-IDs (die Sternschiene verbundet die Endklemmen erst über die
  K2-Hauptkontakte)
- Bimetall-Test-Layout: Haltekontakt wurde von einer Leitung umgangen (Kupfer-Short
  um das Bauteil)

---

## [1.2] – (versionCode 3)

### Added
- **Verknüpfen per Antippen:** Ziel einfach auf dem Plan antippen statt Liste
  durchscrollen – mögliche Ziele pulsieren blau, gestrichelte Verbindungslinie
- **Neues Betriebsmittel Schütz:** Spule A1/A2 + drei Hauptkontakte 1‑2/3‑4/5‑6 in
  EINEM Bauteil; Hilfskontakte verknüpfbar wie gewohnt
- Unverknüpfte Kontakte mahnen gelb pulsierend, bis sie verknüpft sind

### Changed
- Motor-Beispiel auf das Schütz-Bauteil umgebaut (S1, Selbsthaltung K1, Motor M)

---

## [1.1] – (versionCode 2)

### Added
- Betriebsmittel-Bezeichnungen an Bauteilen (Kontakte zeigen die Spulen-Bezeichnung)
- Neue Betriebsmittel: Zeitrelais, Druckschalter, 3/2-Rollenhebelventil,
  Drehstrom-Motor 3~
- Neue Beispiele: Folgeschaltung mit Rollenhebel, Drehstrom-Motor

---

## [1.0] – (versionCode 1)

### Added
- Erste Version: Schaltplan-Editor (Elektro + Pneumatik) mit Live-Simulation,
  Beispielen, Speichern/Laden
