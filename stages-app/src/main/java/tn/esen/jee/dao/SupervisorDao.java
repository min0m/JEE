package tn.esen.jee.dao;

import jakarta.persistence.EntityManager;
import tn.esen.jee.model.Supervisor;
import tn.esen.jee.model.SupervisorType;
import java.util.List;

public class SupervisorDao {
    private static final SupervisorDao INSTANCE = new SupervisorDao();
    private SupervisorDao() {}
    public static SupervisorDao getInstance() { return INSTANCE; }

    public List<Supervisor> findAll() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Supervisor s ORDER BY s.lastName, s.firstName", Supervisor.class).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Supervisor> findByType(SupervisorType type) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Supervisor s WHERE s.supervisorType = :type ORDER BY s.lastName", Supervisor.class)
                    .setParameter("type", type).getResultList();
        } finally {
            em.close();
        }
    }

    public Supervisor findById(long id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.find(Supervisor.class, id);
        } finally {
            em.close();
        }
    }

    public Supervisor save(Supervisor supervisor) {
        return JpaUtil.inTransaction(em -> em.merge(supervisor));
    }
}
