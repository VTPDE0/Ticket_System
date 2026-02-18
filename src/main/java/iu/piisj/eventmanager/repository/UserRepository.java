package iu.piisj.eventmanager.repository;

import iu.piisj.eventmanager.PersistenceProducer;
import iu.piisj.eventmanager.usermanagement.User;
import iu.piisj.eventmanager.usermanagement.UserRole;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.NoResultException;

import java.util.List;

@ApplicationScoped
public class UserRepository {

    private EntityManagerFactory getEmf() {
        return PersistenceProducer.getEmf();
    }

    public void save(User user){
        EntityManager em = getEmf().createEntityManager();
        em.getTransaction().begin();
        em.persist(user);
        em.getTransaction().commit();
        em.close();
    }

    public boolean emailExists(String email){
        EntityManager em = getEmf().createEntityManager();
        Long count = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.email = :email",
                Long.class
        ).setParameter("email", email).getSingleResult();
        em.close();
        return count > 0;
    }

    public User findByUsername(String username){
        EntityManager em = getEmf().createEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.username = :username",
                    User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }

    public User findById(Long id) {
        EntityManager em = getEmf().createEntityManager();
        User user = em.find(User.class, id);
        em.close();
        return user;
    }

    /**
     * Find all users with the TESTER role.
     */
    public List<User> findAllTesters() {
        EntityManager em = getEmf().createEntityManager();
        List<User> list = em.createQuery("SELECT u FROM User u WHERE u.role = :role ORDER BY u.name",
                        User.class)
                .setParameter("role", UserRole.TESTER)
                .getResultList();
        em.close();
        return list;
    }

    /**
     * Find all users.
     */
    public List<User> findAll() {
        EntityManager em = getEmf().createEntityManager();
        List<User> list = em.createQuery("SELECT u FROM User u ORDER BY u.name", User.class)
                .getResultList();
        em.close();
        return list;
    }
}
