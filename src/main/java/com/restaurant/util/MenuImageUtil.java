package com.restaurant.util;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.jsp.PageContext;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Resolves menu item images under {@code /images/}. Tries, in order:
 * <ol>
 *   <li>Exact DB name + extension (e.g. {@code Margherita Pizza.webp})</li>
 *   <li>URL-style slug: lower case, spaces to hyphens (e.g. {@code house-salad.jpg}, {@code pesto-pasta.jpg})</li>
 *   <li>Hyphenated word caps (e.g. {@code Mutton-Biryani.webp} from {@code Mutton Biryani})</li>
 * </ol>
 */
public final class MenuImageUtil {

    private static final String[] EXTENSIONS = {"webp", "jpg", "jpeg", "png", "gif", "svg"};
    private static final String PLACEHOLDER = "/images/menu-placeholder.svg";

    private MenuImageUtil() {
    }

    public static String menuItemImageUrl(PageContext pageContext, String itemName) {
        if (pageContext == null) {
            return ncp(null) + PLACEHOLDER;
        }
        HttpServletRequest req = (HttpServletRequest) pageContext.getRequest();
        String ctx = req.getContextPath();
        return menuItemImageUrl(pageContext.getServletContext(), ctx, itemName);
    }

    public static String menuItemImageUrl(ServletContext servletContext, String contextPath, String itemName) {
        if (servletContext == null) {
            return ncp(contextPath) + PLACEHOLDER;
        }
        String ctx = ncp(contextPath);
        if (itemName == null || itemName.isBlank()) {
            return ctx + PLACEHOLDER;
        }
        String trimmed = itemName.trim();
        if (trimmed.indexOf('/') >= 0 || trimmed.indexOf('\\') >= 0 || trimmed.contains("..")) {
            return ctx + PLACEHOLDER;
        }
        Optional<ResolvedImage> found = resolve(servletContext, trimmed);
        if (!found.isPresent()) {
            return ctx + PLACEHOLDER;
        }
        ResolvedImage r = found.get();
        return ctx + "/images/" + encodePathFileName(r.baseName) + "." + r.extension;
    }

    private static Optional<ResolvedImage> resolve(ServletContext sc, String trimmed) {
        for (String base : candidateBaseNames(trimmed)) {
            for (String ext : EXTENSIONS) {
                String webPath = "/images/" + base + "." + ext;
                try {
                    if (sc.getResource(webPath) != null) {
                        return Optional.of(new ResolvedImage(base, ext));
                    }
                } catch (Exception ignored) {
                    // next
                }
            }
        }
        return Optional.empty();
    }

    private static List<String> candidateBaseNames(String trimmed) {
        LinkedHashSet<String> set = new LinkedHashSet<>();
        set.add(trimmed);
        String slug = slugify(trimmed);
        if (!slug.isEmpty()) {
            set.add(slug);
        }
        String hyphenCaps = hyphenWordCaps(trimmed);
        if (!hyphenCaps.isEmpty()) {
            set.add(hyphenCaps);
        }
        return new ArrayList<>(set);
    }

    /** Lowercase, spaces and underscores to single {@code -}, drop other punctuation. */
    static String slugify(String name) {
        if (name == null) {
            return "";
        }
        String s = name.trim().toLowerCase(Locale.ROOT);
        s = s.replaceAll("[\\s_]+", "-");
        s = s.replaceAll("[^a-z0-9\\-]+", "-");
        s = s.replaceAll("-+", "-");
        if (s.startsWith("-")) {
            s = s.substring(1);
        }
        if (s.endsWith("-")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    /** {@code Mutton Biryani} or {@code Mutton-Biryani} → {@code Mutton-Biryani} (matches {@code Mutton-Biryani.webp}). */
    static String hyphenWordCaps(String name) {
        if (name == null || name.isBlank()) {
            return "";
        }
        String[] parts = name.trim().split("[\\s_-]+");
        StringBuilder b = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) {
                continue;
            }
            if (b.length() > 0) {
                b.append('-');
            }
            b.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) {
                b.append(p.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return b.toString();
    }

    private static String ncp(String contextPath) {
        return contextPath == null ? "" : contextPath;
    }

    private static String encodePathFileName(String name) {
        try {
            return URLEncoder.encode(name, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            return name.replace(" ", "%20");
        }
    }

    private static final class ResolvedImage {
        final String baseName;
        final String extension;

        ResolvedImage(String baseName, String extension) {
            this.baseName = baseName;
            this.extension = extension;
        }
    }
}
