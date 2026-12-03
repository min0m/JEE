package tn.esen.jee.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import tn.esen.jee.model.AppUser;
import tn.esen.jee.service.AuthService;
import java.io.IOException;

@WebServlet("/login")
public class AuthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (WebSupport.currentUser(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        AppUser user = AuthService.getInstance().authenticate(req.getParameter("login"), req.getParameter("password"));
        if (user == null) {
            WebSupport.flash(req, "Invalid credentials or inactive account", true);
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.changeSessionId();
        HttpSession session = req.getSession();
        session.setAttribute("currentUser", user);
        WebSupport.flash(req, "Welcome, " + user.getLogin(), false);
        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }
}
