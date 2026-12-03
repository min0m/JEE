package tn.esen.jee.model;

import jakarta.persistence.*;

@Entity
@Table(name = "supervisors")
public class Supervisor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "last_name", nullable = false)
    private String lastName;
    @Column(name = "first_name", nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(name = "supervisor_type", nullable = false)
    private SupervisorType supervisorType;
    private String department;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public SupervisorType getSupervisorType() { return supervisorType; }
    public void setSupervisorType(SupervisorType supervisorType) { this.supervisorType = supervisorType; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getFullName() { return firstName + " " + lastName; }
}
