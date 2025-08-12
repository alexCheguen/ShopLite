package com.darwinruiz.shoplite.filters;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Requisito: bloquear todo lo no público si no existe una sesión con auth=true.
 */
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest r = (HttpServletRequest) req;
        HttpServletResponse p = (HttpServletResponse) res;

        String uri = r.getRequestURI();
        String path = uri.substring(r.getContextPath().length());
        /*Verificar si la URI solicitada corresponde a una página pública (index.jsp, login.jsp, /auth/login, /).*/
        boolean esPublica =
                path.equals("/") ||
                        path.equals("/index.jsp") ||
                        path.equals("/login.jsp") ||
                        path.equals("/auth/login");
        /*Si la página es pública, permitir el acceso.*/
        if (path.startsWith("/static/") || path.startsWith("/assets/") || path.contains("css") || path.contains("js") || path.contains("images")) {
            chain.doFilter(req, res);
            return;
        }

        if (esPublica) {
            chain.doFilter(req, res);
            return;
        }

        /*Si es privada, validar que exista una sesión con el atributo auth en true.*/
        HttpSession session = r.getSession(false);
        Object auth = (session != null) ? session.getAttribute("auth") : null;
        boolean autenticado = (auth instanceof Boolean && (Boolean) auth);

        /*Si no cumple, redirigir a login.jsp.*/
        if (autenticado) {
            chain.doFilter(req, res);
        } else {
            p.sendRedirect(r.getContextPath() + "/login.jsp");
        }
    }
}