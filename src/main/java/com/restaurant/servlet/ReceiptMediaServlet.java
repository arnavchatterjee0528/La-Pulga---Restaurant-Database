package com.restaurant.servlet;

import com.restaurant.dao.OrderDao;
import com.restaurant.model.OrderReceipt;
import com.restaurant.service.SmsService;
import com.restaurant.util.ReceiptImageRenderer;
import com.restaurant.util.ReceiptMediaToken;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Signed PNG receipt for Twilio MMS {@code MediaUrl} (must be reachable on the public internet).
 */
@WebServlet(name = "ReceiptMediaServlet", urlPatterns = "/orders/receipt-media")
public class ReceiptMediaServlet extends HttpServlet {

    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String secret = SmsService.getMediaSharedSecret();
        if (secret.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String rawId = req.getParameter("orderId");
        String token = req.getParameter("t");
        if (rawId == null || rawId.isBlank() || token == null || token.isBlank()) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        int orderId;
        try {
            orderId = Integer.parseInt(rawId.trim());
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if (!ReceiptMediaToken.valid(orderId, token.trim(), secret)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        try {
            Optional<OrderReceipt> receipt = orderDao.findReceiptByOrderId(orderId);
            if (!receipt.isPresent()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] png = ReceiptImageRenderer.renderPng(receipt.get());
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("image/png");
            resp.setHeader("Cache-Control", "private, max-age=300");
            if (wantsDownload(req)) {
                resp.setHeader(
                        "Content-Disposition",
                        "attachment; filename=\"bill-order-" + orderId + ".png\"");
            }
            resp.setContentLength(png.length);
            resp.getOutputStream().write(png);
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private static boolean wantsDownload(HttpServletRequest req) {
        String d = req.getParameter("download");
        if (d == null) {
            return false;
        }
        d = d.trim();
        return "1".equals(d) || "true".equalsIgnoreCase(d) || "yes".equalsIgnoreCase(d);
    }
}
