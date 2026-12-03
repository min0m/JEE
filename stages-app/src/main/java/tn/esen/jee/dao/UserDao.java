package tn.esen.jee.dao;

import jakarta.persistence.EntityManager;
import tn.esen.jee.model.AppUser;
import java.util.List;

public class UserDao {
    private static final UserDao INSTANCE = new UserDao();
    private UserDao() {}
    public static UserDao getInstance() { return INSTANCE; }

    public AppUser findByLogin(String login) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM AppUser u WHERE u.login = :login", AppUser.class)
                    .setParameter("login", login)
                    .getResultStream().findFirst().orElse(null);
        } finally {
            em.close();
        }
    }

    public List<AppUser> findAll() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT u FROM AppUser u ORDER BY u.id", AppUser.class).getResultList();
        } finally {
            em.close();
        }
    }

    public AppUser save(AppUser user) {
        return JpaUtil.inTransaction(em -> em.merge(user));
    }

    public long count() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(u) FROM AppUser u", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }
}
