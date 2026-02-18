package iu.piisj.eventmanager.testcase;

import iu.piisj.eventmanager.requirement.Requirement;
import iu.piisj.eventmanager.testrun.TestRunTestCase;
import iu.piisj.eventmanager.usermanagement.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "test_cases")
public class TestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String expectedResult;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "requirement_id")
    private Requirement requirement;

    @ManyToOne(optional = false)
    @JoinColumn(name = "author_user_id")
    private User author;

    @OneToMany(mappedBy = "testCase", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestRunTestCase> testRunAssignments = new ArrayList<>();

    protected TestCase() {}

    public TestCase(String title, String description, String expectedResult) {
        this.title = title;
        this.description = description;
        this.expectedResult = expectedResult;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExpectedResult() { return expectedResult; }
    public void setExpectedResult(String expectedResult) { this.expectedResult = expectedResult; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Requirement getRequirement() { return requirement; }
    public void setRequirement(Requirement requirement) { this.requirement = requirement; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public List<TestRunTestCase> getTestRunAssignments() { return testRunAssignments; }
    public void setTestRunAssignments(List<TestRunTestCase> testRunAssignments) { this.testRunAssignments = testRunAssignments; }
}
