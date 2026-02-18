package iu.piisj.eventmanager.dto;

public class TestRunDTO {
    private String name;
    private String description;
    private Long assignedTesterId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getAssignedTesterId() { return assignedTesterId; }
    public void setAssignedTesterId(Long assignedTesterId) { this.assignedTesterId = assignedTesterId; }
}
