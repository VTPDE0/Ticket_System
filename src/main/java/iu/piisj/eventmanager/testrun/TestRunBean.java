package iu.piisj.eventmanager.testrun;

import iu.piisj.eventmanager.dto.TestRunDTO;
import iu.piisj.eventmanager.repository.TestCaseRepository;
import iu.piisj.eventmanager.repository.TestRunRepository;
import iu.piisj.eventmanager.repository.TestRunTestCaseRepository;
import iu.piisj.eventmanager.repository.UserRepository;
import iu.piisj.eventmanager.testcase.TestCase;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Named
@ViewScoped
public class TestRunBean implements Serializable {

    @Inject
    private TestRunRepository testRunRepository;

    @Inject
    private TestCaseRepository testCaseRepository;

    @Inject
    private TestRunTestCaseRepository testRunTestCaseRepository;

    @Inject
    private UserRepository userRepository;

    private TestRunDTO newTestRun = new TestRunDTO();
    private List<Long> selectedTestCaseIds = new ArrayList<>();

    /**
     * Create a new test run with selected test cases and assigned tester.
     * Only TESTMANAGER and ADMIN can do this.
     */
    public String createTestRun() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");

        if (user == null || !user.canManageTests()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Keine Berechtigung.", null));
            return null;
        }

        if (newTestRun.getName() == null || newTestRun.getName().isBlank()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Name ist erforderlich.", null));
            return null;
        }

        if (newTestRun.getAssignedTesterId() == null) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Bitte einen Tester zuweisen.", null));
            return null;
        }

        if (selectedTestCaseIds == null || selectedTestCaseIds.isEmpty()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Bitte mindestens einen Testfall auswaehlen.", null));
            return null;
        }

        User tester = userRepository.findById(newTestRun.getAssignedTesterId());
        if (tester == null) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Tester nicht gefunden.", null));
            return null;
        }

        TestRun testRun = new TestRun(newTestRun.getName(), newTestRun.getDescription());
        testRun.setCreatedBy(user);
        testRun.setAssignedTester(tester);
        testRunRepository.save(testRun);

        // Add selected test cases to the test run
        for (Long tcId : selectedTestCaseIds) {
            TestCase tc = testCaseRepository.findById(tcId);
            if (tc != null) {
                TestRunTestCase trtc = new TestRunTestCase(testRun, tc);
                testRunTestCaseRepository.save(trtc);
            }
        }

        return "/testruns.xhtml?faces-redirect=true";
    }

    public List<TestRun> getAllTestRuns() {
        return testRunRepository.findAll();
    }

    public List<TestCase> getAllTestCases() {
        return testCaseRepository.findAll();
    }

    public List<User> getAllTesters() {
        return userRepository.findAllTesters();
    }

    public TestRunDTO getNewTestRun() { return newTestRun; }
    public void setNewTestRun(TestRunDTO newTestRun) { this.newTestRun = newTestRun; }

    public List<Long> getSelectedTestCaseIds() { return selectedTestCaseIds; }
    public void setSelectedTestCaseIds(List<Long> selectedTestCaseIds) { this.selectedTestCaseIds = selectedTestCaseIds; }
}
