package tn.esen.jee.security;

import org.junit.jupiter.api.Test;
import tn.esen.jee.model.AppUser;
import tn.esen.jee.model.Internship;
import tn.esen.jee.model.Role;
import tn.esen.jee.model.Student;

import static org.junit.jupiter.api.Assertions.*;

class RolePolicyTest {
    @Test
    void adminTeacherAndStudentHaveDifferentDirectoryPermissions() {
        assertTrue(RolePolicy.allows(Role.ADMIN, "/app/students", "POST", null));
        assertTrue(RolePolicy.allows(Role.TEACHER, "/app/students", "GET", null));
        assertFalse(RolePolicy.allows(Role.TEACHER, "/app/students", "POST", null));
        assertFalse(RolePolicy.allows(Role.STUDENT, "/app/students", "GET", null));
        assertTrue(RolePolicy.allows(Role.ADMIN, "/app/companies/new", "GET", null));
        assertFalse(RolePolicy.allows(Role.TEACHER, "/app/companies/new", "GET", null));
    }

    @Test
    void reviewActionsAreLimitedToAdminAndTeacher() {
        assertTrue(RolePolicy.allows(Role.ADMIN, "/app/internships", "POST", "approve"));
        assertTrue(RolePolicy.allows(Role.TEACHER, "/app/internships", "POST", "reject"));
        assertFalse(RolePolicy.allows(Role.STUDENT, "/app/internships", "POST", "approve"));
        assertFalse(RolePolicy.allows(Role.TEACHER, "/app/internships/new", "GET", null));
        assertTrue(RolePolicy.allows(Role.STUDENT, "/app/internships/new", "GET", null));
    }

    @Test
    void apiRoutesEnforceTheSameRoleBoundaries() {
        assertTrue(RolePolicy.allows(Role.TEACHER, "/api/conventions/42/approve", "PUT", null));
        assertFalse(RolePolicy.allows(Role.STUDENT, "/api/conventions/42/approve", "PUT", null));
        assertTrue(RolePolicy.allows(Role.ADMIN, "/api/conventions/42", "DELETE", null));
        assertFalse(RolePolicy.allows(Role.TEACHER, "/api/conventions/42", "DELETE", null));
    }

    @Test
    void studentCanAccessOnlyInternshipsAttachedToTheirProfile() {
        Student ownStudent = student(5L);
        Student otherStudent = student(9L);
        AppUser user = new AppUser();
        user.setRole(Role.STUDENT);
        user.setStudent(ownStudent);

        assertTrue(RolePolicy.canAccessInternship(user, internship(ownStudent)));
        assertFalse(RolePolicy.canAccessInternship(user, internship(otherStudent)));
        user.setStudent(null);
        assertFalse(RolePolicy.canAccessInternship(user, internship(ownStudent)));
    }

    private Student student(Long id) {
        Student student = new Student();
        student.setId(id);
        return student;
    }

    private Internship internship(Student student) {
        Internship internship = new Internship();
        internship.setStudent(student);
        return internship;
    }
}
