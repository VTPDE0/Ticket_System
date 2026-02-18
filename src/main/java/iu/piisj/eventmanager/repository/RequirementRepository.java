package iu.piisj.eventmanager.repository;

import iu.piisj.eventmanager.PersistenceProducer;
import iu.piisj.eventmanager.requirement.Requirement;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

@ApplicationScoped
public class RequirementRepository {

    private EntityManagerFactory getEmf() {
        return PersistenceProducer.getEmf();
    }

    public void save(Requirement requirement) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        em.persist(requirement);
        em.getTransaction().commit();
        em.close();
    }

    public Requirement findById(Long id) {
        EntityManager em = getEmf().createEntityManager();
        Requirement r = em.find(Requirement.class, id);
        if (r != null) {
            em.refresh(r);
        }
        em.close();
        return r;
    }

    public List<Requirement> findAll() {
        EntityManager em = getEmf().createEntityManager();
        List<Requirement> list = em.createQuery("SELECT r FROM Requirement r ORDER BY r.createdAt DESC", Requirement.class)
                .getResultList();
        em.close();
        return list;
    }

    public Requirement update(Requirement requirement) {
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        Requirement merged = em.merge(requirement);
        em.getTransaction().commit();
        em.close();
        return merged;
    }
}
