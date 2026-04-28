package com.restaurant.servlet;

import com.restaurant.dao.OrderDao;
import com.restaurant.model.OrderReceipt;
import com.restaurant.model.OrderReceiptLine;
import com.restaurant.util.MenuImageUtil;
import com.restaurant.util.TimeDisplay;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Optional;

/**
 * JSON receipt for one order (used by Orders page bill modal).
 */
@WebServlet(name = "OrderReceiptServlet", urlPatterns = "/orders/receipt")
public class OrderReceiptServlet extends HttpServlet {

    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String rawId = req.getParameter("orderId");
        if (rawId == null || rawId.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "orderId required");
            return;
        }
        int orderId;
        try {
            orderId = Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "invalid orderId");
            return;
        }

        try {
            Optional<OrderReceipt> receipt = orderDao.findReceiptByOrderId(orderId);
            if (!receipt.isPresent()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "order not found");
                return;
            }
            resp.setCharacterEncoding("UTF-8");
            resp.setContentType("application/json;charset=UTF-8");
            PrintWriter w = resp.getWriter();
            w.write(toJson(receipt.get(), req));
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private String toJson(OrderReceipt r, HttpServletRequest req) {
        String ctx = req.getContextPath() == null ? "" : req.getContextPath();
        StringBuilder sb = new StringBuilder(256);
        sb.append('{');
        sb.append("\"orderId\":").append(r.getOrderId()).append(',');
        sb.append("\"billId\":").append(r.getBillId()).append(',');
        sb.append("\"orderDateIst\":");
        appendJsonString(sb, TimeDisplay.formatIst(r.getOrderDate()));
        sb.append(',');
        sb.append("\"orderDate\":");
        appendJsonString(sb, TimeDisplay.toIsoOffsetIst(r.getOrderDate()));
        sb.append(',');
        sb.append("\"customerName\":");
        appendJsonString(sb, r.getCustomerName());
        sb.append(',');
        sb.append("\"customerPhone\":");
        appendJsonString(sb, r.getCustomerPhone());
        sb.append(',');
        sb.append("\"totalAmount\":");
        appendJsonString(sb, r.getTotalAmount().toPlainString());
        sb.append(',');
        sb.append("\"lines\":[");
        boolean first = true;
        for (OrderReceiptLine line : r.getLines()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append('{');
            sb.append("\"itemName\":");
            appendJsonString(sb, line.getItemName());
            sb.append(',');
            sb.append("\"itemImageUrl\":");
            appendJsonString(sb, MenuImageUtil.menuItemImageUrl(getServletContext(), ctx, line.getItemName()));
            sb.append(',');
            sb.append("\"quantity\":").append(line.getQuantity()).append(',');
            sb.append("\"unitPrice\":");
            appendJsonString(sb, line.getUnitPrice().toPlainString());
            sb.append(',');
            sb.append("\"lineTotal\":");
            appendJsonString(sb, line.getLineTotal().toPlainString());
            sb.append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    private static void appendJsonString(StringBuilder sb, String s) {
        sb.append('"');
        if (s == null) {
            sb.append('"');
            return;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        sb.append('"');
    }
}
