package iu.piisj.eventmanager.requirement;

import iu.piisj.eventmanager.repository.RequirementRepository;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

@Named
@ViewScoped
public class RequirementDetailBean implements Serializable {

    @Inject
    private RequirementRepository requirementRepository;

    private Long requirementId;
    private Requirement selectedRequirement;

    public void loadRequirement() {
        if (requirementId != null) {
            selectedRequirement = requirementRepository.findById(requirementId);
        }
    }

    public boolean canManageTestCases() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");
        return user != null && user.canManageTests();
    }

    public Long getRequirementId() { return requirementId; }
    public void setRequirementId(Long requirementId) { this.requirementId = requirementId; }

    public Requirement getSelectedRequirement() { return selectedRequirement; }
    public void setSelectedRequirement(Requirement selectedRequirement) { this.selectedRequirement = selectedRequirement; }
}
