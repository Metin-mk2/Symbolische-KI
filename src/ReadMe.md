Dokumentation zum ersten Meilenstein:

Namen:              Metin Karagülle     Amar Kustura        Hussen Mohmed       Kian Nuri
Matrikelnummer:         497071             499146               496421            495329

Wir haben in Laufe unserer Entwicklung 3 Prototypen geschrieben, die sich im Kern ähneln, 
jedoch bei der Speicherung der Moves unterscheiden.

Alle 3 Prototypen setzen dabei auf Bitboards, wobei jeder Turm unterschiedlicher höhe (1-7),
und Guard von beiden Teams jeweils in einem long gespeichert werden.

Diese Bitboards werden in einem long Array zusammengefasst.

Unterschiede:

    Prototyp 1: 
        - Speichert Moves in einem eigenen Move Objekt und mehrere Moves in einer ArrayList
        - Ziel: Einfache Implementierung, jedoch langsamer

    Prototyp 2:
        - Speichert Moves in einem Array, Array der Länge 88
        - 88 setzt aus der maximalen Anzahl an Zügen pro Runde zusammen: 4 Züge Guard + 7*12 Züge von Tower
        - Wir teilen das Array in 8 bereiche auf: 0-3 -> Guard und dann 12er Schritte jeweils ein Turm
        - Dadurch können wir mit unserem Bitboard und der festen Reihenfolge die Position, Ziel und Turmhöhe am Ziel berechnen
        -Probleme: Komplizierte Umsetzung und keine dynamische anpassung des arrays
    
    Prototyp 3:
        - Liegt zwischen der Umsetzung von 1 und 2
        - Speicherung in 2D Array mit Konvention, arr[i][0]=from, arr[i][1]=to, arr[i][3]=turmHöheAmZiel

