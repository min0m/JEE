package tn.esen.jee.rest;

import tn.esen.jee.model.Internship;

import java.math.BigDecimal;

public class InternshipDto {
    private Long id;
    private String subject;
    private String startDate;
    private String endDate;
    private BigDecimal monthlyAllowance;
    private String status;
    private Long studentId;
    private Long companyId;
    private Long academicSupervisorId;
    private Long companySupervisorId;
    private String studentName;
    private String companyName;

    public static InternshipDto from(Internship i) {
        InternshipDto dto = new InternshipDto();
        dto.setId(i.getId());
        dto.setSubject(i.getSubject());
        dto.setStartDate(i.getStartDate() == null ? null : i.getStartDate().toString());
        dto.setEndDate(i.getEndDate() == null ? null : i.getEndDate().toString());
        dto.setMonthlyAllowance(i.getMonthlyAllowance());
        dto.setStatus(i.getStatus() == null ? null : i.getStatus().name());
        dto.setStudentId(i.getStudent() == null ? null : i.getStudent().getId());
        dto.setCompanyId(i.getCompany() == null ? null : i.getCompany().getId());
        dto.setAcademicSupervisorId(i.getAcademicSupervisor() == null ? null : i.getAcademicSupervisor().getId());
        dto.setCompanySupervisorId(i.getCompanySupervisor() == null ? null : i.getCompanySupervisor().getId());
        dto.setStudentName(i.getStudent() == null ? null : i.getStudent().getFirstName() + " " + i.getStudent().getLastName());
        dto.setCompanyName(i.getCompany() == null ? null : i.getCompany().getName());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public BigDecimal getMonthlyAllowance() { return monthlyAllowance; }
    public void setMonthlyAllowance(BigDecimal monthlyAllowance) { this.monthlyAllowance = monthlyAllowance; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
    public Long getAcademicSupervisorId() { return academicSupervisorId; }
    public void setAcademicSupervisorId(Long academicSupervisorId) { this.academicSupervisorId = academicSupervisorId; }
    public Long getCompanySupervisorId() { return companySupervisorId; }
    public void setCompanySupervisorId(Long companySupervisorId) { this.companySupervisorId = companySupervisorId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
}
