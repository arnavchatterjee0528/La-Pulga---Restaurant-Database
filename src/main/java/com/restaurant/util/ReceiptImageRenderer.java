package com.restaurant.util;

import com.restaurant.model.OrderReceipt;
import com.restaurant.model.OrderReceiptLine;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.RoundingMode;

/**
 * Renders a receipt as a PNG for MMS / Twilio {@code MediaUrl} (and optional sharing).
 */
public final class ReceiptImageRenderer {

    private static final int WIDTH = 440;
    private static final int MARGIN_X = 22;
    private static final int HEADER_H = 118;

    private ReceiptImageRenderer() {
    }

    public static byte[] renderPng(OrderReceipt r) throws IOException {
        int lineCount = r.getLines().size();
        int bodyStart = HEADER_H;
        int y = bodyStart + 26;
        int bodyH = 28 + 72 + lineCount * 34 + 56 + 52 + 56 + 40;
        int height = Math.max(420, bodyStart + bodyH);

        BufferedImage img = new BufferedImage(WIDTH, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, height);

        float[] fr = {0f, 1f};
        Color[] colors = {new Color(193, 122, 79), new Color(232, 212, 188)};
        g.setPaint(new LinearGradientPaint(
                new Point2D.Float(0, 0),
                new Point2D.Float(0, HEADER_H),
                fr,
                colors));
        g.fillRect(0, 0, WIDTH, HEADER_H);

        BufferedImage brandLogo = loadBrandLogo();
        int dividerY = 96;
        if (brandLogo != null) {
            int maxLogoW = WIDTH - 2 * MARGIN_X;
            int maxLogoH = 68;
            double sc =
                    Math.min(maxLogoW / (double) brandLogo.getWidth(), maxLogoH / (double) brandLogo.getHeight());
            int nw = (int) Math.round(brandLogo.getWidth() * sc);
            int nh = (int) Math.round(brandLogo.getHeight() * sc);
            int lx = (WIDTH - nw) / 2;
            int ly = 14;
            drawScaledImage(g, brandLogo, lx, ly, nw, nh);
            dividerY = Math.min(HEADER_H - 26, ly + nh + 10);
        } else {
            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            drawCentered(g, "La Pulga", WIDTH / 2, 38);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
            drawCentered(g, "Restaurant", WIDTH / 2, 64);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 9));
            g.setColor(new Color(255, 255, 255, 235));
            drawCentered(g, "RESTAURANT", WIDTH / 2, 84);
        }
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1f));
        g.drawLine(MARGIN_X, dividerY, WIDTH - MARGIN_X, dividerY);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 8));
        drawCentered(g, "BILL RECEIPT", WIDTH / 2, dividerY + 14);

        g.setColor(new Color(31, 26, 20));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        y = bodyStart + 18;
        y = drawRow(g, "# ORDER #", String.valueOf(r.getOrderId()), y);
        y = drawRow(g, "# BILL #", String.valueOf(r.getBillId()), y);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        String when = TimeDisplay.formatIst(r.getOrderDate());
        y = drawRow(g, "DATE", when, y);
        y += 6;
        y = drawDashedLine(g, y);
        y += 10;

        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 8));
        g.setColor(new Color(138, 123, 108));
        g.drawString("CUSTOMER", MARGIN_X, y);
        y += 18;
        g.setColor(new Color(31, 26, 20));
        g.setFont(new Font(Font.SERIF, Font.BOLD, 17));
        String name = r.getCustomerName() == null ? "" : r.getCustomerName();
        y = drawWrapped(g, name, MARGIN_X, y, WIDTH - 2 * MARGIN_X, 22);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(new Color(90, 80, 70));
        String phone = r.getCustomerPhone() == null ? "" : r.getCustomerPhone();
        g.drawString(phone, MARGIN_X, y);
        y += 28;

        y = drawDashedLine(g, y);
        y += 12;
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 8));
        g.setColor(new Color(138, 123, 108));
        g.drawString("ITEMS ORDERED", MARGIN_X, y);
        y += 20;

        g.setColor(new Color(31, 26, 20));
        for (OrderReceiptLine line : r.getLines()) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            String item = truncate(line.getItemName(), 28);
            String amt = "INR " + line.getLineTotal().setScale(2, RoundingMode.HALF_UP).toPlainString();
            FontMetrics fm = g.getFontMetrics();
            g.drawString(item, MARGIN_X, y);
            g.drawString(amt, WIDTH - MARGIN_X - fm.stringWidth(amt), y);
            y += 16;
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            String sub = line.getQuantity() + " x INR "
                    + line.getUnitPrice().setScale(2, RoundingMode.HALF_UP).toPlainString();
            g.setColor(new Color(110, 100, 90));
            g.drawString(sub, MARGIN_X, y);
            g.setColor(new Color(31, 26, 20));
            y += 22;
        }

        y += 4;
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(31, 26, 20));
        g.drawLine(MARGIN_X, y, WIDTH - MARGIN_X, y);
        y += 22;
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        g.drawString("TOTAL", MARGIN_X, y);
        String tot = "INR " + r.getTotalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        g.setColor(new Color(193, 122, 79));
        FontMetrics fmT = g.getFontMetrics();
        g.drawString(tot, WIDTH - MARGIN_X - fmT.stringWidth(tot), y + 2);
        y += 36;

        y = drawDashedLine(g, y);
        y += 18;
        g.setColor(new Color(90, 80, 70));
        g.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 12));
        drawCentered(g, "Thank you for dining with us!", WIDTH / 2, y);
        y += 22;
        if (brandLogo != null) {
            int fh = 26;
            double sc = fh / (double) brandLogo.getHeight();
            int fw = (int) Math.round(brandLogo.getWidth() * sc);
            int fx = (WIDTH - fw) / 2;
            drawScaledImage(g, brandLogo, fx, y - fh + 4, fw, fh);
        } else {
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            drawCentered(g, "La Pulga", WIDTH / 2, y);
        }

        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }

    private static BufferedImage loadBrandLogo() {
        try (InputStream in =
                ReceiptImageRenderer.class.getResourceAsStream("/brand/la-pulga-white-logo.png")) {
            if (in == null) {
                return null;
            }
            return ImageIO.read(in);
        } catch (IOException e) {
            return null;
        }
    }

    private static void drawScaledImage(Graphics2D g, BufferedImage src, int x, int y, int w, int h) {
        if (src == null || w <= 0 || h <= 0) {
            return;
        }
        BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sg = scaled.createGraphics();
        sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        sg.drawImage(src, 0, 0, w, h, null);
        sg.dispose();
        g.drawImage(scaled, x, y, null);
    }

    private static int drawRow(Graphics2D g, String label, String value, int y) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 8));
        g.setColor(new Color(138, 123, 108));
        g.drawString(label, MARGIN_X, y);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        g.setColor(new Color(31, 26, 20));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(value, WIDTH - MARGIN_X - fm.stringWidth(value), y);
        return y + 20;
    }

    private static int drawDashedLine(Graphics2D g, int y) {
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[] {4, 4}, 0));
        g.setColor(new Color(180, 170, 155));
        g.drawLine(MARGIN_X, y, WIDTH - MARGIN_X, y);
        g.setStroke(new BasicStroke(1f));
        return y + 4;
    }

    private static void drawCentered(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private static int drawWrapped(Graphics2D g, String text, int x, int y, int maxW, int lineH) {
        if (text == null || text.isEmpty()) {
            return y;
        }
        FontMetrics fm = g.getFontMetrics();
        String[] words = text.split("\\s+");
        StringBuilder line = new StringBuilder();
        int cy = y;
        for (String w : words) {
            String trial = line.length() == 0 ? w : line + " " + w;
            if (fm.stringWidth(trial) <= maxW) {
                line = new StringBuilder(trial);
            } else {
                if (line.length() > 0) {
                    g.drawString(line.toString(), x, cy);
                    cy += lineH;
                    line = new StringBuilder(w);
                } else {
                    g.drawString(truncate(w, 40), x, cy);
                    cy += lineH;
                }
            }
        }
        if (line.length() > 0) {
            g.drawString(line.toString(), x, cy);
            cy += lineH;
        }
        return cy;
    }

    private static String truncate(String s, int maxChars) {
        if (s == null) {
            return "";
        }
        if (s.length() <= maxChars) {
            return s;
        }
        return s.substring(0, maxChars - 3) + "...";
    }
}
