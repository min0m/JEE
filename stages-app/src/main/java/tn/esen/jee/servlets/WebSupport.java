package tn.esen.jee.servlets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import tn.esen.jee.model.AppUser;

public final class WebSupport {
    private WebSupport() {}

    public static AppUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (AppUser) session.getAttribute("currentUser");
    }

    public static void flash(HttpServletRequest request, String message, boolean error) {
        HttpSession session = request.getSession();
        session.setAttribute("flashMessage", message);
        session.setAttribute("flashError", error);
    }

    public static Long parameterId(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
