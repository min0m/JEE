package tn.esen.jee.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.jee.dao.CompanyDao;
import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.dao.StudentDao;
import tn.esen.jee.dao.SupervisorDao;
import tn.esen.jee.model.Internship;
import tn.esen.jee.model.InternshipStatus;
import tn.esen.jee.model.AppUser;
import tn.esen.jee.model.Role;
import tn.esen.jee.security.RolePolicy;
import tn.esen.jee.service.InternshipService;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@WebServlet("/app/internships/*")
public class InternshipServlet extends HttpServlet {
    private final InternshipService service = InternshipService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/export.csv".equals(path)) {
            exportCsv(req, resp);
            return;
        }
        if ("/new".equals(path)) {
            prepareForm(req);
            req.getRequestDispatcher("/WEB-INF/views/internships/form.jsp").forward(req, resp);
            return;
        }
        if (path != null && path.matches("/\\d+")) {
            Internship internship = InternshipDao.getInstance().findById(Long.parseLong(path.substring(1)));
            if (internship == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Internship not found");
                return;
            }
            if (!RolePolicy.canAccessInternship(WebSupport.currentUser(req), internship)) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Internship not found");
                return;
            }
            req.setAttribute("internship", internship);
            prepareForm(req);
            req.getRequestDispatcher("/WEB-INF/views/internships/details.jsp").forward(req, resp);
            return;
        }
        String searchTerm = req.getParameter("q");
        String program = req.getParameter("program");
        String statusParam = req.getParameter("status");
        InternshipStatus status = null;
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                status = InternshipStatus.valueOf(statusParam.toUpperCase());
            } catch (IllegalArgumentException e) {
                WebSupport.flash(req, "Unknown status filter", true);
            }
        }
        AppUser user = WebSupport.currentUser(req);
        Long studentId = user.getRole() == Role.STUDENT ? user.getStudent().getId() : null;
        List<Internship> internships = service.search(searchTerm, program, status, studentId);
        req.setAttribute("internships", internships);
        req.setAttribute("statuses", Arrays.stream(InternshipStatus.values()).map(InternshipStatus::name).toList());
        req.getRequestDispatcher("/WEB-INF/views/internships/list.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        try {
            if ("approve".equals(action)) {
                service.approve(Long.parseLong(req.getParameter("id")),
                        Long.parseLong(req.getParameter("academicSupervisorId")),
                        Long.parseLong(req.getParameter("companySupervisorId")));
                WebSupport.flash(req, "Internship approved", false);
                resp.sendRedirect(req.getContextPath() + "/app/internships/" + req.getParameter("id"));
                return;
            } else if ("reject".equals(action)) {
                service.reject(Long.parseLong(req.getParameter("id")));
                WebSupport.flash(req, "Internship rejected", false);
                resp.sendRedirect(req.getContextPath() + "/app/internships/" + req.getParameter("id"));
                return;
            } else {
                service.submit(buildFromRequest(req, WebSupport.currentUser(req)));
                WebSupport.flash(req, "Internship submitted for validation", false);
            }
        } catch (RuntimeException e) {
            WebSupport.flash(req, e.getMessage(), true);
        }
        resp.sendRedirect(req.getContextPath() + "/app/internships");
    }

    private Internship buildFromRequest(HttpServletRequest req, AppUser user) {
        Internship internship = new Internship();
        internship.setSubject(req.getParameter("subject"));
        internship.setStartDate(LocalDate.parse(req.getParameter("startDate")));
        internship.setEndDate(LocalDate.parse(req.getParameter("endDate")));
        String allowance = req.getParameter("monthlyAllowance");
        internship.setMonthlyAllowance(allowance == null || allowance.isBlank() ? null : new BigDecimal(allowance));
        Long studentId = user.getRole() == Role.STUDENT
                ? user.getStudent().getId() : WebSupport.parameterId(req, "studentId");
        internship.setStudent(studentId == null ? null : StudentDao.getInstance().findById(studentId));
        internship.setCompany(CompanyDao.getInstance().findById(WebSupport.parameterId(req, "companyId")));
        return internship;
    }

    private void prepareForm(HttpServletRequest req) {
        AppUser user = WebSupport.currentUser(req);
        if (user.getRole() == Role.STUDENT) {
            req.setAttribute("student", user.getStudent());
        } else {
            req.setAttribute("students", StudentDao.getInstance().findAll());
        }
        req.setAttribute("companies", CompanyDao.getInstance().findAll());
        req.setAttribute("academicSupervisors", SupervisorDao.getInstance().findByType(tn.esen.jee.model.SupervisorType.ACADEMIC));
        req.setAttribute("companySupervisors", SupervisorDao.getInstance().findByType(tn.esen.jee.model.SupervisorType.COMPANY));
    }

    private void exportCsv(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        AppUser user = WebSupport.currentUser(req);
        Long studentId = user.getRole() == Role.STUDENT ? user.getStudent().getId() : null;
        InternshipStatus status = null;
        String statusParam = req.getParameter("status");
        if (statusParam != null && !statusParam.isBlank()) {
            try {
                status = InternshipStatus.valueOf(statusParam.toUpperCase());
            } catch (IllegalArgumentException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown status filter");
                return;
            }
        }
        List<Internship> internships = service.search(req.getParameter("q"), req.getParameter("program"), status, studentId);
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("text/csv");
        resp.setHeader("Content-Disposition", "attachment; filename=\"internships.csv\"");
        var writer = resp.getWriter();
        writer.println("Subject,Student,Program,Company,Start date,End date,Monthly allowance,Status");
        for (Internship i : internships) {
            writer.println(String.join(",",
                    csv(i.getSubject()),
                    csv(i.getStudent().getFirstName() + " " + i.getStudent().getLastName()),
                    csv(i.getStudent().getProgram()),
                    csv(i.getCompany().getName()),
                    csv(String.valueOf(i.getStartDate())),
                    csv(String.valueOf(i.getEndDate())),
                    csv(i.getMonthlyAllowance() == null ? "" : i.getMonthlyAllowance().toPlainString()),
                    csv(i.getStatus().name())));
        }
    }

    private String csv(String value) {
        String safe = value == null ? "" : value;
        if (safe.matches("^[\\s\\u0000-\\u001F]*[=+\\-@].*") || safe.matches("^[\\t\\r\\n].*")) {
            safe = "'" + safe;
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
