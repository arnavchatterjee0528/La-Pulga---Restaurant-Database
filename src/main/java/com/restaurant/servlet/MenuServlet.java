package com.restaurant.servlet;

import com.restaurant.dao.MenuDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import com.restaurant.util.SqlUtil;

import java.sql.SQLException;

/**
 * Menu CRUD + optional search filter (?q=).
 */
@WebServlet(name = "MenuServlet", urlPatterns = "/menu")
public class MenuServlet extends HttpServlet {

    private final MenuDao menuDao = new MenuDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q");
        try {
            if (q == null || q.isBlank()) {
                req.setAttribute("menuItems", menuDao.findAll());
            } else {
                req.setAttribute("menuItems", menuDao.searchByName(q));
            }
            req.setAttribute("q", q == null ? "" : q);
        } catch (SQLException e) {
            req.setAttribute("dbError", "Could not load menu: " + e.getMessage());
        }
        req.getRequestDispatcher("/jsp/menu.jsp").forward(req, resp);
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
                    resp.sendRedirect(ctx + "/menu?msg=menu_saved");
                    return;
                case "updatePrice":
                    handleUpdatePrice(req);
                    resp.sendRedirect(ctx + "/menu?msg=menu_updated");
                    return;
                case "updateStock":
                    handleUpdateStock(req);
                    resp.sendRedirect(ctx + "/menu?msg=menu_stock_updated");
                    return;
                case "delete":
                    menuDao.delete(Integer.parseInt(req.getParameter("itemId")));
                    resp.sendRedirect(ctx + "/menu?msg=menu_deleted");
                    return;
                default:
                    resp.sendRedirect(ctx + "/menu?err=unknown_action");
                    return;
            }
        } catch (IllegalArgumentException e) {
            resp.sendRedirect(ctx + "/menu?err=menu_invalid");
        } catch (SQLException e) {
            if (SqlUtil.isForeignKeyViolation(e)) {
                resp.sendRedirect(ctx + "/menu?err=menu_fk");
            } else {
                resp.sendRedirect(ctx + "/menu?err=menu_db");
            }
        } catch (Exception e) {
            resp.sendRedirect(ctx + "/menu?err=menu_db");
        }
    }

    private void handleCreate(HttpServletRequest req) throws SQLException {
        String itemName = req.getParameter("itemName");
        BigDecimal price = new BigDecimal(req.getParameter("price"));
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Missing item name");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        menuDao.insert(itemName.trim(), price);
    }

    private void handleUpdatePrice(HttpServletRequest req) throws SQLException {
        int itemId = Integer.parseInt(req.getParameter("itemId"));
        BigDecimal price = new BigDecimal(req.getParameter("price"));
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid price");
        }
        menuDao.updatePrice(itemId, price);
    }

    private void handleUpdateStock(HttpServletRequest req) throws SQLException {
        int itemId = Integer.parseInt(req.getParameter("itemId"));
        int stockQty = Integer.parseInt(req.getParameter("stockQty"));
        if (stockQty < 0) {
            throw new IllegalArgumentException("Invalid stock");
        }
        menuDao.updateStock(itemId, stockQty);
    }
}
