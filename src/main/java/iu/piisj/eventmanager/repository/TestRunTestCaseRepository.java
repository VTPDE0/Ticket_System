package iu.piisj.eventmanager.repository;

import iu.piisj.eventmanager.PersistenceProducer;
import iu.piisj.eventmanager.testrun.TestRunTestCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

@ApplicationScoped
public class TestRunTestCaseRepository {

    private EntityManagerFactory getEmf() {
        return PersistenceProducer.getEmf();
    }

    public void save(TestRunTestCase trtc) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        em.persist(trtc);
        em.getTransaction().commit();
        em.close();
    }

    public TestRunTestCase findById(Long id) {
        EntityManager em = getEmf().createEntityManager();
        TestRunTestCase trtc = em.find(TestRunTestCase.class, id);
        if (trtc != null) {
            em.refresh(trtc);
        }
        em.close();
        return trtc;
    }

    public List<TestRunTestCase> findByTestRunId(Long testRunId) {
        EntityManager em = getEmf().createEntityManager();
        List<TestRunTestCase> list = em.createQuery(
                        "SELECT trtc FROM TestRunTestCase trtc WHERE trtc.testRun.id = :runId",
                        TestRunTestCase.class)
                .setParameter("runId", testRunId)
                .getResultList();
        em.close();
        return list;
    }

    public List<TestRunTestCase> findByTesterId(Long testerId) {
        EntityManager em = getEmf().createEntityManager();
        List<TestRunTestCase> list = em.createQuery(
                        "SELECT trtc FROM TestRunTestCase trtc WHERE trtc.testRun.assignedTester.id = :testerId",
                        TestRunTestCase.class)
                .setParameter("testerId", testerId)
                .getResultList();
        em.close();
        return list;
    }

    public TestRunTestCase update(TestRunTestCase trtc) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        TestRunTestCase merged = em.merge(trtc);
        em.getTransaction().commit();
        em.close();
        return merged;
    }
}
