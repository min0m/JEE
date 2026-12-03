package tn.esen.jee.rest;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esen.jee.dao.CompanyDao;
import tn.esen.jee.dao.DataInitializer;
import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.dao.JpaUtil;
import tn.esen.jee.dao.StudentDao;
import tn.esen.jee.dao.SupervisorDao;
import tn.esen.jee.model.SupervisorType;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class InternshipRestResourceTest {
    private final InternshipRestResource resource = new InternshipRestResource();

    @BeforeAll
    static void configureDatabase() {
        System.setProperty("stage.db.url", "jdbc:h2:mem:rest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        System.setProperty("stage.db.driver", "org.h2.Driver");
        System.setProperty("stage.db.user", "sa");
        System.setProperty("stage.db.password", "");
        System.setProperty("stage.db.dialect", "org.hibernate.dialect.H2Dialect");
        System.setProperty("stage.db.ddl", "create-drop");
    }

    @BeforeEach
    void resetData() {
        JpaUtil.inTransaction(em -> {
            em.createQuery("DELETE FROM Internship").executeUpdate();
            em.createQuery("DELETE FROM AppUser").executeUpdate();
            em.createQuery("DELETE FROM Student").executeUpdate();
            em.createQuery("DELETE FROM Company").executeUpdate();
            em.createQuery("DELETE FROM Supervisor").executeUpdate();
            return null;
        });
        DataInitializer.initializeIfEmpty();
    }

    @Test
    void getReturnsAllInternshipsAsJsonReadyDtos() {
        assertEquals(15, resource.getAll(null, null).size());
        assertEquals(2, resource.getAll("3BIS", "APPROVED").size());
    }

    @Test
    void getByIdReturnsNotFoundForMissingInternship() {
        assertEquals(404, resource.getById(99999).getStatus());
    }

    @Test
    void createUsesTheBusinessRulesAndReturnsCreated() {
        InternshipDto dto = new InternshipDto();
        dto.setSubject("REST project");
        dto.setStartDate("2027-01-10");
        dto.setEndDate("2027-06-10");
        dto.setStudentId(StudentDao.getInstance().findAll().stream()
                .filter(s -> "sara@esen.tn".equals(s.getEmail())).findFirst().orElseThrow().getId());
        dto.setCompanyId(CompanyDao.getInstance().findAll().stream()
                .filter(c -> "Tech Solutions".equals(c.getName())).findFirst().orElseThrow().getId());
        Response response = resource.create(dto);
        assertEquals(201, response.getStatus());
        assertEquals("PENDING", ((InternshipDto) response.getEntity()).getStatus());
    }

    @Test
    void approveAndDeleteRespectTheDomainRules() {
        long id = InternshipDao.getInstance().findAll().stream()
                .filter(i -> i.getStatus() == tn.esen.jee.model.InternshipStatus.PENDING)
                .findFirst().orElseThrow().getId();
        InternshipDto ids = new InternshipDto();
        ids.setAcademicSupervisorId(SupervisorDao.getInstance().findByType(SupervisorType.ACADEMIC).get(0).getId());
        ids.setCompanySupervisorId(SupervisorDao.getInstance().findByType(SupervisorType.COMPANY).get(0).getId());
        assertEquals(200, resource.approve(id, ids).getStatus());
        assertEquals(400, resource.delete(id).getStatus());
        long rejectedId = InternshipDao.getInstance().findAll().stream()
                .filter(i -> i.getStatus() == tn.esen.jee.model.InternshipStatus.REJECTED)
                .findFirst().orElseThrow().getId();
        assertEquals(204, resource.delete(rejectedId).getStatus());
    }

    @Test
    void mapperProvidesJavaTimeSupport() {
        assertNotNull(new JacksonMapperProvider().getContext(Map.class));
    }
}
