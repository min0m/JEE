package tn.esen.stats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esen.stats.model.CompanyRecord;
import tn.esen.stats.model.StudentRecord;

public interface StudentRepository extends JpaRepository<StudentRecord, Long> {}
