package tn.esen.stats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esen.stats.model.InternshipRecord;

import java.util.List;

public interface InternshipRepository extends JpaRepository<InternshipRecord, Long> {
    @Query("SELECT i.status, COUNT(i) FROM InternshipRecord i GROUP BY i.status ORDER BY i.status")
    List<Object[]> countByStatus();

    @Query("SELECT s.program, COUNT(i) FROM InternshipRecord i JOIN i.student s GROUP BY s.program ORDER BY COUNT(i) DESC")
    List<Object[]> countByProgram();

    @Query("SELECT s.program, COUNT(i) FROM InternshipRecord i JOIN i.student s WHERE i.status = :status GROUP BY s.program ORDER BY COUNT(i) DESC")
    List<Object[]> countByProgramAndStatus(InternshipRecord.Status status);

    @Query("SELECT c.name, COUNT(i) FROM InternshipRecord i JOIN i.company c GROUP BY c.name ORDER BY COUNT(i) DESC")
    List<Object[]> countByCompany();

    long countByStatus(InternshipRecord.Status status);
}
