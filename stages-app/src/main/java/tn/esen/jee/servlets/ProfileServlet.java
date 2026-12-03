package tn.esen.jee.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.jee.dao.InternshipDao;

import java.io.IOException;

@WebServlet("/app/profile")
public class ProfileServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        var user = WebSupport.currentUser(req);
        if (user.getStudent() == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Student account is not linked to a profile");
            return;
        }
        req.setAttribute("student", user.getStudent());
        req.setAttribute("internships", InternshipDao.getInstance().findByStudentId(user.getStudent().getId()));
        req.getRequestDispatcher("/WEB-INF/views/students/profile.jsp").forward(req, resp);
    }
}
