package com.restaurant.servlet;

import com.restaurant.dao.CustomerDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import com.restaurant.util.SqlUtil;

import java.sql.SQLException;

/**
 * Customer CRUD: list (GET), create/update/delete (POST).
 */
@WebServlet(name = "CustomerServlet", urlPatterns = "/customers")
public class CustomerServlet extends HttpServlet {

    private final CustomerDao customerDao = new CustomerDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("customers", customerDao.findAll());
        } catch (SQLException e) {
            req.setAttribute("dbError", "Could not load customers: " + e.getMessage());
        }
        req.getRequestDispatcher("/jsp/customers.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "create";
        }

        String ctx = req.getContextPath();
        try {
            switch (action) {
                case "create":
                    handleCreate(req);
                    resp.sendRedirect(ctx + "/customers?msg=customer_saved");
                    return;
                case "update":
                    handleUpdate(req);
                    resp.sendRedirect(ctx + "/customers?msg=customer_updated");
                    return;
                case "delete":
                    customerDao.delete(Integer.parseInt(req.getParameter("customerId")));
                    resp.sendRedirect(ctx + "/customers?msg=customer_deleted");
                    return;
                default:
                    resp.sendRedirect(ctx + "/customers?err=unknown_action");
                    return;
            }
        } catch (IllegalArgumentException e) {
            resp.sendRedirect(ctx + "/customers?err=customer_invalid");
        } catch (SQLException e) {
            if (SqlUtil.isForeignKeyViolation(e)) {
                resp.sendRedirect(ctx + "/customers?err=customer_fk");
            } else {
                resp.sendRedirect(ctx + "/customers?err=customer_db");
            }
        } catch (Exception e) {
            resp.sendRedirect(ctx + "/customers?err=customer_db");
        }
    }

    private void handleCreate(HttpServletRequest req) throws SQLException {
        String name = req.getParameter("name");
        String phone = req.getParameter("phone");
        validateNamePhone(name, phone);
        customerDao.insert(name.trim(), phone.trim());
    }

    private void handleUpdate(HttpServletRequest req) throws SQLException {
        int id = Integer.parseInt(req.getParameter("customerId"));
        String name = req.getParameter("name");
        String phone = req.getParameter("phone");
        validateNamePhone(name, phone);
        customerDao.update(id, name.trim(), phone.trim());
    }

    private static void validateNamePhone(String name, String phone) {
        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Missing name/phone");
        }
    }
}
