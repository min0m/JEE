package tn.esen.stats.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esen.stats.model.CompanyRecord;

public interface CompanyRepository extends JpaRepository<CompanyRecord, Long> {}
