package iu.piisj.eventmanager.testrun;

import iu.piisj.eventmanager.testcase.TestCase;
import jakarta.persistence.*;

@Entity
@Table(name = "test_run_test_cases", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"test_run_id", "test_case_id"})
})
public class TestRunTestCase {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "test_run_id", nullable = false)
    private TestRun testRun;

    @ManyToOne(optional = false)
    @JoinColumn(name = "test_case_id", nullable = false)
    private TestCase testCase;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestResult result = TestResult.NOT_EXECUTED;

    @Column(length = 2000)
    private String comment;

    protected TestRunTestCase() {}

    public TestRunTestCase(TestRun testRun, TestCase testCase) {
        this.testRun = testRun;
        this.testCase = testCase;
        this.result = TestResult.NOT_EXECUTED;
    }

    // Getters and Setters
    public Long getId() { return id; }

    public TestRun getTestRun() { return testRun; }
    public void setTestRun(TestRun testRun) { this.testRun = testRun; }

    public TestCase getTestCase() { return testCase; }
    public void setTestCase(TestCase testCase) { this.testCase = testCase; }

    public TestResult getResult() { return result; }
    public void setResult(TestResult result) { this.result = result; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
