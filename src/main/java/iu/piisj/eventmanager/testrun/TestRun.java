package iu.piisj.eventmanager.testrun;

import iu.piisj.eventmanager.usermanagement.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "test_runs")
public class TestRun {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestRunStatus status = TestRunStatus.PLANNED;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(optional = false)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @ManyToOne(optional = false)
    @JoinColumn(name = "assigned_tester_user_id")
    private User assignedTester;

    @OneToMany(mappedBy = "testRun", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<TestRunTestCase> testRunTestCases = new ArrayList<>();

    protected TestRun() {}

    public TestRun(String name, String description) {
        this.name = name;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public TestRunStatus getStatus() { return status; }
    public void setStatus(TestRunStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public User getAssignedTester() { return assignedTester; }
    public void setAssignedTester(User assignedTester) { this.assignedTester = assignedTester; }

    public List<TestRunTestCase> getTestRunTestCases() { return testRunTestCases; }
    public void setTestRunTestCases(List<TestRunTestCase> testRunTestCases) { this.testRunTestCases = testRunTestCases; }

    /**
     * Count how many test cases have been executed (result != NOT_EXECUTED).
     */
    public long getExecutedCount() {
        return testRunTestCases.stream()
                .filter(trtc -> trtc.getResult() != TestResult.NOT_EXECUTED)
                .count();
    }

    /**
     * Count how many test cases passed.
     */
    public long getPassedCount() {
        return testRunTestCases.stream()
                .filter(trtc -> trtc.getResult() == TestResult.PASSED)
                .count();
    }

    /**
     * Count how many test cases failed.
     */
    public long getFailedCount() {
        return testRunTestCases.stream()
                .filter(trtc -> trtc.getResult() == TestResult.FAILED)
                .count();
    }

    /**
     * Get total number of test cases in this run.
     */
    public int getTotalCount() {
        return testRunTestCases.size();
    }
}
