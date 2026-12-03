package tn.esen.jee.dao;

import jakarta.persistence.EntityManager;
import tn.esen.jee.model.Student;
import java.util.List;

public class StudentDao {
    private static final StudentDao INSTANCE = new StudentDao();
    private StudentDao() {}
    public static StudentDao getInstance() { return INSTANCE; }

    public List<Student> findAll() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT s FROM Student s ORDER BY s.id DESC", Student.class).getResultList();
        } finally {
            em.close();
        }
    }

    public Student findById(long id) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.find(Student.class, id);
        } finally {
            em.close();
        }
    }

    public Student save(Student student) {
        return JpaUtil.inTransaction(em -> em.merge(student));
    }

    public boolean delete(long id) {
        return JpaUtil.inTransaction(em -> {
            Student student = em.find(Student.class, id);
            if (student == null) {
                return false;
            }
            long internshipCount = em.createQuery(
                            "SELECT COUNT(i) FROM Internship i WHERE i.student.id = :studentId", Long.class)
                    .setParameter("studentId", id)
                    .getSingleResult();
            long accountCount = em.createQuery(
                            "SELECT COUNT(u) FROM AppUser u WHERE u.student.id = :studentId", Long.class)
                    .setParameter("studentId", id)
                    .getSingleResult();
            if (internshipCount > 0 || accountCount > 0) {
                return false;
            }
            em.remove(student);
            return true;
        });
    }

    public long count() {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT COUNT(s) FROM Student s", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }
}
