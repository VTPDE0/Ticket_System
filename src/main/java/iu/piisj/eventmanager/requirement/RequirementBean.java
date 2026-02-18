package iu.piisj.eventmanager.requirement;

import iu.piisj.eventmanager.dto.RequirementDTO;
import iu.piisj.eventmanager.repository.RequirementRepository;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;

@Named
@RequestScoped
public class RequirementBean {

    @Inject
    private RequirementRepository requirementRepository;

    private RequirementDTO newRequirement = new RequirementDTO();

    /**
     * Save a new requirement. Only RE and ADMIN can do this.
     */
    public String saveRequirement() {
        FacesContext faces = FacesContext.getCurrentInstance();
        User user = (User) faces.getExternalContext().getSessionMap().get("user");

        if (user == null || !user.canCreateRequirements()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Keine Berechtigung zum Erstellen von Anforderungen.", null));
            return null;
        }

        if (newRequirement.getTitle() == null || newRequirement.getTitle().isBlank()) {
            faces.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Titel ist erforderlich.", null));
            return null;
        }

        Requirement req = new Requirement(
                newRequirement.getTitle(),
                newRequirement.getDescription(),
                newRequirement.getPriority(),
                newRequirement.getStatus()
        );
        req.setAuthor(user);

        requirementRepository.save(req);
        return "/requirements.xhtml?faces-redirect=true";
    }

    public List<Requirement> getAllRequirements() {
        return requirementRepository.findAll();
    }

    public RequirementPriority[] getAvailablePriorities() {
        return RequirementPriority.values();
    }

    public RequirementStatus[] getAvailableStatuses() {
        return RequirementStatus.values();
    }

    public RequirementDTO getNewRequirement() { return newRequirement; }
    public void setNewRequirement(RequirementDTO newRequirement) { this.newRequirement = newRequirement; }
}
