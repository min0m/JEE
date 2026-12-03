package tn.esen.stats;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import tn.esen.stats.model.CompanyRecord;
import tn.esen.stats.model.InternshipRecord;
import tn.esen.stats.model.StudentRecord;
import tn.esen.stats.repository.CompanyRepository;
import tn.esen.stats.repository.InternshipRepository;
import tn.esen.stats.repository.StudentRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StatsControllerTest {
    @Autowired MockMvc mockMvc;
    @Autowired InternshipRepository internships;
    @Autowired StudentRepository students;
    @Autowired CompanyRepository companies;

    @BeforeEach
    void setUp() {
        internships.deleteAll();
        students.deleteAll();
        companies.deleteAll();
        StudentRecord s1 = new StudentRecord();
        s1.setProgram("3BIS");
        students.save(s1);
        StudentRecord s2 = new StudentRecord();
        s2.setProgram("3INFO");
        students.save(s2);
        CompanyRecord c = new CompanyRecord();
        c.setName("Tech Solutions");
        companies.save(c);
        internships.save(record(InternshipRecord.Status.APPROVED, s1, c));
        internships.save(record(InternshipRecord.Status.APPROVED, s1, c));
        internships.save(record(InternshipRecord.Status.PENDING, s2, c));
    }

    @Test
    void statusEndpointGroupsInternships() throws Exception {
        mockMvc.perform(get("/stats/conventions-par-statut"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.APPROVED").value(2))
                .andExpect(jsonPath("$.PENDING").value(1));
    }

    @Test
    void programEndpointFiltersByStatus() throws Exception {
        mockMvc.perform(get("/stats/by-program").param("status", "APPROVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.3BIS").value(2))
                .andExpect(jsonPath("$.3INFO").doesNotExist());
    }

    @Test
    void companyEndpointGroupsInternships() throws Exception {
        mockMvc.perform(get("/stats/by-company"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['Tech Solutions']").value(3));
    }

    private InternshipRecord record(InternshipRecord.Status status, StudentRecord student, CompanyRecord company) {
        InternshipRecord record = new InternshipRecord();
        record.setStatus(status);
        record.setStudent(student);
        record.setCompany(company);
        return record;
    }
}
