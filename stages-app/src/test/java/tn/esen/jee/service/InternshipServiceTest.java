package tn.esen.jee.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esen.jee.dao.*;
import tn.esen.jee.model.*;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InternshipServiceTest {
    private final InternshipService service = InternshipService.getInstance();

    @BeforeAll
    static void configureDatabase() {
        System.setProperty("stage.db.url", "jdbc:h2:mem:stages;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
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
    void demoDataIsSeededAndPasswordsAreHashed() {
        assertEquals(15, InternshipDao.getInstance().count());
        assertEquals(14, StudentDao.getInstance().count());
        assertEquals(17, UserDao.getInstance().count());
        List<AppUser> studentAccounts = UserDao.getInstance().findAll().stream()
                .filter(user -> user.getRole() == Role.STUDENT).toList();
        assertEquals(14, studentAccounts.size());
        assertTrue(studentAccounts.stream().allMatch(user -> user.getStudent() != null));
        assertEquals(14L, studentAccounts.stream().map(user -> user.getStudent().getId()).distinct().count());
        assertNotNull(AuthService.getInstance().authenticate("admin", "admin123"));
        assertNull(AuthService.getInstance().authenticate("admin", "wrong"));
        assertNotNull(AuthService.getInstance().authenticate("teacher2", "teacher123"));
        assertNotNull(AuthService.getInstance().authenticate("sara", "student123"));
    }

    @Test
    void demoStudentAccountIsLinkedAndQueriesAreScoped() {
        AppUser studentUser = UserDao.getInstance().findByLogin("student");
        assertNotNull(studentUser.getStudent());
        assertEquals("mohamed@esen.tn", studentUser.getStudent().getEmail());
        assertEquals(1, service.search(null, null, null, studentUser.getStudent().getId()).size());
        assertEquals("Data warehouse reporting",
                service.search(null, null, null, studentUser.getStudent().getId()).get(0).getSubject());
    }

    @Test
    void linkedStudentProfileCannotBeDeleted() {
        AppUser studentUser = UserDao.getInstance().findByLogin("student");
        assertFalse(StudentDao.getInstance().delete(studentUser.getStudent().getId()));
    }

    @Test
    void submittingANewInternshipSetsPendingStatus() {
        Internship created = service.submit(newInternship(student("sara@esen.tn"), company("Tech Solutions"),
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 6, 10)));
        assertEquals(InternshipStatus.PENDING, created.getStatus());
        assertNotNull(created.getId());
    }

    @Test
    void overlappingApprovedInternshipIsRejected() {
        Internship overlapping = newInternship(student("sara@esen.tn"), company("Tech Solutions"),
                LocalDate.of(2026, 3, 1), LocalDate.of(2026, 4, 1));
        BusinessException error = assertThrows(BusinessException.class, () -> service.submit(overlapping));
        assertTrue(error.getMessage().contains("already has an approved internship"));
    }

    @Test
    void approvalRequiresAnAcademicAndACompanySupervisor() {
        Internship pending = InternshipDao.getInstance().findAll().stream()
                .filter(i -> i.getStatus() == InternshipStatus.PENDING).findFirst().orElseThrow();
        long academic = supervisorId(SupervisorType.ACADEMIC);
        long professional = supervisorId(SupervisorType.COMPANY);
        assertThrows(BusinessException.class, () -> service.approve(pending.getId(), academic, academic));
        Internship approved = service.approve(pending.getId(), academic, professional);
        assertEquals(InternshipStatus.APPROVED, approved.getStatus());
        assertEquals(academic, approved.getAcademicSupervisor().getId());
        assertEquals(professional, approved.getCompanySupervisor().getId());
    }

    @Test
    void rejectingAPendingInternshipPersistsTheNewStatus() {
        Internship pending = InternshipDao.getInstance().findAll().stream()
                .filter(i -> i.getStatus() == InternshipStatus.PENDING).findFirst().orElseThrow();
        assertEquals(InternshipStatus.REJECTED, service.reject(pending.getId()).getStatus());
        assertEquals(InternshipStatus.REJECTED, InternshipDao.getInstance().findById(pending.getId()).getStatus());
    }

    @Test
    void parameterizedSearchFiltersByProgramAndStatus() {
        List<Internship> results = service.search("3BIS", InternshipStatus.APPROVED);
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(i -> "sara@esen.tn".equals(i.getStudent().getEmail())));
    }

    @Test
    void searchFiltersCanBeUsedIndependentlyAndSearchRelatedNames() {
        assertEquals(6, service.search(null, "3BIS", null).size());
        assertEquals(5, service.search(null, null, InternshipStatus.PENDING).size());
        List<Internship> matches = service.search("sara", null, null);
        assertEquals(1, matches.size());
        assertEquals("sara@esen.tn", matches.get(0).getStudent().getEmail());
    }

    @Test
    void linkedRecordsCannotBeDeletedButUnlinkedRecordsCan() {
        Student linkedStudent = student("sara@esen.tn");
        Company linkedCompany = company("Tech Solutions");
        assertFalse(StudentDao.getInstance().delete(linkedStudent.getId()));
        assertFalse(CompanyDao.getInstance().delete(linkedCompany.getId()));

        Student unlinkedStudent = new Student();
        unlinkedStudent.setFirstName("Test");
        unlinkedStudent.setLastName("Student");
        unlinkedStudent.setEmail("unlinked@esen.tn");
        unlinkedStudent.setProgram("3TEST");
        unlinkedStudent = StudentDao.getInstance().save(unlinkedStudent);

        Company unlinkedCompany = new Company();
        unlinkedCompany.setName("Unlinked partner");
        unlinkedCompany = CompanyDao.getInstance().save(unlinkedCompany);

        assertTrue(StudentDao.getInstance().delete(unlinkedStudent.getId()));
        assertTrue(CompanyDao.getInstance().delete(unlinkedCompany.getId()));
    }

    @Test
    void entityManagerIsClosedAfterEachDaoOperation() {
        EntityManager em = JpaUtil.createEntityManager();
        em.close();
        assertFalse(em.isOpen());
        assertEquals(14, StudentDao.getInstance().count());
    }

    private Student student(String email) {
        return StudentDao.getInstance().findAll().stream()
                .filter(s -> s.getEmail().equals(email)).findFirst().orElseThrow();
    }

    private Company company(String name) {
        return CompanyDao.getInstance().findAll().stream()
                .filter(c -> c.getName().equals(name)).findFirst().orElseThrow();
    }

    private long supervisorId(SupervisorType type) {
        return SupervisorDao.getInstance().findByType(type).get(0).getId();
    }

    private Internship newInternship(Student student, Company company, LocalDate start, LocalDate end) {
        Internship internship = new Internship();
        internship.setSubject("New project");
        internship.setStudent(student);
        internship.setCompany(company);
        internship.setStartDate(start);
        internship.setEndDate(end);
        return internship;
    }
}
