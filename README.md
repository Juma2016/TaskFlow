# TaskFlow

Wir entwickeln TaskFlow als Webanwendung für die Lehrveranstaltung Software Quality. Damit sollen Benutzer ihre Aufgaben anlegen, bearbeiten, filtern und löschen können.

**Team QualityForge:** Mario Shenouda, Ali Zolfaghari, Maryam Taied, Liyu Wu.

## Unser aktueller Stand

Datenbank (SQLite), Aufgabenlogik (`TaskService`), Eingabeprüfung (`TaskValidator`), JSON-Backup und die REST-API mit Javalin sind eingebaut und mit automatisierten Tests (JUnit 5, Mockito und JaCoCo) geprüft. Die Browseroberfläche unter `src/main/resources/public/` nutzt die REST-API direkt und benötigt keine zusätzlichen Frontend-Abhängigkeiten.

- [Unsere Qualitätsplanung](docs/Qualitaetsplan.md)
- [Unser Fortschritt vom 27.10.2026](docs/Fortschritt_2026-10-27.md)
- [Unser Walkthrough und Fortschritt vom 13.11.2026](docs/Fortschritt_2026-11-13.md)

## Projekt starten

Wir brauchen ein JDK ab Version 17, Maven 3.9.x und Git. In VS Code öffnen wir den Ordner mit der `pom.xml` und warten, bis VS Code das Maven-Projekt geladen hat.

Mit `java -version` und `mvn -version` prüfen wir die installierten Versionen. Danach starten wir im Projektordner:

```sh
mvn clean compile
mvn compile exec:java
```

Die Weboberfläche ist unter [http://localhost:7070/ui/](http://localhost:7070/ui/) erreichbar. Mit `Ctrl+C` im Terminal stoppen wir die Anwendung.

## Aufgaben in der Weboberfläche verwalten

- Über **Neue Aufgabe** legen wir eine Aufgabe an. Titel und Priorität sind Pflichtfelder. Neue Aufgaben beginnen im Status **Offen**.
- Über **Bearbeiten** können wir auch den Status ändern. **Details** zeigt unter anderem die ID, die Erstellungszeit und den Statusverlauf.
- Die Suche berücksichtigt Titel und Beschreibung. Status, Priorität und Fälligkeit lassen sich kombinieren. Die Statistik oben zeigt immer alle Aufgaben, unabhängig von den Filtern.
- Unter **Heute fällig und überfällig** sehen wir direkt beim Öffnen der Seite alle noch nicht abgeschlossenen Aufgaben, die heute fällig oder überfällig sind. Die Filter der Aufgabenliste ändern diese Übersicht nicht.
- Beim **Löschen** fragt die Anwendung zuerst nach einer Bestätigung.
- **Backup erstellen** schreibt eine JSON-Datei in den Ordner `backups/` auf dem Server. Die Oberfläche zeigt den Dateinamen an und startet keinen Download.

## Verfügbare Routen (REST-API)

| Methode & Route | Beschreibung |
|---|---|
| `GET /` | Begrüßungstext („Willkommen bei TaskFlow!“) |
| `GET /ui/` | Statische Dateien für die Browseroberfläche (`src/main/resources/public/`) |
| `GET /api/tasks` | Alle Aufgaben als JSON abrufen (optional mit `?status=`, `?priority=`, `?dueFilter=`, `?keyword=`) |
| `GET /api/tasks/{id}` | Einzelne Aufgabe inkl. Status-Historie abrufen |
| `POST /api/tasks` | Neue Aufgabe erstellen (JSON-Body mit `title`, `description`, `priority`, `dueDate`) |
| `PUT /api/tasks/{id}` | Bestehende Aufgabe aktualisieren |
| `DELETE /api/tasks/{id}` | Aufgabe löschen |
| `GET /api/tasks/stats` | Statistik (Gesamtanzahl, Anzahl pro Status und überfällige Aufgaben) |
| `POST /api/tasks/backup` | Aktuelle Datenbasis als JSON-Datei mit Zeitstempel im Ordner `backups/` sichern |

## Tests und Testabdeckung ausführen

Mit folgendem Befehl führen wir alle Unit-, Repository-, Mockito- und API-Tests aus und erzeugen den JaCoCo-Bericht:

```sh
mvn test
```

Der Coverage-Bericht liegt danach unter `target/site/jacoco/index.html`. Aktuell erreichen wir über **90 % Testabdeckung** (Vorgabe: mindestens 80 % für die Geschäftslogik).

## Projekt- und Paketstruktur

<<<<<<< HEAD
## Struktur und Qualitätskonventionen

- src/main/java/com/taskflow/Main.java: Programmeinstieg und Beispielrouten.
- pom.xml: Java-Zielversion 17, Javalin, Logging, Compiler und Startkonfiguration.
- .vscode/settings.json: automatische Maven-Projektaktualisierung.
- docs/: Qualitätsplanung und Fortschrittsdokumentation.
- target/: generierte Dateien; durch .gitignore ausgeschlossen.

Geplant: getrennte HTTP-, Geschäftslogik- und Datenzugriffsschichten; SQLite, Jackson, JUnit 5, Mockito, JaCoCo. Mindestens 80 % Testabdeckung bei Abnahme, keine bekannten kritischen Defekte, verständliche Benutzerdokumentation.

## Repository und offene Abgabevoraussetzungen

Aktuelles Repository: https://github.com/Juma2016/TaskFlow . Das Übungsblatt verlangt GitLab. Noch ist kein GitLab-Ziel bekannt und keine Zustimmung zur Plattformabweichung dokumentiert. Bestehende Historie und GitHub-origin wurden erhalten. Ein späteres GitLab-Ziel kann als zusätzlicher Remote ergänzt werden.

Die Aufteilung der weiteren Arbeiten besprechen wir im Team.

## Projektstruktur: Datenbank- und Modellschicht

Die Persistenzschicht und die zugehörigen Datenmodelle von **TaskFlow** sind wie folgt strukturiert:

| Paket / Datei | Zweck / Beschreibung |
| :--- | :--- |
| **`com.taskflow.db`** | **Datenbank- und Persistenzschicht (Data Logic)** |
| `DatabaseManager.java` | Verwaltet SQLite-Verbindungen, aktiviert `WAL`-Modus, Foreign Keys sowie Busy-Timeout und initialisiert Tabellen und Indizes über `schema.sql`. |
| `TaskRepository.java` | Definiert die Schnittstelle (Interface) für CRUD-Operationen, Filterabfragen, Statistiken und JSON-Backups zur Entkopplung von Geschäftslogik und Datenbank. |
| `SqliteTaskRepository.java` | Implementiert `TaskRepository` mit JDBC (`PreparedStatement`), Transaktionssicherheit, dynamischen SQL-Filtern, Historien-Tracking und atomarem JSON-Backup/Restore. |
| **`com.taskflow.model`** | **Datenmodelle und DTOs (Domain Models)** |
| `Task.java` | Repräsentiert eine einzelne Aufgabe inklusive aller Attribute (ID, Titel, Beschreibung, Priorität, Status, Fälligkeits- und Erstellungsdatum) sowie der Änderungshistorie. |
| `TaskStatusHistory.java` | Modelliert einen einzelnen Statuswechsel einer Aufgabe (alter Status, neuer Status, Zeitstempel) für die Nachvollziehbarkeit in der Detailansicht. |
| `Priority.java` | Enum zur Definition der erlaubten Prioritätsstufen (`NIEDRIG`, `MITTEL`, `HOCH`). |
| `TaskStatus.java` | Enum zur Definition der möglichen Aufgabenstatus (`OFFEN`, `IN_BEARBEITUNG`, `ABGESCHLOSSEN`). |
| `TaskFilterCriteria.java` | Kapselt Such- und Filterkriterien (Status, Priorität, Fälligkeitszeitraum wie überfällig/heute/diese Woche, Suchbegriff) für Datenbankabfragen. |
| `TaskStatistics.java` | Datentransferobjekt (DTO) zur Bündelung der aggregierten Aufgabenstatistiken (Anzahl pro Status, überfällige Aufgaben, Gesamtanzahl). |
=======
| Pfad / Package | Inhalt |
|---|---|
| `src/main/java/com/taskflow/Main.java` | Startpunkt der Anwendung (initialisiert DB, Service und startet Javalin auf Port 7070). |
| `src/main/java/com/taskflow/api/TaskApp.java` | Konfiguration der Javalin-App, REST-Routen, Fehlerbehandlung und Static-Files. |
| `src/main/java/com/taskflow/service/TaskService.java` | Geschäftslogik für Aufgaben, Filterung, Statistik und Backup. |
| `src/main/java/com/taskflow/validation/TaskValidator.java` | Prüfung der Pflichtfelder (`title`, `priority`). |
| `src/main/java/com/taskflow/dto/CreateTaskRequest.java` | Request-Objekt für das Erstellen und Aktualisieren von Aufgaben. |
| `src/main/java/com/taskflow/db/` | `DatabaseManager`, `TaskRepository` und `SqliteTaskRepository` für den SQLite-Datenzugriff und JSON-Backups. |
| `src/main/java/com/taskflow/model/` | Datenmodelle (`Task`, `Priority`, `TaskStatus`, `TaskStatusHistory`, `TaskFilterCriteria`, `TaskStatistics`). |
| `src/main/resources/schema.sql` | SQLite-Tabellen (`tasks`, `task_status_history`) und Indizes. |
| `src/main/resources/public/` | Ordner für die Web-Oberfläche (HTML/CSS/JS). |
| `src/test/java/com/taskflow/` | Automatisierte Tests (`TaskApiTest`, `TaskServiceTest`, `TaskServiceMockitoTest`, `TaskValidatorTest`, `SqliteTaskRepositoryTest`). |
| `docs/` | Qualitätsplan und Fortschrittsberichte. |
>>>>>>> 38145ef934c840f9701b4b1ead8162a941a59c02
