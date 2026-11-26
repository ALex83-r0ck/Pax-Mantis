# PaxMentis - Dein psychologisches Schutzsystem

PaxMentis ist eine Android-App, die als stabiler Anker in psychischen Ausnahmesituationen dient. Sie kombiniert moderne technologische Sicherheitsstandards mit bewährten psychologischen Techniken, um in Krisenmomenten wie Panikattacken, Dissoziation oder depressiven Phasen sofortige Unterstützung zu bieten.

## 🌟 Hauptfunktionen

### 1. Krisen-Kompass (Zentraler Rettungshub)
Ein intelligentes Modul, das auf Knopfdruck spezialisierte Hilfe bietet:
*   **Akute Panikhilfe:** Geführte Atem- und Beruhigungsschritte mit direktem Notfall-Kontakt-Button. Oben steht immer: *„Das ist eine Panikattacke. Sie ist unangenehm, aber nicht gefährlich.“* – mit einem Timer bis zum typischen Höhepunkt nach etwa 10 Minuten, damit die Angst vor der Angst nicht weiter anheizt.
*   **Mein Panik-Plan:** In einer ruhigen Minute aufschreiben, was in einer Attacke hilft, was nicht hilft und was die Vertrauensperson tun kann. Im Panik-Screen erscheint genau das – in den eigenen Worten und gut lesbar für den Menschen daneben. Lässt sich mit der Vertrauensperson teilen.
*   **Erdung (5-4-3-2-1 Methode):** Technik gegen Dissoziation und Flashbacks, um die Wahrnehmung ins Hier und Jetzt zurückzuholen.
*   **Sanfte Hilfe (Depression):** Unterstützung bei Antriebslosigkeit durch "Tiny Steps" (kleine, machbare Aufgaben).
*   **Sicherer Ort:** Geführte mentale Imagination zur Schaffung eines inneren Rückzugsorts.
*   **Nachtwache:** Ein spezieller Modus für die Nacht (22:00 - 06:00 Uhr) mit beruhigender, flüsternder Stimme und augenschonendem Design.

### 2. Kommunikation & Präsenz
*   **Neutral-Messaging:** Hilft dabei, hochemotionale Gedanken in sachliche, stoische Nachrichten umzuformulieren, um Konflikte zu deeskalieren.
*   **Shared Reality ("Stellung halten"):** Ein-Klick-Statusmeldung via WhatsApp, um Präsenz und Stabilität zu signalisieren, ohne ein Gespräch führen zu müssen.

### 3. Alltags-Werkzeuge
*   **Interaktive Atem-Übung:** Visuelle und haptische (Vibration) Anleitung zur Atemregulation (z.B. Box-Breathing).
*   **Sorgenstuhl:** Ein digitaler Ort, um belastende Gedanken sicher "abzulegen" und zu reflektieren.
*   **Schlafhilfe:** Einschlaf-Meditation mit sanften Affirmationen und atmosphärischem Sternenhimmel.

## 🛡️ Sicherheit & Datenschutz
*   **Biometrischer Schutz – gezielt statt überall:** Persönliche Bereiche (Sorgenstuhl, Einstellungen) sind per Fingerabdruck, Gesichtserkennung oder Geräte-PIN geschützt und sperren sich wieder, sobald die App in den Hintergrund geht. Alle Notfall-Funktionen (Panikhilfe, Atmung, Erdung, Nachtwache, Notruf) sind bewusst **ohne** Entsperren erreichbar – in einer Krise darf kein Fingerabdruck-Dialog im Weg stehen.
*   **SQLCipher-Verschlüsselung:** Alle persönlichen Einträge (z.B. im Sorgenstuhl) werden lokal verschlüsselt gespeichert. Der Datenbankschlüssel wird pro Gerät zufällig erzeugt und über den Android Keystore geschützt.
*   **Offline-First:** Alle kritischen Beruhigungsfunktionen funktionieren ohne Internetverbindung, um absolute Zuverlässigkeit zu garantieren.

## ⚙️ Technische Highlights
*   **Framework:** Jetpack Compose (Modernes UI-Toolkit)
*   **Sprachausgabe (TTS):** Optimierte, sanfte Frequenzen zur Beruhigung des Nervensystems.
*   **Haptisches Feedback:** Nutzung der Vibrations-API für geführte Übungen mit geschlossenen Augen.
*   **Architektur:** MVVM mit Hilt (Dependency Injection), Repository für die Datenbank, gemeinsamer TTS-Helfer und reine, unit-getestete Logik im `domain`-Paket.

## 🧪 Tests
*   **Unit-Tests (JVM):** `./gradlew testDebugUnitTest` – Logik für Panikhilfe, Nachtwache, WhatsApp-Nummern und Neutral-Messaging.
*   **Instrumented Tests (Gerät/Emulator):** `./gradlew connectedDebugAndroidTest` – Datenbankschicht (Room-DAO).

## 🚀 Installation & Erste Schritte
1.  **Biometrie einrichten:** Stelle sicher, dass dein Handy Fingerabdruck oder Gesichtserkennung aktiviert hat.
2.  **Stimme verbessern:** Gehe in die App-Einstellungen und folge der Anleitung, um ein hochwertiges Sprachpaket herunterzuladen.
3.  **Notfallkontakt hinterlegen:** Trage in den Einstellungen die Nummer deiner Vertrauensperson ein.

---
*Hinweis: PaxMentis ist ein unterstützendes Werkzeug und ersetzt keine professionelle psychotherapeutische oder ärztliche Behandlung. In akuten Notfällen wenden Sie sich bitte immer an den ärztlichen Bereitschaftsdienst (116117) oder den Notruf (112). Zudem ist es noch nicht ausgereift und unterliegt ständiger Überarbeitung und Optimierung.*

<img width="379" height="631" alt="image" src="https://github.com/user-attachments/assets/94029ca6-294f-46ec-910e-bce975880166" />
<img width="299" height="588" alt="image" src="https://github.com/user-attachments/assets/d5baac71-ceb9-4d2d-a2a2-d93b356d6e55" />


