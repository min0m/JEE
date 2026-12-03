package tn.esen.jee.dao;

import jakarta.persistence.EntityManager;
import tn.esen.jee.model.Company;
import java.util.List;

public class CompanyDao {
    private static final CompanyDao INSTANCE = new CompanyDao();
    private CompanyDao() {}
    public static CompanyDao getInstance() { return INSTANCE; }

    public List<Company> findAll() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT c FROM Company c ORDER BY c.id DESC", Company.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Company findById(long id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.find(Company.class, id);
        } finally {
            em.close();
        }
    }

    public Company save(Company company) {
        return JpaUtil.inTransaction(em -> em.merge(company));
    }

    public boolean delete(long id) {
        return JpaUtil.inTransaction(em -> {
            Company company = em.find(Company.class, id);
            if (company == null) {
                return false;
            }
            long internshipCount = em.createQuery(
                            "SELECT COUNT(i) FROM Internship i WHERE i.company.id = :companyId", Long.class)
                    .setParameter("companyId", id)
                    .getSingleResult();
            if (internshipCount > 0) {
                return false;
            }
            em.remove(company);
            return true;
        });
    }

    public long count() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(c) FROM Company c", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }
}
