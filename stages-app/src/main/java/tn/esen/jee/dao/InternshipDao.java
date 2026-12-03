package tn.esen.jee.dao;

import jakarta.persistence.EntityManager;
import tn.esen.jee.model.Internship;
import tn.esen.jee.model.InternshipStatus;
import java.time.LocalDate;
import java.util.List;

public class InternshipDao {
    private static final InternshipDao INSTANCE = new InternshipDao();
    private InternshipDao() {}
    public static InternshipDao getInstance() { return INSTANCE; }

    public List<Internship> findAll() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT i FROM Internship i ORDER BY i.id DESC", Internship.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Internship findById(long id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.find(Internship.class, id);
        } finally {
            em.close();
        }
    }

    public Internship save(Internship internship) {
        return JpaUtil.inTransaction(em -> em.merge(internship));
    }

    public List<Internship> searchByProgramAndStatus(String program, InternshipStatus status) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT i FROM Internship i JOIN i.student s "
                            + "WHERE s.program = :program AND i.status = :status ORDER BY i.startDate DESC", Internship.class)
                    .setParameter("program", program)
                    .setParameter("status", status)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Internship> search(String query, String program, InternshipStatus status) {
        return search(query, program, status, null);
    }

    public List<Internship> search(String query, String program, InternshipStatus status, Long studentId) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            String searchTerm = query == null || query.isBlank() ? null : "%" + query.trim().toLowerCase() + "%";
            String programTerm = program == null || program.isBlank() ? null : "%" + program.trim().toLowerCase() + "%";
            return em.createQuery("SELECT i FROM Internship i JOIN i.student s JOIN i.company c "
                            + "WHERE (:program IS NULL OR LOWER(s.program) LIKE :program) "
                            + "AND (:status IS NULL OR i.status = :status) "
                            + "AND (:studentId IS NULL OR s.id = :studentId) "
                            + "AND (:query IS NULL OR LOWER(i.subject) LIKE :query "
                            + "OR LOWER(s.firstName) LIKE :query OR LOWER(s.lastName) LIKE :query "
                            + "OR LOWER(c.name) LIKE :query) ORDER BY i.id DESC", Internship.class)
                    .setParameter("program", programTerm)
                    .setParameter("status", status)
                    .setParameter("studentId", studentId)
                    .setParameter("query", searchTerm)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Internship> findByStudentId(long studentId) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT i FROM Internship i WHERE i.student.id = :studentId ORDER BY i.id DESC",
                            Internship.class)
                    .setParameter("studentId", studentId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public long countOverlappingApproved(long studentId, LocalDate start, LocalDate end, Long excludedId) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(i) FROM Internship i WHERE i.student.id = :studentId "
                            + "AND i.status = :status AND i.startDate <= :end AND i.endDate >= :start "
                            + "AND (:excludedId IS NULL OR i.id <> :excludedId)", Long.class)
                    .setParameter("studentId", studentId)
                    .setParameter("status", InternshipStatus.APPROVED)
                    .setParameter("start", start)
                    .setParameter("end", end)
                    .setParameter("excludedId", excludedId)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public void delete(long id) {
        JpaUtil.inTransaction(em -> {
            Internship internship = em.find(Internship.class, id);
            if (internship != null) {
                em.remove(internship);
            }
            return null;
        });
    }

    public long count() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(i) FROM Internship i", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }
}
