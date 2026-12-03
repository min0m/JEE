package tn.esen.jee.filters;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.jee.model.AppUser;
import tn.esen.jee.model.Role;
import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.security.RolePolicy;
import tn.esen.jee.servlets.WebSupport;
import java.io.IOException;

@WebFilter(urlPatterns = {"/app/*", "/api/*"})
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        AppUser user = WebSupport.currentUser(req);

        if (user == null) {
            if (req.getRequestURI().substring(req.getContextPath().length()).startsWith("/api/")) {
                resp.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (!RolePolicy.allows(user.getRole(), path, req.getMethod(), req.getParameter("action"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Your role cannot perform this action");
            return;
        }
        if (user.getRole() == Role.STUDENT && user.getStudent() == null) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Student account is not linked to a profile");
            return;
        }
        if (user.getRole() == Role.STUDENT && path.matches("/app/internships/\\d+")) {
            long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            if (!RolePolicy.canAccessInternship(user, InternshipDao.getInstance().findById(id))) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Internship not found");
                return;
            }
        }
        if (path.matches("/api/conventions/\\d+")) {
            long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            if (req.getMethod().equalsIgnoreCase("GET") && user.getRole() == Role.STUDENT
                    && !RolePolicy.canAccessInternship(user, InternshipDao.getInstance().findById(id))) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Internship not found");
                return;
            }
        }
        if (path.startsWith("/app/") || path.startsWith("/api/")) {
            resp.setHeader("Cache-Control", "no-store");
        }
        chain.doFilter(request, response);
    }
}
