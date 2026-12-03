package tn.esen.jee.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.jee.dao.StudentDao;
import tn.esen.jee.model.Student;
import java.io.IOException;

@WebServlet("/app/students/*")
public class StudentServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/new".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/students/form.jsp").forward(req, resp);
            return;
        }
        if (path != null && path.matches("/edit/\\d+")) {
            Student student = StudentDao.getInstance().findById(Long.parseLong(path.substring("/edit/".length())));
            if (student == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Student not found");
                return;
            }
            req.setAttribute("student", student);
            req.getRequestDispatcher("/WEB-INF/views/students/form.jsp").forward(req, resp);
            return;
        }
        req.setAttribute("students", StudentDao.getInstance().findAll());
        req.getRequestDispatcher("/WEB-INF/views/students/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            String action = req.getParameter("action");
            String rawId = req.getParameter("id");
            Long id = WebSupport.parameterId(req, "id");
            if ("delete".equals(action)) {
                if (id == null) {
                    throw new IllegalArgumentException("A valid student is required");
                }
                if (StudentDao.getInstance().findById(id) == null) {
                    WebSupport.flash(req, "Student not found", true);
                } else {
                    boolean deleted = StudentDao.getInstance().delete(id);
                    WebSupport.flash(req, deleted ? "Student deleted" :
                            "This student cannot be deleted while internships or a user account are linked to them.", !deleted);
                }
            } else {
                if (rawId != null && id == null) {
                    throw new IllegalArgumentException("A valid student is required");
                }
                Student student = id == null ? new Student() : StudentDao.getInstance().findById(id);
                if (student == null) {
                    throw new IllegalArgumentException("Student not found");
                }
                student.setFirstName(value(req, "firstName"));
                student.setLastName(value(req, "lastName"));
                student.setEmail(value(req, "email"));
                student.setProgram(value(req, "program"));
                student.setPhone(optionalValue(req, "phone"));
                StudentDao.getInstance().save(student);
                WebSupport.flash(req, id == null ? "Student added" : "Student updated", false);
            }
        } catch (RuntimeException e) {
            WebSupport.flash(req, "Unable to save student: " + e.getMessage(), true);
        }
        resp.sendRedirect(req.getContextPath() + "/app/students");
    }

    private String value(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }

    private String optionalValue(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null || value.isBlank() ? null : value.trim();
    }
}
