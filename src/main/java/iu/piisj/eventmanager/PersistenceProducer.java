package iu.piisj.eventmanager;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Singleton holder for the shared EntityManagerFactory.
 * All repositories and the DataInitializer use this single instance
 * to avoid create-drop issues with multiple EMF instances.
 */
public class PersistenceProducer {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("eventmanagerPU");

    public static EntityManagerFactory getEmf() {
        return emf;
    }
}
