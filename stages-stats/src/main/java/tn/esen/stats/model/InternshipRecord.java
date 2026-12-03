package tn.esen.stats.model;

import jakarta.persistence.*;

@Entity
@Table(name = "internships")
public class InternshipRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentRecord student;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id")
    private CompanyRecord company;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public StudentRecord getStudent() { return student; }
    public void setStudent(StudentRecord student) { this.student = student; }
    public CompanyRecord getCompany() { return company; }
    public void setCompany(CompanyRecord company) { this.company = company; }

    public enum Status { PENDING, APPROVED, REJECTED, COMPLETED }
}
