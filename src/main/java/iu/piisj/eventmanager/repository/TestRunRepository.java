package iu.piisj.eventmanager.repository;

import iu.piisj.eventmanager.PersistenceProducer;
import iu.piisj.eventmanager.testrun.TestRun;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

@ApplicationScoped
public class TestRunRepository {

    private EntityManagerFactory getEmf() {
        return PersistenceProducer.getEmf();
    }

    public void save(TestRun testRun) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        em.persist(testRun);
        em.getTransaction().commit();
        em.close();
    }

    public TestRun findById(Long id) {
        EntityManager em = getEmf().createEntityManager();
        TestRun tr = em.find(TestRun.class, id);
        if (tr != null) {
            em.refresh(tr);
        }
        em.close();
        return tr;
    }

    public List<TestRun> findAll() {
        EntityManager em = getEmf().createEntityManager();
        List<TestRun> list = em.createQuery("SELECT tr FROM TestRun tr ORDER BY tr.createdAt DESC", TestRun.class)
                .getResultList();
        em.close();
        return list;
    }

    public List<TestRun> findByTesterId(Long testerId) {
        EntityManager em = getEmf().createEntityManager();
        List<TestRun> list = em.createQuery(
                        "SELECT tr FROM TestRun tr WHERE tr.assignedTester.id = :testerId ORDER BY tr.createdAt DESC",
                        TestRun.class)
                .setParameter("testerId", testerId)
                .getResultList();
        em.close();
        return list;
    }

    public TestRun update(TestRun testRun) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        TestRun merged = em.merge(testRun);
        em.getTransaction().commit();
        em.close();
        return merged;
    }
}
