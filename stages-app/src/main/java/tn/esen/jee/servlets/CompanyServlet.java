package tn.esen.jee.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.esen.jee.dao.CompanyDao;
import tn.esen.jee.model.Company;
import java.io.IOException;

@WebServlet("/app/companies/*")
public class CompanyServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        if ("/new".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/companies/form.jsp").forward(req, resp);
            return;
        }
        if (path != null && path.matches("/edit/\\d+")) {
            Company company = CompanyDao.getInstance().findById(Long.parseLong(path.substring("/edit/".length())));
            if (company == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Company not found");
                return;
            }
            req.setAttribute("company", company);
            req.getRequestDispatcher("/WEB-INF/views/companies/form.jsp").forward(req, resp);
            return;
        }
        req.setAttribute("companies", CompanyDao.getInstance().findAll());
        req.getRequestDispatcher("/WEB-INF/views/companies/list.jsp").forward(req, resp);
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
                    throw new IllegalArgumentException("A valid company is required");
                }
                if (CompanyDao.getInstance().findById(id) == null) {
                    WebSupport.flash(req, "Company not found", true);
                } else {
                    boolean deleted = CompanyDao.getInstance().delete(id);
                    WebSupport.flash(req, deleted ? "Company deleted" :
                            "This company cannot be deleted while internship agreements are linked to it.", !deleted);
                }
            } else {
                if (rawId != null && id == null) {
                    throw new IllegalArgumentException("A valid company is required");
                }
                Company company = id == null ? new Company() : CompanyDao.getInstance().findById(id);
                if (company == null) {
                    throw new IllegalArgumentException("Company not found");
                }
                company.setName(value(req, "name"));
                company.setSiret(optionalValue(req, "siret"));
                company.setAddress(optionalValue(req, "address"));
                company.setContactEmail(optionalValue(req, "contactEmail"));
                company.setContactPhone(optionalValue(req, "contactPhone"));
                CompanyDao.getInstance().save(company);
                WebSupport.flash(req, id == null ? "Company added" : "Company updated", false);
            }
        } catch (RuntimeException e) {
            WebSupport.flash(req, "Unable to save company: " + e.getMessage(), true);
        }
        resp.sendRedirect(req.getContextPath() + "/app/companies");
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
