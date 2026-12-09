# BetterAndroid™

> Der Android-Launcher, den niemand verlangt hat.

BetterAndroid ist ein voll funktionsfähiger Android-Home-Screen mit der denkbar schlechtesten UX. Man kann damit tatsächlich Apps starten. Man will es nur nicht.

## Features

- **Splash-Screen** mit Ladebalken, der bei 99 % hängen bleibt und dann zurückspringt
- **AGB (47 Seiten)**, die man bis ganz unten scrollen muss, plus Checkbox „Ich habe die AGB nicht nicht gelesen“
- **Cookie-Banner bei jedem Start**: riesiges „ALLE AKZEPTIEREN“, winziges „Einstellungen oder so“; die Schalter schalten zufällig andere wieder ein, die Auswahl wird ignoriert
- **Regenbogen-Hintergrund**, Comic-Schrift, Lauftexte überall
- **Uhr** wechselt alle 6 Sekunden das Format: binär, römisch, Sekunden seit Mitternacht, Prozent des Tages, hexadezimal, pessimistisch
- **App-Raster** mit 5 Spalten, schief gedrehten Icons, sPoNgEbOb-Beschriftung und Zufalls-Schriftgrößen; die Liste beginnt unten
- **Sortierung** nach Länge des Paketnamens, Vokalanzahl, vorletztem Buchstaben oder zufällig (live). Alphabetisch nur mit Premium.
- **Apps weichen aus**: Jeder dritte Tipp verschiebt die App an eine zufällige Stelle
- **Sicherheitsabfrage** mit doppelter Verneinung („wirklich nicht nicht öffnen?“) und zufällig vertauschten Ja/Nein-Knöpfen (Ja ist rot, Nein grün)
- **Captcha** bei jedem dritten App-Start: Rechenaufgabe mit römischen Zahlen, Antwort per Slider
- **Countdown** 3…2…1 vor jedem Start, mit riesigem ABBRECHEN-Knopf
- **Suche per Buchstaben-Slider** statt Tastatur, ohne Rücktaste (nur „Alles löschen“)
- **„App-Liste wird optimiert …“** bei jeder Rückkehr zum Home-Screen
- **Werbebanner**, dessen ✕ dreimal ausweicht und das nach 20 Sekunden wiederkommt
- **Bewertungsdialog** alle 75 Sekunden; weniger als 5 Sterne zählen nicht
- **Premium** für 49,99 €/Woche, leider in keinem Land verfügbar
- **Zurück-Taste** wird mit sarkastischen Toasts quittiert
- Vibration **und Piepton** bei so gut wie allem
- **Sprachausgabe mit Micky-Maus-Stimme**: Jeder Toast wird zusätzlich vorgelesen
- **Konfetti** (💩🤡🦆) bei jeder Berührung
- **System-Update bei jedem Start**: von 0.0.1 auf 0.0.1, mit Rollback zwischendurch
- **Tutorial mit 12 Schritten** bei jedem Start; Überspringen erst ab Schritt 8
- Der ganze Bildschirm **schwankt** leicht hin und her
- **Australien-Modus**: Jedes fünfte Mal steht alles auf dem Kopf
- App-Namen in der **Komplementärfarbe** zum Hintergrund, jeder dritte in **Spiegelschrift**, Icons in zufälligen Größen
- „Ja“ muss man **1,5 Sekunden gedrückt halten**
- **Vollbild-Werbung** vor jedem zweiten App-Start, das ✕ erscheint erst nach 5 Sekunden in einer zufälligen Ecke
- **Newsletter-Popup** mit „Nein, ich bleibe lieber ahnungslos und allein“
- Uhr jetzt auch in **Morsecode**
- Such-Slider sortiert die Buchstaben **nach Häufigkeit im Deutschen** (E N I S R A T …), mit **Autokorrektur**, die in 20 % der Fälle einen zufälligen Buchstaben einsetzt
- **Pixel-Icons** (14 × 14 Pixel, hochskaliert, ohne Glättung)
- **Icon-Roulette**: Bei jeder dritten Rückkehr (im Schnitt) zeigt jede App das Icon ihres Nachbarn
- **Neigungssteuerung**: Das App-Raster rutscht zur Seite, wenn man das Handy kippt
- **Schütteln** mischt alle Apps neu
- **Spaltenanzahl** wechselt bei jeder Rückkehr zufällig zwischen 4 und 7
- Jeder App-Name in einer **anderen Schriftart**
- **Erfolge** fürs Tippen („Hast du nichts Besseres zu tun?“)
- **„Bist du noch da?“** nach 30 Sekunden ohne Berührung, der Knopf weicht zweimal aus
- **Klammi 📎**, der hilflose Assistent, taucht regelmäßig auf, gibt nutzlose Tipps, liest sie vor und verdeckt dabei Apps
- Countdown zählt jetzt **3, 2, 1, ½, ¼, ⅛, 0,001**
- Wetteranzeige: „draußen“

## Notausgang

Fünfmal auf das **™** oben rechts tippen. Dort kann man einen anderen Standard-Launcher wählen.

## Bauen

```bash
./gradlew installDebug
```

Danach die Home-Taste drücken und BetterAndroid™ als Launcher wählen. Auf eigene Gefahr.

Voraussetzungen: Android SDK mit Plattform 37.1, JDK 17+ (z. B. das JBR aus Android Studio).
