package com.restaurant.service;

import com.restaurant.model.OrderReceipt;
import com.restaurant.util.ReceiptMediaToken;

import javax.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

/**
 * Optional Twilio SMS; builds {@code sms:} URIs for client fallback when Twilio is off or fails.
 */
public final class SmsService {

    private static final String RESOURCE = "sms.properties";
    private static final String LOCAL_RESOURCE = "sms.local.properties";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    private SmsService() {
    }

    public static final class SendResult {
        public final boolean sentViaTwilio;
        public final String message;
        public final String fallbackSmsUri;

        public SendResult(boolean sentViaTwilio, String message, String fallbackSmsUri) {
            this.sentViaTwilio = sentViaTwilio;
            this.message = message;
            this.fallbackSmsUri = fallbackSmsUri;
        }
    }

    public static boolean isAutoAfterOrder() {
        return "true".equalsIgnoreCase(readProps().getProperty("sms.autoAfterOrder", "false").trim());
    }

    public static boolean isTwilioConfigured() {
        if (!"true".equalsIgnoreCase(readProps().getProperty("sms.enabled", "false").trim())) {
            return false;
        }
        Properties p = readProps();
        return !p.getProperty("sms.twilio.accountSid", "").trim().isEmpty()
                && !p.getProperty("sms.twilio.authToken", "").trim().isEmpty()
                && !p.getProperty("sms.twilio.from", "").trim().isEmpty();
    }

    /** Shared secret for signed receipt PNG URLs ({@code /orders/receipt-media}). */
    public static String getMediaSharedSecret() {
        return readProps().getProperty("sms.mediaSharedSecret", "").trim();
    }

    public static boolean isMmsReceiptImageEnabled() {
        return "true".equalsIgnoreCase(readProps().getProperty("sms.mmsReceiptImage", "false").trim());
    }

    /**
     * Signed PNG URL for {@code /orders/receipt-media}. Uses {@code sms.publicBaseUrl} when set; otherwise
     * derives an {@code https} base from {@code HttpServletRequest} (ngrok / reverse proxy headers).
     */
    public static Optional<String> receiptMediaUrlForOrder(int orderId) {
        return receiptMediaUrlForOrder(orderId, null);
    }

    public static Optional<String> receiptMediaUrlForOrder(int orderId, HttpServletRequest httpReq) {
        String base = readProps().getProperty("sms.publicBaseUrl", "").trim();
        if (!base.isEmpty()) {
            while (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
            if (!base.toLowerCase(Locale.ROOT).startsWith("https://")) {
                return Optional.empty();
            }
            return signedReceiptMediaUrl(base, orderId);
        }
        return resolveHttpsBaseFromRequest(httpReq).flatMap(b -> signedReceiptMediaUrl(b, orderId));
    }

    private static Optional<String> signedReceiptMediaUrl(String baseHttpsNoTrailingSlash, int orderId) {
        String secret = getMediaSharedSecret();
        if (secret.isEmpty()) {
            return Optional.empty();
        }
        if (baseHttpsNoTrailingSlash == null
                || baseHttpsNoTrailingSlash.isBlank()
                || !baseHttpsNoTrailingSlash.toLowerCase(Locale.ROOT).startsWith("https://")) {
            return Optional.empty();
        }
        String tok = ReceiptMediaToken.sign(orderId, secret);
        if (tok.isEmpty()) {
            return Optional.empty();
        }
        String url = baseHttpsNoTrailingSlash
                + "/orders/receipt-media?orderId="
                + orderId
                + "&t="
                + URLEncoder.encode(tok, StandardCharsets.UTF_8);
        return Optional.of(url);
    }

    private static Optional<String> resolveHttpsBaseFromRequest(HttpServletRequest req) {
        if (req == null) {
            return Optional.empty();
        }
        String fwdProto = trimToNull(req.getHeader("X-Forwarded-Proto"));
        String fwdSsl = trimToNull(req.getHeader("X-Forwarded-Ssl"));
        String scheme = req.getScheme();
        boolean https = "https".equalsIgnoreCase(fwdProto)
                || "on".equalsIgnoreCase(fwdSsl)
                || "https".equalsIgnoreCase(scheme);
        if (!https) {
            return Optional.empty();
        }
        String host = trimToNull(req.getHeader("X-Forwarded-Host"));
        if (host == null) {
            host = trimToNull(req.getHeader("Host"));
        }
        if (host == null) {
            return Optional.empty();
        }
        int comma = host.indexOf(',');
        if (comma > 0) {
            host = host.substring(0, comma).trim();
        }
        host = stripDefaultHttpsPort(host);
        String ctx = req.getContextPath() == null ? "" : req.getContextPath();
        String base = "https://" + host + ctx;
        while (base.endsWith("/") && base.length() > "https://".length()) {
            base = base.substring(0, base.length() - 1);
        }
        return Optional.of(base);
    }

    private static String trimToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String stripDefaultHttpsPort(String host) {
        if (host.endsWith(":443")) {
            return host.substring(0, host.length() - 4);
        }
        return host;
    }

    /**
     * Sends receipt summary via Twilio when configured; always computes {@code fallbackSmsUri} when phone is present.
     */
    public static SendResult sendReceiptSms(OrderReceipt receipt) {
        return sendReceiptSms(receipt, null);
    }

    /**
     * Same as {@link #sendReceiptSms(OrderReceipt)} but uses the browser request to build receipt image URLs when
     * {@code sms.publicBaseUrl} is unset (e.g. HTTPS via ngrok).
     */
    public static SendResult sendReceiptSms(OrderReceipt receipt, HttpServletRequest httpReq) {
        String defaultCc = readProps().getProperty("sms.defaultCountry", "91").trim();
        if (defaultCc.isEmpty()) {
            defaultCc = "91";
        }
        Optional<String> to = normalizeToE164(receipt.getCustomerPhone(), defaultCc);
        String body = buildSmsBody(receipt, httpReq);
        String bodyForDeviceUri = truncateForSmsUri(body, 1200);
        String fallback = to.map(t -> buildSmsUri(t, bodyForDeviceUri)).orElse(null);

        if (!to.isPresent()) {
            return new SendResult(false, "Customer phone is missing or invalid.", fallback);
        }
        if (!isTwilioConfigured()) {
            return new SendResult(false, "SMS provider not configured; use device SMS.", fallback);
        }
        Properties p = readProps();
        String sid = p.getProperty("sms.twilio.accountSid", "").trim();
        String token = p.getProperty("sms.twilio.authToken", "").trim();
        String from = p.getProperty("sms.twilio.from", "").trim();
        Optional<String> mms = Optional.empty();
        if (isMmsReceiptImageEnabled()) {
            mms = receiptMediaUrlForOrder(receipt.getOrderId(), httpReq);
        }
        try {
            HttpResponse<String> res = postTwilioMessage(sid, token, from, to.get(), body, mms.orElse(null));
            int status = res.statusCode();
            if (status >= 200 && status < 300) {
                return new SendResult(true, "SMS sent.", fallback);
            }
            String detail = res.body();
            if (detail != null) {
                detail = detail.replace('\n', ' ').trim();
                if (detail.length() > 240) {
                    detail = detail.substring(0, 240) + "...";
                }
            }
            String msg = "SMS provider returned HTTP " + status + ".";
            if (detail != null && !detail.isEmpty()) {
                msg = msg + " " + detail;
            }
            return new SendResult(false, msg, fallback);
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return new SendResult(false, "SMS send failed: " + e.getMessage(), fallback);
        }
    }

    public static String buildSmsBody(OrderReceipt r) {
        return buildSmsBody(r, null);
    }

    public static String buildSmsBody(OrderReceipt r, HttpServletRequest httpReq) {
        String total = r.getTotalAmount() == null ? "0" : r.getTotalAmount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        StringBuilder sb = new StringBuilder(220);
        sb.append("Restaurant Mgmt - Order #").append(r.getOrderId()).append(", Bill #").append(r.getBillId());
        sb.append("\nTotal INR ").append(total);
        sb.append("\nThank you for dining with us!");
        receiptMediaUrlForOrder(r.getOrderId(), httpReq)
                .ifPresent(u -> sb.append("\nDownload bill image: ").append(u).append("&download=1"));
        return sb.toString();
    }

    static Optional<String> normalizeToE164(String raw, String defaultCountryDigits) {
        if (raw == null) {
            return Optional.empty();
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return Optional.empty();
        }
        if (s.startsWith("+")) {
            String digits = digitsOnly(s.substring(1));
            if (digits.length() < 8 || digits.length() > 15) {
                return Optional.empty();
            }
            return Optional.of("+" + digits);
        }
        String digits = digitsOnly(s);
        while (digits.length() > 1 && digits.charAt(0) == '0') {
            digits = digits.substring(1);
        }
        if (digits.isEmpty()) {
            return Optional.empty();
        }
        if (digits.length() == 10 && defaultCountryDigits.matches("\\d+")) {
            return Optional.of("+" + defaultCountryDigits + digits);
        }
        if (digits.length() >= 11 && digits.startsWith(defaultCountryDigits) && defaultCountryDigits.matches("\\d+")) {
            return Optional.of("+" + digits);
        }
        if (digits.length() >= 8 && digits.length() <= 15) {
            return Optional.of("+" + digits);
        }
        return Optional.empty();
    }

    private static String digitsOnly(String s) {
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                b.append(c);
            }
        }
        return b.toString();
    }

    static String buildSmsUri(String e164To, String body) {
        String q = "body=" + encodeUriQuery(body);
        if (e164To != null && e164To.startsWith("+")) {
            return "sms:" + e164To + "?" + q;
        }
        String digits = e164To == null ? "" : digitsOnly(e164To);
        return digits.isEmpty() ? ("sms:?body=" + encodeUriQuery(body)) : ("sms:+" + digits + "?" + q);
    }

    private static String encodeUriQuery(String s) {
        try {
            return URLEncoder.encode(s, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (Exception e) {
            return "";
        }
    }

    private static HttpResponse<String> postTwilioMessage(
            String accountSid, String authToken, String from, String to, String body, String mediaUrl)
            throws IOException, InterruptedException {
        String auth = Base64.getEncoder().encodeToString((accountSid + ":" + authToken).getBytes(StandardCharsets.UTF_8));
        String form = "To=" + formEncode(to)
                + "&From=" + formEncode(from)
                + "&Body=" + formEncode(body);
        if (mediaUrl != null && !mediaUrl.isBlank()) {
            form += "&MediaUrl=" + formEncode(mediaUrl);
        }
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://api.twilio.com/2010-04-01/Accounts/" + accountSid + "/Messages.json"))
                .timeout(Duration.ofSeconds(25))
                .header("Authorization", "Basic " + auth)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();
        return HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static String formEncode(String v) {
        return URLEncoder.encode(v == null ? "" : v, StandardCharsets.UTF_8);
    }

    /** Some OS SMS handlers cap {@code sms:} URI length; keep device fallback reliable. */
    private static String truncateForSmsUri(String body, int maxChars) {
        if (body == null || body.length() <= maxChars) {
            return body;
        }
        return body.substring(0, Math.max(0, maxChars - 3)) + "...";
    }

    private static Properties readProps() {
        Properties p = new Properties();
        loadResourceInto(p, RESOURCE);
        loadResourceInto(p, LOCAL_RESOURCE);
        applyEnvironmentOverrides(p);
        return p;
    }

    private static void loadResourceInto(Properties target, String resourceName) {
        try (InputStream in = SmsService.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in != null) {
                target.load(in);
            }
        } catch (IOException ignored) {
            // optional file or missing resource
        }
    }

    /**
     * Lets Docker / hosts set SMS without editing files: same keys as in sms.properties, prefixed for clarity.
     */
    private static void applyEnvironmentOverrides(Properties p) {
        putEnv(p, "SMS_ENABLED", "sms.enabled");
        putEnv(p, "SMS_AUTO_AFTER_ORDER", "sms.autoAfterOrder");
        putEnv(p, "TWILIO_ACCOUNT_SID", "sms.twilio.accountSid");
        putEnv(p, "TWILIO_AUTH_TOKEN", "sms.twilio.authToken");
        putEnv(p, "TWILIO_FROM", "sms.twilio.from");
        putEnv(p, "SMS_DEFAULT_COUNTRY", "sms.defaultCountry");
        putEnv(p, "SMS_PUBLIC_BASE_URL", "sms.publicBaseUrl");
        putEnv(p, "SMS_MEDIA_SHARED_SECRET", "sms.mediaSharedSecret");
        putEnv(p, "SMS_MMS_RECEIPT_IMAGE", "sms.mmsReceiptImage");
    }

    private static void putEnv(Properties p, String envName, String propertyKey) {
        String v = System.getenv(envName);
        if (v != null && !v.isBlank()) {
            p.setProperty(propertyKey, v.trim());
        }
    }
}
