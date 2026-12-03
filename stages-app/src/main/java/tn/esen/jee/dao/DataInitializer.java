package tn.esen.jee.dao;

import tn.esen.jee.model.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class DataInitializer {
    private DataInitializer() {}

    public static void initializeIfEmpty() {
        JpaUtil.inTransaction(em -> {
            if (em.createQuery("SELECT COUNT(s) FROM Student s", Long.class).getSingleResult() > 0) {
                linkDemoStudent(em);
                return null;
            }

            Student sara = student("Sara", "Ben Ali", "sara@esen.tn", "3BIS", "+216 20 123 456");
            Student mohamed = student("Mohamed", "Trabelsi", "mohamed@esen.tn", "3BIS", "+216 22 234 567");
            Student ines = student("Ines", "Khelifi", "ines@esen.tn", "3INFO", "+216 23 345 678");
            Student youssef = student("Youssef", "Ben Salem", "youssef@esen.tn", "3BIS", "+216 24 456 789");
            Student mariem = student("Mariem", "Gharbi", "mariem@esen.tn", "3INFO", "+216 25 567 890");
            Student ahmed = student("Ahmed", "Mansour", "ahmed@esen.tn", "3BIS", "+216 26 678 901");
            Student nour = student("Nour", "Bouzid", "nour@esen.tn", "3DATA", "+216 27 789 012");
            Student fares = student("Fares", "Jaziri", "fares@esen.tn", "3INFO", "+216 28 890 123");
            Student salma = student("Salma", "Chaabane", "salma@esen.tn", "3BIS", "+216 29 901 234");
            Student kais = student("Kais", "Dridi", "kais@esen.tn", "3DATA", "+216 20 112 233");
            Student amira = student("Amira", "Saidi", "amira@esen.tn", "3INFO", "+216 21 223 344");
            Student walid = student("Walid", "Ben Amor", "walid@esen.tn", "3BIS", "+216 22 334 455");
            Student hiba = student("Hiba", "Ben Youssef", "hiba@esen.tn", "3DATA", "+216 23 445 566");
            Student seif = student("Seif", "Ltaief", "seif@esen.tn", "3INFO", "+216 24 556 677");
            List<Student> students = List.of(sara, mohamed, ines, youssef, mariem, ahmed, nour,
                    fares, salma, kais, amira, walid, hiba, seif);
            students.forEach(em::persist);

            Company tech = company("Tech Solutions", "123456789", "Tunis", "contact@tech.tn", "+216 71 123 456");
            Company dataCorp = company("DataCorp", "987654321", "Sfax", "hr@datacorp.tn", "+216 74 234 567");
            Company carthage = company("Carthage Digital", "110000001", "Tunis", "contact@carthagedigital.tn", "+216 71 345 678");
            Company medina = company("MedinaSoft", "110000002", "Sousse", "hello@medinasoft.tn", "+216 73 456 789");
            Company olive = company("OliveCode", "110000003", "Monastir", "jobs@olivecode.tn", "+216 73 567 890");
            List<Company> companies = List.of(tech, dataCorp, carthage, medina, olive);
            companies.forEach(em::persist);

            Supervisor academic = supervisor("Oumaima", "Hammami", "o.hammami@esen.tn", SupervisorType.ACADEMIC, "IT");
            Supervisor academic2 = supervisor("Karim", "Slimi", "k.slimi@esen.tn", SupervisorType.ACADEMIC, "IT");
            Supervisor academic3 = supervisor("Amina", "Ben Salem", "a.bensalem@esen.tn", SupervisorType.ACADEMIC, "Business");
            Supervisor academic4 = supervisor("Rami", "Jlassi", "r.jlassi@esen.tn", SupervisorType.ACADEMIC, "Data");
            Supervisor academic5 = supervisor("Ghada", "Jaziri", "g.jaziri@esen.tn", SupervisorType.ACADEMIC, "Networks");
            Supervisor professional = supervisor("Lina", "Bouzid", "l.bouzid@tech.tn", SupervisorType.COMPANY, "R&D");
            Supervisor professional2 = supervisor("Amine", "Ghariani", "a.ghariani@datacorp.tn", SupervisorType.COMPANY, "Data");
            Supervisor professional3 = supervisor("Mariem", "Ghannouchi", "m.ghannouchi@carthagedigital.tn", SupervisorType.COMPANY, "Software");
            Supervisor professional4 = supervisor("Sami", "Trabelsi", "s.trabelsi@medinasoft.tn", SupervisorType.COMPANY, "Engineering");
            Supervisor professional5 = supervisor("Faten", "Chaabane", "f.chaabane@olivecode.tn", SupervisorType.COMPANY, "Analytics");
            List<Supervisor> supervisors = List.of(academic, academic2, academic3, academic4, academic5,
                    professional, professional2, professional3, professional4, professional5);
            supervisors.forEach(em::persist);

            em.persist(internship(sara, tech, "Java EE web application", InternshipStatus.APPROVED,
                    LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30), "800", academic, professional));
            em.persist(internship(mohamed, dataCorp, "Data warehouse reporting", InternshipStatus.PENDING,
                    LocalDate.of(2026, 2, 1), LocalDate.of(2026, 7, 1), "600", null, null));
            em.persist(internship(ines, tech, "Mobile app development", InternshipStatus.REJECTED,
                    LocalDate.of(2026, 3, 1), LocalDate.of(2026, 8, 1), "500", academic2, professional));
            em.persist(internship(ines, dataCorp, "REST API integration", InternshipStatus.APPROVED,
                    LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 31), "700", academic2, professional2));
            em.persist(internship(youssef, carthage, "E-commerce platform modernization", InternshipStatus.APPROVED,
                    LocalDate.of(2026, 1, 15), LocalDate.of(2026, 6, 30), "950", academic3, professional3));
            em.persist(internship(mariem, medina, "Mobile inventory system", InternshipStatus.PENDING,
                    LocalDate.of(2027, 1, 1), LocalDate.of(2027, 6, 30), "650", null, null));
            em.persist(internship(ahmed, olive, "Quality management portal", InternshipStatus.COMPLETED,
                    LocalDate.of(2025, 2, 1), LocalDate.of(2025, 6, 30), "700", academic, professional5));
            em.persist(internship(nour, carthage, "Business intelligence dashboard", InternshipStatus.APPROVED,
                    LocalDate.of(2026, 9, 1), LocalDate.of(2027, 1, 31), "1000", academic4, professional3));
            em.persist(internship(fares, dataCorp, "Cloud migration prototype", InternshipStatus.PENDING,
                    LocalDate.of(2027, 2, 1), LocalDate.of(2027, 7, 31), "800", null, null));
            em.persist(internship(salma, tech, "Customer support workflow", InternshipStatus.REJECTED,
                    LocalDate.of(2026, 3, 1), LocalDate.of(2026, 8, 31), "550", academic2, professional));
            em.persist(internship(kais, medina, "Payment services integration", InternshipStatus.APPROVED,
                    LocalDate.of(2026, 3, 1), LocalDate.of(2026, 7, 31), "900", academic5, professional4));
            em.persist(internship(amira, olive, "Predictive analytics study", InternshipStatus.PENDING,
                    LocalDate.of(2026, 10, 1), LocalDate.of(2027, 3, 31), "750", null, null));
            em.persist(internship(walid, dataCorp, "Network monitoring platform", InternshipStatus.COMPLETED,
                    LocalDate.of(2025, 10, 1), LocalDate.of(2026, 1, 31), "800", academic4, professional2));
            em.persist(internship(hiba, carthage, "Portfolio management portal", InternshipStatus.PENDING,
                    LocalDate.of(2027, 3, 1), LocalDate.of(2027, 8, 31), "850", null, null));
            em.persist(internship(seif, medina, "Security event visualization", InternshipStatus.APPROVED,
                    LocalDate.of(2026, 9, 1), LocalDate.of(2027, 2, 28), "900", academic5, professional4));

            String adminHash = tn.esen.jee.service.AuthService.hashPassword("admin123");
            String teacherHash = tn.esen.jee.service.AuthService.hashPassword("teacher123");
            String studentHash = tn.esen.jee.service.AuthService.hashPassword("student123");
            em.persist(user("admin", adminHash, Role.ADMIN));
            em.persist(user("teacher", teacherHash, Role.TEACHER));
            em.persist(user("teacher2", teacherHash, Role.TEACHER));
            em.persist(studentUser("student", studentHash, mohamed));
            em.persist(studentUser("sara", studentHash, sara));
            em.persist(studentUser("ines", studentHash, ines));
            em.persist(studentUser("youssef", studentHash, youssef));
            em.persist(studentUser("mariem", studentHash, mariem));
            em.persist(studentUser("ahmed", studentHash, ahmed));
            em.persist(studentUser("nour", studentHash, nour));
            em.persist(studentUser("fares", studentHash, fares));
            em.persist(studentUser("salma", studentHash, salma));
            em.persist(studentUser("kais", studentHash, kais));
            em.persist(studentUser("amira", studentHash, amira));
            em.persist(studentUser("walid", studentHash, walid));
            em.persist(studentUser("hiba", studentHash, hiba));
            em.persist(studentUser("seif", studentHash, seif));
            return null;
        });
    }

    private static void linkDemoStudent(jakarta.persistence.EntityManager em) {
        AppUser studentUser = em.createQuery(
                        "SELECT u FROM AppUser u WHERE u.login = :login AND u.role = :role", AppUser.class)
                .setParameter("login", "student")
                .setParameter("role", Role.STUDENT)
                .getResultStream().findFirst().orElse(null);
        Student mohamed = em.createQuery("SELECT s FROM Student s WHERE s.email = :email", Student.class)
                .setParameter("email", "mohamed@esen.tn")
                .getResultStream().findFirst().orElse(null);
        if (studentUser != null && studentUser.getStudent() == null && mohamed != null) {
            studentUser.setStudent(mohamed);
        }
    }

    private static Student student(String first, String last, String email, String program, String phone) {
        Student s = new Student();
        s.setFirstName(first);
        s.setLastName(last);
        s.setEmail(email);
        s.setProgram(program);
        s.setPhone(phone);
        return s;
    }

    private static Company company(String name, String siret, String address, String email, String phone) {
        Company c = new Company();
        c.setName(name);
        c.setSiret(siret);
        c.setAddress(address);
        c.setContactEmail(email);
        c.setContactPhone(phone);
        return c;
    }

    private static Supervisor supervisor(String first, String last, String email, SupervisorType type, String department) {
        Supervisor s = new Supervisor();
        s.setFirstName(first);
        s.setLastName(last);
        s.setEmail(email);
        s.setSupervisorType(type);
        s.setDepartment(department);
        return s;
    }

    private static Internship internship(Student student, Company company, String subject, InternshipStatus status,
                                         LocalDate start, LocalDate end, String allowance,
                                         Supervisor academic, Supervisor professional) {
        Internship i = new Internship();
        i.setStudent(student);
        i.setCompany(company);
        i.setSubject(subject);
        i.setStatus(status);
        i.setStartDate(start);
        i.setEndDate(end);
        i.setMonthlyAllowance(new BigDecimal(allowance));
        i.setAcademicSupervisor(academic);
        i.setCompanySupervisor(professional);
        return i;
    }

    private static AppUser user(String login, String hash, Role role) {
        AppUser u = new AppUser();
        u.setLogin(login);
        u.setPasswordHash(hash);
        u.setRole(role);
        u.setActive(true);
        return u;
    }

    private static AppUser studentUser(String login, String hash, Student student) {
        AppUser user = user(login, hash, Role.STUDENT);
        user.setStudent(student);
        return user;
    }
}
