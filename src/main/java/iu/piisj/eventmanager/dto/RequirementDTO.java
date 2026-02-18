package iu.piisj.eventmanager.dto;

import iu.piisj.eventmanager.requirement.RequirementPriority;
import iu.piisj.eventmanager.requirement.RequirementStatus;

public class RequirementDTO {
    private String title;
    private String description;
    private RequirementPriority priority = RequirementPriority.MEDIUM;
    private RequirementStatus status = RequirementStatus.DRAFT;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public RequirementPriority getPriority() { return priority; }
    public void setPriority(RequirementPriority priority) { this.priority = priority; }

    public RequirementStatus getStatus() { return status; }
    public void setStatus(RequirementStatus status) { this.status = status; }
}
