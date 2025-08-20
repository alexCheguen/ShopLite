package com.darwinruiz.shoplite.filters;


import com.darwinruiz.shoplite.models.User;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import java.io.IOException;

@WebFilter(filterName = "AdminFilter", urlPatterns = {"/app/users/*"})
public class AdminFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpSession session = req.getSession(false);
        User u = (User) (session != null ? session.getAttribute("user") : null);

        if (u == null || !"ADMIN".equals(u.getRole())) {
            req.getRequestDispatcher("/views/403.jsp").forward(req, response);
            return;
        }
        chain.doFilter(request, response);
    }
}
