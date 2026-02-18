package iu.piisj.eventmanager.testrun;

import iu.piisj.eventmanager.PersistenceProducer;
import iu.piisj.eventmanager.repository.TestRunRepository;
import iu.piisj.eventmanager.repository.TestRunTestCaseRepository;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.persistence.EntityManager;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class TestRunDetailBean implements Serializable {

    @Inject
    private TestRunRepository testRunRepository;

    @Inject
    private TestRunTestCaseRepository testRunTestCaseRepository;

    private Long testRunId;
    private TestRun testRun;
    private List<TestRunTestCase> testRunTestCases;

    // Parallel lists to hold form values (serializable)
    // results stored as String because JSF sends dropdown values as Strings
    private List<Long> trtcIds = new ArrayList<>();
    private List<String> results = new ArrayList<>();
    private List<String> comments = new ArrayList<>();

    public void loadTestRun() {
        if (testRunId != null) {
            testRun = testRunRepository.findById(testRunId);
            if (testRun != null) {
                testRunTestCases = testRunTestCaseRepository.findByTestRunId(testRunId);
                // Initialize parallel lists from DB data
                trtcIds.clear();
                results.clear();
                comments.clear();
                for (TestRunTestCase trtc : testRunTestCases) {
                    trtcIds.add(trtc.getId());
                    results.add(trtc.getResult().name());
                    comments.add(trtc.getComment() != null ? trtc.getComment() : "");
                }
            }
        }
    }

    /**
     * Check if current user is the assigned tester for this run.
     */
    public boolean isAssignedTester() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");
        return user != null && testRun != null &&
                user.getId().equals(testRun.getAssignedTester().getId());
    }

    /**
     * Check if current user can set results (assigned tester or admin/testmanager).
     */
    public boolean canSetResults() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");
        if (user == null || testRun == null) return false;
        return user.getId().equals(testRun.getAssignedTester().getId()) ||
                user.canManageTests();
    }

    /**
     * Save all test results at once using direct JPQL updates.
     */
    public void saveAllResults() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");

        if (user == null) return;

        boolean isTester = testRun != null && user.getId().equals(testRun.getAssignedTester().getId());
        boolean isManager = user.canManageTests();

        if (!isTester && !isManager) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Keine Berechtigung.", null));
            return;
        }

        // Update each test case result directly via EntityManager
        EntityManager em = PersistenceProducer.getEmf().createEntityManager();
        try {
            em.getTransaction().begin();

            for (int i = 0; i < trtcIds.size(); i++) {
                Long id = trtcIds.get(i);
                TestResult result = TestResult.valueOf(results.get(i));
                String comment = comments.get(i);

                TestRunTestCase trtc = em.find(TestRunTestCase.class, id);
                if (trtc != null) {
                    trtc.setResult(result);
                    trtc.setComment(comment);
                }
            }

            // Update test run status
            TestRun managedRun = em.find(TestRun.class, testRunId);
            if (managedRun != null) {
                // Check results to set status
                List<TestRunTestCase> allTrtc = em.createQuery(
                        "SELECT t FROM TestRunTestCase t WHERE t.testRun.id = :runId",
                        TestRunTestCase.class)
                        .setParameter("runId", testRunId)
                        .getResultList();

                boolean allExecuted = allTrtc.stream()
                        .allMatch(t -> t.getResult() != TestResult.NOT_EXECUTED);
                boolean anyExecuted = allTrtc.stream()
                        .anyMatch(t -> t.getResult() != TestResult.NOT_EXECUTED);

                if (allExecuted) {
                    managedRun.setStatus(TestRunStatus.COMPLETED);
                } else if (anyExecuted) {
                    managedRun.setStatus(TestRunStatus.IN_PROGRESS);
                } else {
                    managedRun.setStatus(TestRunStatus.PLANNED);
                }
            }

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Fehler beim Speichern: " + e.getMessage(), null));
            return;
        } finally {
            em.close();
        }

        // Reload fresh data from DB
        loadTestRun();

        faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                "Alle Ergebnisse gespeichert.", null));
    }

    public TestResult[] getAvailableResults() {
        return TestResult.values();
    }

    public Long getTestRunId() { return testRunId; }
    public void setTestRunId(Long testRunId) { this.testRunId = testRunId; }

    public TestRun getTestRun() { return testRun; }

    public List<TestRunTestCase> getTestRunTestCases() { return testRunTestCases; }

    public List<Long> getTrtcIds() { return trtcIds; }
    public List<String> getResults() { return results; }
    public void setResults(List<String> results) { this.results = results; }
    public List<String> getComments() { return comments; }
    public void setComments(List<String> comments) { this.comments = comments; }
}
