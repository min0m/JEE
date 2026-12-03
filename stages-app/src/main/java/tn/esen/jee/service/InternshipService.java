package tn.esen.jee.service;

import jakarta.persistence.EntityManager;
import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.dao.JpaUtil;
import tn.esen.jee.model.*;
import java.time.LocalDate;
import java.util.List;

public class InternshipService {
    private static final InternshipService INSTANCE = new InternshipService();
    private InternshipService() {}
    public static InternshipService getInstance() { return INSTANCE; }

    public Internship submit(Internship internship) {
        validateRequired(internship);
        if (internship.getStartDate().isAfter(internship.getEndDate())) {
            throw new BusinessException("Start date must be before end date");
        }
        if (InternshipDao.getInstance().countOverlappingApproved(
                internship.getStudent().getId(), internship.getStartDate(), internship.getEndDate(), null) > 0) {
            throw new BusinessException("The student already has an approved internship over these dates");
        }
        internship.setStatus(InternshipStatus.PENDING);
        return InternshipDao.getInstance().save(internship);
    }

    public Internship approve(long internshipId, long academicSupervisorId, long companySupervisorId) {
        return JpaUtil.inTransaction(em -> {
            Internship internship = em.find(Internship.class, internshipId);
            if (internship == null) {
                throw new BusinessException("Internship not found");
            }
            if (internship.getStatus() != InternshipStatus.PENDING) {
                throw new BusinessException("Only a pending internship can be approved");
            }
            Supervisor academic = em.find(Supervisor.class, academicSupervisorId);
            Supervisor company = em.find(Supervisor.class, companySupervisorId);
            if (academic == null || company == null) {
                throw new BusinessException("Both supervisors must exist");
            }
            if (academic.getSupervisorType() != SupervisorType.ACADEMIC
                    || company.getSupervisorType() != SupervisorType.COMPANY) {
                throw new BusinessException("An academic and a company supervisor are required");
            }
            if (countOverlapping(em, internship) > 0) {
                throw new BusinessException("The student already has an approved internship over these dates");
            }
            internship.setAcademicSupervisor(academic);
            internship.setCompanySupervisor(company);
            internship.setStatus(InternshipStatus.APPROVED);
            return internship;
        });
    }

    public Internship reject(long internshipId) {
        return JpaUtil.inTransaction(em -> {
            Internship internship = em.find(Internship.class, internshipId);
            if (internship == null) {
                throw new BusinessException("Internship not found");
            }
            if (internship.getStatus() != InternshipStatus.PENDING) {
                throw new BusinessException("Only a pending internship can be rejected");
            }
            internship.setStatus(InternshipStatus.REJECTED);
            return internship;
        });
    }

    public List<Internship> search(String program, InternshipStatus status) {
        return InternshipDao.getInstance().searchByProgramAndStatus(program, status);
    }

    public List<Internship> search(String query, String program, InternshipStatus status) {
        return InternshipDao.getInstance().search(query, program, status);
    }

    public List<Internship> search(String query, String program, InternshipStatus status, Long studentId) {
        return InternshipDao.getInstance().search(query, program, status, studentId);
    }

    private long countOverlapping(EntityManager em, Internship internship) {
        return em.createQuery("SELECT COUNT(i) FROM Internship i WHERE i.student.id = :studentId "
                        + "AND i.status = :status AND i.startDate <= :end AND i.endDate >= :start "
                        + "AND i.id <> :currentId", Long.class)
                .setParameter("studentId", internship.getStudent().getId())
                .setParameter("status", InternshipStatus.APPROVED)
                .setParameter("start", internship.getStartDate())
                .setParameter("end", internship.getEndDate())
                .setParameter("currentId", internship.getId())
                .getSingleResult();
    }

    private void validateRequired(Internship internship) {
        if (internship.getSubject() == null || internship.getSubject().isBlank()
                || internship.getStartDate() == null || internship.getEndDate() == null
                || internship.getStudent() == null || internship.getCompany() == null) {
            throw new BusinessException("Subject, dates, student and company are required");
        }
    }
}
