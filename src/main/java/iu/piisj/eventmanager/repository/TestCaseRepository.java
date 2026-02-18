package iu.piisj.eventmanager.repository;

import iu.piisj.eventmanager.PersistenceProducer;
import iu.piisj.eventmanager.testcase.TestCase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

@ApplicationScoped
public class TestCaseRepository {

    private EntityManagerFactory getEmf() {
        return PersistenceProducer.getEmf();
    }

    public void save(TestCase testCase) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        em.persist(testCase);
        em.getTransaction().commit();
        em.close();
    }

    public TestCase findById(Long id) {
        EntityManager em = getEmf().createEntityManager();
        TestCase tc = em.find(TestCase.class, id);
        if (tc != null) {
            em.refresh(tc);
        }
        em.close();
        return tc;
    }

    public List<TestCase> findByRequirementId(Long requirementId) {
        EntityManager em = getEmf().createEntityManager();
        List<TestCase> list = em.createQuery(
                        "SELECT tc FROM TestCase tc WHERE tc.requirement.id = :reqId ORDER BY tc.createdAt DESC",
                        TestCase.class)
                .setParameter("reqId", requirementId)
                .getResultList();
        em.close();
        return list;
    }

    public List<TestCase> findAll() {
        EntityManager em = getEmf().createEntityManager();
        List<TestCase> list = em.createQuery("SELECT tc FROM TestCase tc ORDER BY tc.createdAt DESC", TestCase.class)
                .getResultList();
        em.close();
        return list;
    }
}
