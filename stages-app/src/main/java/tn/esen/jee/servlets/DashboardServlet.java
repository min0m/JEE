package tn.esen.jee.servlets;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.jee.dao.JpaUtil;
import tn.esen.jee.model.InternshipStatus;
import java.io.IOException;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import tn.esen.jee.dao.CompanyDao;
import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.dao.StudentDao;
import tn.esen.jee.model.Internship;
import tn.esen.jee.model.AppUser;
import tn.esen.jee.model.Role;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setHeader("Cache-Control", "no-store");
        AppUser user = WebSupport.currentUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (user.getRole() == Role.STUDENT && user.getStudent() == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Student account is not linked to a profile");
            return;
        }
        Long studentId = user.getRole() == Role.STUDENT ? user.getStudent().getId() : null;
        Map<String, Long> counts = new LinkedHashMap<>();
        Map<String, Long> programCounts = new LinkedHashMap<>();
        Map<String, Long> companyCounts = new LinkedHashMap<>();
        List<Internship> recentInternships;
        EntityManager em = JpaUtil.createEntityManager();
        try {
            for (InternshipStatus status : InternshipStatus.values()) {
                counts.put(status.name(), em.createQuery(
                                "SELECT COUNT(i) FROM Internship i WHERE i.status = :status "
                                        + "AND (:studentId IS NULL OR i.student.id = :studentId)", Long.class)
                        .setParameter("status", status)
                        .setParameter("studentId", studentId)
                        .getSingleResult());
            }
            if (studentId == null) {
                for (Object[] row : em.createQuery(
                        "SELECT s.program, COUNT(i) FROM Internship i JOIN i.student s GROUP BY s.program "
                                + "ORDER BY COUNT(i) DESC", Object[].class).getResultList()) {
                    programCounts.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
                }
                for (Object[] row : em.createQuery(
                        "SELECT c.name, COUNT(i) FROM Internship i JOIN i.company c GROUP BY c.name "
                                + "ORDER BY COUNT(i) DESC", Object[].class).getResultList()) {
                    companyCounts.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
                }
            }
            recentInternships = studentId == null
                    ? em.createQuery("SELECT i FROM Internship i ORDER BY i.id DESC", Internship.class)
                            .setMaxResults(5).getResultList()
                    : InternshipDao.getInstance().findByStudentId(studentId).stream().limit(5).toList();
        } finally {
            em.close();
        }
        req.setAttribute("counts", counts);
        req.setAttribute("totalCount", counts.values().stream().mapToLong(Long::longValue).sum());
        req.setAttribute("studentCount", StudentDao.getInstance().count());
        req.setAttribute("companyCount", CompanyDao.getInstance().count());
        req.setAttribute("programCounts", programCounts);
        req.setAttribute("companyCounts", companyCounts);
        req.setAttribute("recentInternships", recentInternships);
        if (user.getRole() == Role.STUDENT) {
            req.setAttribute("student", user.getStudent());
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
