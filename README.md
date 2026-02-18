# Ticket-System - Manuelles Testmanagement

**Fallstudie Aufgabenstellung 2** - Kurs DSBPIIJEE01
IU Internationale Hochschule

## Projektbeschreibung

Webanwendung zur Organisation manueller Anwendungstests. Das System ermoeglicht die Verwaltung von Anforderungen, Testfaellen und Testlaeufen mit rollenbasierter Zugriffskontrolle.

## Technologie-Stack

| Technologie | Version | Zweck |
|------------|---------|-------|
| Java | 21 | Programmiersprache |
| Jakarta EE | 11 | Enterprise-Framework |
| JSF (Mojarra) | 4.0 | Web-Frontend (Server-Side Rendering) |
| CDI (Weld) | 5.1.2 | Dependency Injection |
| JPA/Hibernate | 6.4 | ORM / Datenbankzugriff |
| H2 Database | 2.2 | Embedded SQL-Datenbank |
| jBCrypt | - | Passwort-Hashing |
| Maven | - | Build-Tool |
| Tomcat | 11 | Application Server |

## Voraussetzungen

- Java 21 (JDK)
- Apache Tomcat 11
- Maven (oder den mitgelieferten Maven Wrapper `./mvnw` verwenden)

## Installation und Start

### 1. Projekt bauen

```bash
./mvnw clean package
```

### 2. WAR-Datei deployen

Die erzeugte Datei `target/eventmanager-1.0-SNAPSHOT.war` auf Tomcat deployen.

**IntelliJ IDEA:** Run Configuration mit Tomcat 11 und Artifact `helloWorld:war exploded`.

### 3. Anwendung aufrufen

```
http://localhost:8080/helloWorld_war_exploded/
```

Es wird kein separater Datenbankserver benoetigt. Die H2-Datenbank laeuft im Embedded-Modus und speichert die Daten unter `~/eventmanager/data/eventdb.mv.db`. Die Daten bleiben nach einem Tomcat-Neustart erhalten.

## Benutzer und Rollen

Beim ersten Start werden automatisch Demo-Benutzer erstellt.
**Passwort fuer alle Accounts:** `passwort1`

| Benutzername | Rolle | Vorname | Nachname | Berechtigungen |
|-------------|-------|---------|----------|----------------|
| `admin` | ADMIN | System | Admin | Vollzugriff auf alle Funktionen |
| `reqeng` | REQUIREMENTS_ENGINEER | Anna | Mueller | Anforderungen erstellen und verwalten |
| `testmgr` | TESTMANAGER | Max | Schmidt | Testfaelle und Testlaeufe erstellen, Tester zuweisen |
| `tester1` | TESTER | Lisa | Weber | Zugewiesene Testfaelle ausfuehren, Ergebnisse setzen |
| `tester2` | TESTER | Tom | Fischer | Zugewiesene Testfaelle ausfuehren, Ergebnisse setzen |

### Rollenkonzept

| Rolle | Anforderungen | Testfaelle | Testlaeufe | Ergebnisse setzen | Dashboard |
|-------|:---:|:---:|:---:|:---:|:---:|
| ADMIN | Erstellen + Lesen | Erstellen + Lesen | Erstellen + Lesen | Ja | Ja |
| REQUIREMENTS_ENGINEER | Erstellen + Lesen | Lesen | Lesen | Nein | Ja |
| TESTMANAGER | Lesen | Erstellen + Lesen | Erstellen + Lesen | Ja | Ja |
| TESTER | Lesen | Lesen | Lesen | Nur eigene | Ja |

Neue Benutzer koennen sich ueber die Registrierungsseite selbst registrieren.

## Implementierte User Stories

### MUST User Stories

**MUST 1 - Requirements Engineer erstellt Anforderungen**
- Login als `reqeng`
- Navigation: Anforderungen -> Neue Anforderung erstellen
- Eingabe: Titel, Beschreibung, Prioritaet (HIGH/MEDIUM/LOW), Status (DRAFT/ACTIVE/CLOSED)
- Anforderung erscheint in der Anforderungsliste mit Autor und Erstellungsdatum

**MUST 2 - Testmanager erstellt Testfaelle**
- Login als `testmgr`
- Navigation: Anforderungen -> Anforderung oeffnen -> Neuen Testfall erstellen
- Eingabe: Titel, Beschreibung, Erwartetes Ergebnis
- Testfall wird der gewaehlten Anforderung zugeordnet

**MUST 3 - Testmanager erstellt Testlauf**
- Login als `testmgr`
- Navigation: Testlaeufe -> Neuen Testlauf erstellen
- Eingabe: Name, Beschreibung, Tester zuweisen (Dropdown), Testfaelle auswaehlen (Checkboxen)
- Testlauf erscheint in der Uebersicht mit Fortschrittsanzeige (z.B. 0/3)

**MUST 4 - Tester setzt Testergebnis**
- Login als `tester1` oder `tester2`
- Navigation: Testlaeufe -> Zugewiesenen Testlauf oeffnen
- Fuer jeden Testfall: Ergebnis waehlen (PASSED/FAILED/BLOCKED) + optionaler Kommentar
- Button "Alle Ergebnisse speichern" speichert alle Aenderungen auf einmal
- Testlauf-Status wird automatisch aktualisiert:
  - PLANNED: Noch kein Testfall ausgefuehrt
  - IN_PROGRESS: Mindestens ein Testfall ausgefuehrt, aber nicht alle
  - COMPLETED: Alle Testfaelle ausgefuehrt

### COULD User Story

**COULD 6 - Dashboard**
- Navigation: Dashboard (fuer alle eingeloggten Benutzer sichtbar)
- Uebersicht: Anzahl Testlaeufe gesamt, geplant, in Bearbeitung, abgeschlossen
- Tabelle aller Testlaeufe mit Status, Tester, Fortschritt, bestanden/fehlgeschlagen
- Abschnitt "Meine zugewiesenen Testfaelle" zeigt dem Tester seine eigenen Aufgaben

## Testen der Anwendung

### Tests

1. **MUST 1:** Login als `reqeng` / `passwort1` -> Anforderungen -> Neue Anforderung erstellen -> Titel und Beschreibung eingeben -> Speichern -> Pruefen ob in Liste sichtbar

2. **MUST 2:** Login als `testmgr` / `passwort1` -> Anforderungen -> Eine Anforderung oeffnen -> Neuen Testfall erstellen -> Titel, Beschreibung, Erwartetes Ergebnis eingeben -> Speichern -> Pruefen ob bei Anforderung sichtbar

3. **MUST 3:** Login als `testmgr` / `passwort1` -> Testlaeufe -> Neuen Testlauf erstellen -> Name eingeben, Tester zuweisen, Testfaelle waehlen -> Speichern -> Pruefen ob in Liste mit Fortschritt 0/X

4. **MUST 4:** Login als `tester1` / `passwort1` -> Testlaeufe -> "Sprint 1 - Login Tests" oeffnen -> Ergebnisse setzen (PASSED/FAILED/BLOCKED) -> Alle Ergebnisse speichern -> Pruefen ob Fortschritt sich aktualisiert (z.B. 3/3)

5. **COULD 6:** Login als beliebiger Benutzer -> Dashboard -> Statistik und Testlauf-Uebersicht pruefen

### Vorhandene Testdaten

Die Anwendung erstellt beim ersten Start automatisch:

- **5 Benutzer:** admin, reqeng, testmgr, tester1, tester2
- **3 Anforderungen:** Login-Funktion, Benutzerregistrierung, Passwort zuruecksetzen
- **5 Testfaelle:** Zugeordnet zu den Anforderungen (Login-Tests + Registrierungs-Tests)
- **2 Testlaeufe:**
  - "Sprint 1 - Login Tests" (zugewiesen an Lisa Weber / tester1, 3 Testfaelle)
  - "Sprint 1 - Registrierung Tests" (zugewiesen an Tom Fischer / tester2, 2 Testfaelle)

## Projektstruktur

```
src/main/java/iu/piisj/eventmanager/
├── PersistenceProducer.java          # Singleton EntityManagerFactory
├── DataInitializer.java              # Demo-Testdaten beim Start
├── AuthServlet.java                  # URL-basierter Zugriffsschutz
├── accessmanagement/                 # Rollen-Interceptor (@OrganizerOnly)
├── dto/                              # Data Transfer Objects
├── repository/                       # JPA Repositories (Datenzugriff)
│   ├── UserRepository.java
│   ├── RequirementRepository.java
│   ├── TestCaseRepository.java
│   ├── TestRunRepository.java
│   └── TestRunTestCaseRepository.java
├── requirement/                      # Anforderungen
│   ├── Requirement.java              # JPA Entity
│   ├── RequirementBean.java          # JSF Managed Bean
│   ├── RequirementDetailBean.java    # JSF Managed Bean (Detailansicht)
│   ├── RequirementPriority.java      # Enum (HIGH, MEDIUM, LOW)
│   └── RequirementStatus.java        # Enum (DRAFT, ACTIVE, CLOSED)
├── testcase/                         # Testfaelle
│   ├── TestCase.java                 # JPA Entity
│   └── TestCaseBean.java             # JSF Managed Bean
├── testrun/                          # Testlaeufe
│   ├── TestRun.java                  # JPA Entity
│   ├── TestRunTestCase.java          # Join-Entity (Testfall <-> Testlauf)
│   ├── TestRunBean.java              # JSF Managed Bean (Erstellen)
│   ├── TestRunDetailBean.java        # JSF Managed Bean (Ergebnisse setzen)
│   ├── DashboardBean.java            # JSF Managed Bean (COULD #6)
│   ├── TestRunStatus.java            # Enum (PLANNED, IN_PROGRESS, COMPLETED)
│   └── TestResult.java               # Enum (NOT_EXECUTED, PASSED, FAILED, BLOCKED)
└── usermanagement/                   # Benutzerverwaltung
    ├── User.java                     # JPA Entity
    ├── UserRole.java                 # Enum (ADMIN, REQUIREMENTS_ENGINEER, TESTMANAGER, TESTER)
    ├── UserLoginBean.java            # JSF Managed Bean (Login)
    ├── UserRegistrationBean.java     # JSF Managed Bean (Registrierung)
    └── PWUtil.java                   # BCrypt Passwort-Hashing

src/main/webapp/
├── templates/layout.xhtml            # Seitenlayout mit Navigation
├── index.xhtml                       # Startseite
├── login.xhtml                       # Login-Formular
├── register.xhtml                    # Registrierungs-Formular
├── requirements.xhtml                # Anforderungsliste
├── requirement-details.xhtml         # Anforderung mit Testfaellen
├── testruns.xhtml                    # Testlauf-Uebersicht
├── testrun-details.xhtml             # Testlauf mit Ergebniseingabe
├── dashboard.xhtml                   # Dashboard (COULD #6)
└── manage/
    ├── create-requirement.xhtml      # Anforderung erstellen
    ├── create-testcase.xhtml         # Testfall erstellen
    └── create-testrun.xhtml          # Testlauf erstellen
```

## Datenmodell

```
User (users)
├── id, username, name, firstname, email, password, role
│
├──< Requirement (requirements)         1 User = Autor von N Anforderungen
│    ├── id, title, description, priority, status, createdAt
│    │
│    └──< TestCase (test_cases)          1 Anforderung = N Testfaelle
│         ├── id, title, description, expectedResult, createdAt
│         │
│         └──< TestRunTestCase           N Testfaelle in M Testlaeufen
│              (test_run_test_cases)
│              ├── id, result, comment
│              │
├──< TestRun (test_runs)                 1 User = Ersteller, 1 User = Tester
│    ├── id, name, description, status, createdAt
│    │
│    └──< TestRunTestCase                1 Testlauf = N Testfall-Zuordnungen
```

## Konfiguration

### Datenbank (persistence.xml)

- **JDBC URL:** `jdbc:h2:file:~/eventmanager/data/eventdb;AUTO_SERVER=TRUE`
- **Modus:** Embedded H2 (kein separater DB-Server noetig)
- **Schema:** `hibernate.hbm2ddl.auto = update` (automatische Schema-Aktualisierung)
- **AUTO_SERVER=TRUE:** Erlaubt parallelen Zugriff (z.B. ueber IntelliJ Database-Browser)

### IntelliJ Database-Verbindung

Um die Datenbank in IntelliJ zu inspizieren:
- URL: `jdbc:h2:file:C:/Users/[BENUTZERNAME]/eventmanager/data/eventdb;AUTO_SERVER=TRUE`
- User: `sa`
- Passwort: (leer)
- Schema: `PUBLIC` muss unter "Schemas" aktiviert werden
