package com.darwinruiz.shoplite.controllers;

import com.darwinruiz.shoplite.models.Product;
import com.darwinruiz.shoplite.services.IProductService;
import com.darwinruiz.shoplite.services.impl.ProductService;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "AdminServlet",
        urlPatterns = {"/app/products", "/app/products/new", "/app/products/edit", "/app/products/save", "/app/products/delete"})
public class AdminServlet extends HttpServlet {
    private final IProductService service = new ProductService();
    private static final int PAGE_SIZE = 5;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        if ("/app/products".equals(path)) {
            int page = parse(req.getParameter("page"), 1);
            List<Product> list = service.list(page, PAGE_SIZE);
            req.setAttribute("products", list);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", service.totalPages(PAGE_SIZE));
            req.getRequestDispatcher("/views/products/home.jsp").forward(req, resp);
            return;
        }

        if ("/app/products/new".equals(path)) {
            req.setAttribute("product", new Product());
            req.getRequestDispatcher("/views/products/admin.jsp").forward(req, resp);
            return;
        }

        if ("/app/products/edit".equals(path)) {
            int id = Integer.parseInt(req.getParameter("id"));
            Optional<Product> p = service.getById(id);
            if (p.isEmpty()) {
                resp.sendError(404);
                return;
            }
            req.setAttribute("product", p.get());
            req.getRequestDispatcher("/views/products/admin.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String path = req.getServletPath();

        if ("/app/products/save".equals(path)) {
            Integer id = req.getParameter("id") == null || req.getParameter("id").isBlank() ? null
                    : Integer.parseInt(req.getParameter("id"));
            String name = req.getParameter("name");
            BigDecimal price = new BigDecimal(req.getParameter("price"));
            Integer stock = Integer.parseInt(req.getParameter("stock"));

            Product p = new Product(id, name, price, stock);
            service.save(p);
            resp.sendRedirect(req.getContextPath() + "/app/products");
            return;
        }

        if ("/app/products/delete".equals(path)) {
            int id = Integer.parseInt(req.getParameter("id"));
            service.delete(id);
            resp.sendRedirect(req.getContextPath() + "/app/products");
        }
    }

    private int parse(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return def;
        }
    }
}