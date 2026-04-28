package com.restaurant.servlet;

import com.restaurant.dao.OrderDao;
import com.restaurant.model.OrderReceipt;
import com.restaurant.service.SmsService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.Optional;

/**
 * POST {@code orderId} — send receipt summary SMS via Twilio when configured, or return {@code fallbackSmsUri}.
 */
@WebServlet(name = "ReceiptSmsServlet", urlPatterns = "/orders/receipt-sms")
public class ReceiptSmsServlet extends HttpServlet {

    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String rawId = req.getParameter("orderId");
        if (rawId == null || rawId.isBlank()) {
            writeJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "orderId required");
            return;
        }
        int orderId;
        try {
            orderId = Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            writeJsonError(resp, HttpServletResponse.SC_BAD_REQUEST, "invalid orderId");
            return;
        }

        try {
            Optional<OrderReceipt> receipt = orderDao.findReceiptByOrderId(orderId);
            if (!receipt.isPresent()) {
                writeJsonError(resp, HttpServletResponse.SC_NOT_FOUND, "order not found");
                return;
            }
            SmsService.SendResult result = SmsService.sendReceiptSms(receipt.get(), req);
            resp.setCharacterEncoding("UTF-8");
            resp.setContentType("application/json;charset=UTF-8");
            PrintWriter w = resp.getWriter();
            w.write(toJson(orderId, result));
        } catch (SQLException e) {
            writeJsonError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    private static void writeJsonError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        resp.setCharacterEncoding("UTF-8");
        resp.setContentType("application/json;charset=UTF-8");
        StringBuilder sb = new StringBuilder(80);
        sb.append("{\"error\":true,\"sent\":false,\"fallbackSmsUri\":null,");
        appendJsonKeyString(sb, "message", message == null ? "" : message);
        sb.append('}');
        PrintWriter w = resp.getWriter();
        w.write(sb.toString());
    }

    private static String toJson(int orderId, SmsService.SendResult r) {
        StringBuilder sb = new StringBuilder(128);
        sb.append('{');
        sb.append("\"orderId\":").append(orderId).append(',');
        sb.append("\"sent\":").append(r.sentViaTwilio).append(',');
        appendJsonKeyString(sb, "message", r.message);
        sb.append(',');
        sb.append("\"fallbackSmsUri\":");
        if (r.fallbackSmsUri == null) {
            sb.append("null");
        } else {
            appendJsonString(sb, r.fallbackSmsUri);
        }
        sb.append('}');
        return sb.toString();
    }

    private static void appendJsonKeyString(StringBuilder sb, String key, String value) {
        appendJsonString(sb, key);
        sb.append(':');
        appendJsonString(sb, value);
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
