package iu.piisj.eventmanager.testcase;

import iu.piisj.eventmanager.dto.TestCaseDTO;
import iu.piisj.eventmanager.repository.RequirementRepository;
import iu.piisj.eventmanager.repository.TestCaseRepository;
import iu.piisj.eventmanager.requirement.Requirement;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

@Named
@ViewScoped
public class TestCaseBean implements Serializable {

    @Inject
    private TestCaseRepository testCaseRepository;

    @Inject
    private RequirementRepository requirementRepository;

    private Long requirementId;
    private Requirement requirement;
    private TestCaseDTO newTestCase = new TestCaseDTO();

    public void loadRequirement() {
        if (requirementId != null) {
            requirement = requirementRepository.findById(requirementId);
        }
    }

    /**
     * Create a new test case for the loaded requirement.
     * Only TESTMANAGER and ADMIN can do this.
     */
    public String createTestCase() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");

        if (user == null || !user.canManageTests()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Keine Berechtigung.", null));
            return null;
        }

        if (requirement == null) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Anforderung nicht gefunden.", null));
            return null;
        }

        if (newTestCase.getTitle() == null || newTestCase.getTitle().isBlank()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Titel ist erforderlich.", null));
            return null;
        }

        TestCase tc = new TestCase(
                newTestCase.getTitle(),
                newTestCase.getDescription(),
                newTestCase.getExpectedResult()
        );
        tc.setRequirement(requirement);
        tc.setAuthor(user);

        testCaseRepository.save(tc);
        return "/requirement-details.xhtml?faces-redirect=true&requirementId=" + requirementId;
    }

    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }

    public Requirement getRequirement() { return requirement; }

    public TestCaseDTO getNewTestCase() { return newTestCase; }
    public void setNewTestCase(TestCaseDTO newTestCase) { this.newTestCase = newTestCase; }
}
