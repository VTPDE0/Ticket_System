package iu.piisj.eventmanager;

import iu.piisj.eventmanager.requirement.Requirement;
import iu.piisj.eventmanager.requirement.RequirementPriority;
import iu.piisj.eventmanager.requirement.RequirementStatus;
import iu.piisj.eventmanager.testcase.TestCase;
import iu.piisj.eventmanager.testrun.TestRun;
import iu.piisj.eventmanager.testrun.TestRunTestCase;
import iu.piisj.eventmanager.usermanagement.PWUtil;
import iu.piisj.eventmanager.usermanagement.User;
import iu.piisj.eventmanager.usermanagement.UserRole;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Initialized;
import jakarta.enterprise.event.Observes;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;

/**
 * Initializes demo data on application startup.
 * Uses the shared EntityManagerFactory from PersistenceProducer.
 */
@ApplicationScoped
public class DataInitializer {

    public void init(@Observes @Initialized(ApplicationScoped.class) Object init) {
        EntityManagerFactory emf = PersistenceProducer.getEmf();
        EntityManager em = emf.createEntityManager();

        try {
            // Check if data already exists
            try {
                em.createQuery("SELECT u FROM User u WHERE u.username = 'admin'", User.class)
                        .getSingleResult();
                // Admin exists, skip init
                em.close();
                return;
            } catch (NoResultException e) {
                // No admin found, proceed with init
            }

            em.getTransaction().begin();

            String hashedPw = PWUtil.hashPassword("passwort1");

            // Create users
            User admin = new User("admin", "Admin", "System", "admin@test.de",
                    "Berlin", "Berlin", hashedPw, UserRole.ADMIN);
            em.persist(admin);

            User reqEngineer = new User("reqeng", "Mueller", "Anna", "anna@test.de",
                    "Muenchen", "Bayern", hashedPw, UserRole.REQUIREMENTS_ENGINEER);
            em.persist(reqEngineer);

            User testmanager = new User("testmgr", "Schmidt", "Max", "max@test.de",
                    "Hamburg", "Hamburg", hashedPw, UserRole.TESTMANAGER);
            em.persist(testmanager);

            User tester1 = new User("tester1", "Weber", "Lisa", "lisa@test.de",
                    "Koeln", "NRW", hashedPw, UserRole.TESTER);
            em.persist(tester1);

            User tester2 = new User("tester2", "Fischer", "Tom", "tom@test.de",
                    "Frankfurt", "Hessen", hashedPw, UserRole.TESTER);
            em.persist(tester2);

            // Flush to get IDs assigned and make users visible for FK references
            em.flush();

            // Create requirements
            Requirement req1 = new Requirement("Login-Funktion",
                    "Benutzer soll sich mit Benutzername und Passwort einloggen koennen.",
                    RequirementPriority.HIGH, RequirementStatus.ACTIVE);
            req1.setAuthor(reqEngineer);
            em.persist(req1);

            Requirement req2 = new Requirement("Benutzerregistrierung",
                    "Neue Benutzer sollen sich selbst registrieren koennen.",
                    RequirementPriority.HIGH, RequirementStatus.ACTIVE);
            req2.setAuthor(reqEngineer);
            em.persist(req2);

            Requirement req3 = new Requirement("Passwort zuruecksetzen",
                    "Benutzer soll sein Passwort per E-Mail zuruecksetzen koennen.",
                    RequirementPriority.MEDIUM, RequirementStatus.DRAFT);
            req3.setAuthor(reqEngineer);
            em.persist(req3);

            em.flush();

            // Create test cases for requirement 1
            TestCase tc1 = new TestCase("Login mit gueltigem Account",
                    "Benutzer gibt korrekten Benutzernamen und Passwort ein.",
                    "Benutzer wird zur Startseite weitergeleitet.");
            tc1.setRequirement(req1);
            tc1.setAuthor(testmanager);
            em.persist(tc1);

            TestCase tc2 = new TestCase("Login mit falschem Passwort",
                    "Benutzer gibt korrekten Benutzernamen aber falsches Passwort ein.",
                    "Fehlermeldung wird angezeigt, kein Login.");
            tc2.setRequirement(req1);
            tc2.setAuthor(testmanager);
            em.persist(tc2);

            TestCase tc3 = new TestCase("Login mit leerem Feld",
                    "Benutzer laesst Benutzername oder Passwort leer.",
                    "Validierungsfehler wird angezeigt.");
            tc3.setRequirement(req1);
            tc3.setAuthor(testmanager);
            em.persist(tc3);

            // Create test cases for requirement 2
            TestCase tc4 = new TestCase("Registrierung mit allen Pflichtfeldern",
                    "Benutzer fuellt alle Felder korrekt aus.",
                    "Account wird erstellt, Weiterleitung zum Login.");
            tc4.setRequirement(req2);
            tc4.setAuthor(testmanager);
            em.persist(tc4);

            TestCase tc5 = new TestCase("Registrierung mit bestehender E-Mail",
                    "Benutzer versucht sich mit bereits registrierter E-Mail zu registrieren.",
                    "Fehlermeldung: E-Mail bereits vergeben.");
            tc5.setRequirement(req2);
            tc5.setAuthor(testmanager);
            em.persist(tc5);

            em.flush();

            // Create test runs
            TestRun run1 = new TestRun("Sprint 1 - Login Tests", "Erster Testlauf fuer Login-Funktion");
            run1.setCreatedBy(testmanager);
            run1.setAssignedTester(tester1);
            em.persist(run1);

            TestRun run2 = new TestRun("Sprint 1 - Registrierung Tests", "Testlauf fuer Registrierungsfunktion");
            run2.setCreatedBy(testmanager);
            run2.setAssignedTester(tester2);
            em.persist(run2);

            em.flush();

            // Assign test cases to test runs
            em.persist(new TestRunTestCase(run1, tc1));
            em.persist(new TestRunTestCase(run1, tc2));
            em.persist(new TestRunTestCase(run1, tc3));

            em.persist(new TestRunTestCase(run2, tc4));
            em.persist(new TestRunTestCase(run2, tc5));

            em.getTransaction().commit();
            System.out.println("=== DataInitializer: Demo data created successfully! ===");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            System.err.println("=== DataInitializer ERROR: " + e.getMessage() + " ===");
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
}
