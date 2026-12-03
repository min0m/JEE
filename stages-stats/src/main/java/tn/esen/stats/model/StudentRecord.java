package tn.esen.stats.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class StudentRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "program")
    private String program;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getProgram() { return program; }
    public void setProgram(String program) { this.program = program; }
}
