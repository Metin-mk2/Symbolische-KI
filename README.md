# Symbolische KI für Guard & Towers

Diese README beschreibt eine im Modul „KI – Symbolische Intelligenz“ erbrachte Eigenleistung, die mit der Note 1,0 bewertet wurde.
Das Repository umfasst den abschließenden Teil der Arbeit und enthält:
1. Eine Game-Engine auf Basis symbolischer KI
2. Eine Python-Anbindung an den Game-Server zur Ausführung von Spielen
3. Umfangreiche Benchmarks
4. Simulationen und Spielanalysen


Spielregeln: http://www.turm-und-waechter.de/

---

## Inhaltsverzeichnis
1. [Überblick](#überblick)
2. [Hauptfunktionen](#hauptfunktionen)
3. [Spielanalyse](#spielanalyse)
4. [Gameserver-Anbindung](#gameserver-anbindung)
---

## Architektur
![Architecture](resources/architecture.png)

---

## Überblick

Die KI kombiniert eine **Bitboard‑Repräsentation** für extrem schnelle Zugerzeugung mit einem **Alpha‑Beta‑Suchalgorithmus**, erweitert um Quieszenzsuche, Null‑Move‑Pruning und einer anspruchsvollen Bewertungsfunktion.

---

## Hauptfunktionen

### Bitboard-Implementierung
Die Bitboard-Repräsentation, die ermöglicht:

- Extrem schnelle Zugerzeugung durch Bitoperationen
- Minimaler Speicherverbrauch durch Nutzung von primitiven `long`-Werten
- Effiziente Bewertung durch Bitmasken


### Suchalgorithmus
Die Alpha-Beta-Suche bietet:

- Tiefenbegrenzte Suche mit konfigurierbarer Tiefe
- Quieszenzsuche gegen Horizont-Effekte
- Nullzug-Pruning zur Suchraumreduktion
- Zeitmanagement für den Einsatz im Wettkampf

### Bewertungsfunktion
Die Bewertung berücksichtigt:

- Materialverhältnis (Wert der Figuren)
- Positionsvorteile (Zentrumsbeherrschung, Aktivität)
- Strategische Muster (Turmhöhen, Bedrohungen)
- Angriffs- und Verteidigungsmetriken

### Performance-Optimierungen
- Array-basierte Zugrepräsentation zur Vermeidung von Objekterzeugung
- Schnelle Board-Updates durch Bitoperationen
- Minimale Speicherzuweisungen während der Suche
- Effizientes Kopieren von Spielzuständen
- Früher Abbruch bei Zeitüberschreitung

---

## Spielanalyse

Im Paket `GameAnalysis` befindet sich ein Analysemodul, das auf Basis einer CSV-Datei (`simulation_results.csv`) umfangreiche Auswertungen zu gespielten Partien durchführt:

### Ausgewertete Kennzahlen
- Siegverteilung (Blau vs. Rot)
- Durchschnittliche Zuganzahl
- Durchschnittliche Bedenkzeit von Blau
- Durchschnittliche Anfangsbewertung
- Korrelation zwischen Anfangsbewertung und Sieg

### Visualisierungen (erstellt mit JFreeChart)
- Balkendiagramm: Siegesverteilung
- Histogramm: Verteilung der Zuganzahl
- Streudiagramm: Startbewertung vs. Zuganzahl

| | |
|---|---|
| ![](OldVsNew/Analytische%20Results/eval_scatter_log.png) | ![](OldVsNew/Analytische%20Results/eval_winrate.png) |

## Leistungsoptimierungen

| Technik                            | Nutzen                                           |
|-----------------------------------|--------------------------------------------------|
| Array‑basierte Zugrepräsentation  | Vermeidet Objektallokationen                     |
| Bitoperationen                     | Schnellste mögliche Brettupdates                 |
| Minimale Objekterzeugung           | Geringe Garbage‑Collection‑Last                  |
| Effizientes Kopieren von Bretten   | Schnelle Simulation tiefer Suchpfade             |
| Frühe Terminierung                 | Bricht Suche ab, wenn das Zeitlimit erreicht ist |

---

## Gameserver-Anbindung

### Java Server starten
Navigiere zu src/main/java/GameServer und starte dort die Klasse JavaServerNew.
Hinweis: Der Server läuft standardmäßig auf Port 5001.
Bei Änderungen am Port passe bitte die entsprechende Variable in der Datei an und stimme 
die Clients darauf ab.
### Server starten

```bash
# Game‑Server starten
python src/main/pthon/gat-gameserver-main/server.py
3 src/main/pthon/gat-gameserver-main/server.py
```

### Client starten
```bash
# Game‑Client starten
python src/main/pthon/gat-gameserver-main/client.py
```


