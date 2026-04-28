package com.restaurant.servlet;

import com.restaurant.dao.CustomerDao;
import com.restaurant.dao.InsufficientStockException;
import com.restaurant.dao.MenuDao;
import com.restaurant.dao.OrderDao;
import com.restaurant.model.MenuItem;
import com.restaurant.model.OrderLine;
import com.restaurant.model.OrderReceipt;
import com.restaurant.service.SmsService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.sql.SQLException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Place order (POST), list orders (GET), delete order (POST).
 */
@WebServlet(name = "OrderServlet", urlPatterns = "/orders")
public class OrderServlet extends HttpServlet {

    private final CustomerDao customerDao = new CustomerDao();
    private final MenuDao menuDao = new MenuDao();
    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("customers", customerDao.findAll());
            req.setAttribute("menuItems", menuDao.findAll());
            req.setAttribute("orders", orderDao.findAll());
        } catch (SQLException e) {
            req.setAttribute("dbError", "Could not load orders page: " + e.getMessage());
        }
        req.getRequestDispatcher("/jsp/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "create";
        }

        String ctx = req.getContextPath();
        try {
            if ("delete".equals(action)) {
                orderDao.deleteOrder(Integer.parseInt(req.getParameter("orderId")));
                resp.sendRedirect(ctx + "/orders?msg=order_deleted");
                return;
            }

            if ("create".equals(action)) {
                int customerId = Integer.parseInt(req.getParameter("customerId"));
                List<OrderLine> lines = readLinesFromForm(req);
                if (lines.isEmpty()) {
                    resp.sendRedirect(ctx + "/orders?err=order_empty");
                    return;
                }
                int newOrderId = orderDao.createOrder(customerId, lines);
                maybeSendReceiptSmsAsync(newOrderId);
                resp.sendRedirect(ctx + "/orders?msg=order_placed");
                return;
            }

            resp.sendRedirect(ctx + "/orders?err=unknown_action");
        } catch (IllegalArgumentException e) {
            resp.sendRedirect(ctx + "/orders?err=order_invalid");
        } catch (InsufficientStockException e) {
            String item = URLEncoder.encode(e.getItemName(), StandardCharsets.UTF_8.name());
            resp.sendRedirect(
                    ctx
                            + "/orders?err=order_stock&item="
                            + item
                            + "&requested="
                            + e.getRequestedQty()
                            + "&available="
                            + e.getAvailableQty());
        } catch (SQLException e) {
            resp.sendRedirect(ctx + "/orders?err=order_db");
        }
    }

    /**
     * Reads quantities from parameters named {@code qty_<itemId>} for known menu items.
     */
    private List<OrderLine> readLinesFromForm(HttpServletRequest req) throws SQLException {
        List<OrderLine> lines = new ArrayList<>();
        List<MenuItem> menu = menuDao.findAll();
        for (MenuItem item : menu) {
            String raw = req.getParameter("qty_" + item.getItemId());
            if (raw == null || raw.isBlank()) {
                continue;
            }
            int qty = Integer.parseInt(raw.trim());
            if (qty > 0) {
                lines.add(new OrderLine(item.getItemId(), qty));
            }
        }
        return lines;
    }

    /**
     * Fire-and-forget SMS after placing an order when {@code sms.autoAfterOrder=true} in {@code sms.properties}.
     */
    private static void maybeSendReceiptSmsAsync(int orderId) {
        if (!SmsService.isAutoAfterOrder() || !SmsService.isTwilioConfigured()) {
            return;
        }
        new Thread(() -> {
            try {
                OrderDao dao = new OrderDao();
                Optional<OrderReceipt> rec = dao.findReceiptByOrderId(orderId);
                rec.ifPresent(SmsService::sendReceiptSms);
            } catch (Exception ex) {
                System.err.println("[receipt-sms] order " + orderId + ": " + ex.getMessage());
            }
        }, "receipt-sms-" + orderId).start();
    }
}
