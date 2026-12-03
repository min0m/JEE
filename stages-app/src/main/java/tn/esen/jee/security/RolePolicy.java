package tn.esen.jee.security;

import tn.esen.jee.model.AppUser;
import tn.esen.jee.model.Internship;
import tn.esen.jee.model.Role;
import java.util.Objects;

public final class RolePolicy {
    private RolePolicy() {}

    public static boolean allows(Role role, String path, String method, String action) {
        if (role == null || path == null || method == null) {
            return false;
        }

        boolean get = "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method);
        boolean post = "POST".equalsIgnoreCase(method);

        if (path.equals("/app/students") || path.startsWith("/app/students/")) {
            if (get) {
                boolean form = path.endsWith("/new") || path.matches(".*/edit/\\d+");
                return form ? role == Role.ADMIN : role == Role.ADMIN || role == Role.TEACHER;
            }
            return post && role == Role.ADMIN;
        }
        if (path.equals("/app/companies") || path.startsWith("/app/companies/")) {
            if (get) {
                boolean form = path.endsWith("/new") || path.matches(".*/edit/\\d+");
                return form ? role == Role.ADMIN : role == Role.ADMIN || role == Role.TEACHER;
            }
            return post && role == Role.ADMIN;
        }
        if (path.equals("/app/profile")) {
            return get && role == Role.STUDENT;
        }
        if (path.equals("/app/internships") || path.startsWith("/app/internships/")) {
            if (get) {
                return !path.equals("/app/internships/new")
                        || role == Role.ADMIN || role == Role.STUDENT;
            }
            if (!post) {
                return false;
            }
            if ("approve".equals(action) || "reject".equals(action)) {
                return role == Role.ADMIN || role == Role.TEACHER;
            }
            return role == Role.ADMIN || role == Role.STUDENT;
        }
        if (path.equals("/api/conventions")) {
            if (get) {
                return true;
            }
            return post && (role == Role.ADMIN || role == Role.STUDENT);
        }
        if (path.matches("/api/conventions/\\d+")) {
            if (get) {
                return true;
            }
            return ("PUT".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method))
                    && role == Role.ADMIN;
        }
        if (path.matches("/api/conventions/\\d+/approve")) {
            return "PUT".equalsIgnoreCase(method) && (role == Role.ADMIN || role == Role.TEACHER);
        }
        return false;
    }

    public static boolean canAccessInternship(AppUser user, Internship internship) {
        return user != null && internship != null && (user.getRole() != Role.STUDENT
                || user.getStudent() != null && internship.getStudent() != null
                && Objects.equals(user.getStudent().getId(), internship.getStudent().getId()));
    }
}
