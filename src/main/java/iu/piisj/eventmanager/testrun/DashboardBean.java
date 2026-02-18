package iu.piisj.eventmanager.testrun;

import iu.piisj.eventmanager.repository.TestRunRepository;
import iu.piisj.eventmanager.repository.TestRunTestCaseRepository;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.annotation.PostConstruct;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.List;

/**
 * COULD #6: Dashboard for Testmanager - overview of all test run statuses.
 */
@Named
@ViewScoped
public class DashboardBean implements Serializable {

    @Inject
    private TestRunRepository testRunRepository;

    @Inject
    private TestRunTestCaseRepository testRunTestCaseRepository;

    private List<TestRun> allTestRuns;
    private List<TestRunTestCase> myTestCases;

    @PostConstruct
    public void init() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");
        if (user != null) {
            allTestRuns = testRunRepository.findAll();
            myTestCases = testRunTestCaseRepository.findByTesterId(user.getId());
        }
    }

    public long getTotalTestRuns() {
        return allTestRuns != null ? allTestRuns.size() : 0;
    }

    public long getPlannedCount() {
        return allTestRuns != null ? allTestRuns.stream()
                .filter(tr -> tr.getStatus() == TestRunStatus.PLANNED).count() : 0;
    }

    public long getInProgressCount() {
        return allTestRuns != null ? allTestRuns.stream()
                .filter(tr -> tr.getStatus() == TestRunStatus.IN_PROGRESS).count() : 0;
    }

    public long getCompletedCount() {
        return allTestRuns != null ? allTestRuns.stream()
                .filter(tr -> tr.getStatus() == TestRunStatus.COMPLETED).count() : 0;
    }

    public List<TestRun> getAllTestRuns() { return allTestRuns; }

    public List<TestRunTestCase> getMyTestCases() { return myTestCases; }
}
