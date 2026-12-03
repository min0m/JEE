package tn.esen.jee.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public final class JpaUtil {
    private static final String UNIT = "esenPU";
    private static EntityManagerFactory factory;

    private JpaUtil() {
    }

    public static synchronized void start() {
        if (factory == null || !factory.isOpen()) {
            factory = Persistence.createEntityManagerFactory(UNIT, overrides());
        }
    }

    public static synchronized EntityManager createEntityManager() {
        start();
        return factory.createEntityManager();
    }

    public static synchronized void stop() {
        if (factory != null && factory.isOpen()) {
            factory.close();
        }
        factory = null;
    }

    public static <T> T inTransaction(Function<EntityManager, T> work) {
        EntityManager em = createEntityManager();
        var tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    private static Map<String, Object> overrides() {
        Map<String, Object> props = new HashMap<>();
        override(props, "jakarta.persistence.jdbc.url", "DB_URL", "stage.db.url");
        override(props, "jakarta.persistence.jdbc.user", "DB_USER", "stage.db.user");
        override(props, "jakarta.persistence.jdbc.password", "DB_PASSWORD", "stage.db.password");
        override(props, "jakarta.persistence.jdbc.driver", "DB_DRIVER", "stage.db.driver");
        override(props, "hibernate.dialect", "DB_DIALECT", "stage.db.dialect");
        override(props, "hibernate.hbm2ddl.auto", "DB_DDL", "stage.db.ddl");
        return props;
    }

    private static void override(Map<String, Object> props, String key, String envVar, String systemKey) {
        String value = System.getenv(envVar);
        if (value == null || value.isBlank()) {
            value = System.getProperty(systemKey);
        }
        if (value != null && !value.isBlank()) {
            props.put(key, value);
        }
    }
}
