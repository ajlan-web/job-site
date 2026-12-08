package com.jobsite.util;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Hindi / English texts. Files: src/main/resources/i18n/messages_en.properties and messages_hi.properties.
 * In a JSP write ${t['nav.home']}. A key missing in Hindi falls back to English, and a key missing
 * everywhere shows the key itself (so a typo is easy to spot on the page).
 */
public class I18n {
    public static final String[] LANGS = {"en", "hi"};
    private static final Map<String, Map<String, String>> CACHE = new HashMap<>();

    public static synchronized Map<String, String> texts(String lang) {
        if (!"hi".equals(lang)) lang = "en";
        return CACHE.computeIfAbsent(lang, I18n::load);
    }

    private static Map<String, String> load(String lang) {
        Map<String, String> en = read("en");
        Map<String, String> own = "en".equals(lang) ? en : read(lang);
        return new HashMap<String, String>(own) {
            @Override public String get(Object key) {
                String v = super.get(key);
                if (v == null) v = en.get(key);
                return v == null ? String.valueOf(key) : v;
            }
        };
    }

    private static Map<String, String> read(String lang) {
        Properties p = new Properties();
        try (InputStream in = I18n.class.getResourceAsStream("/i18n/messages_" + lang + ".properties")) {
            if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (Exception e) { throw new RuntimeException(e); }
        Map<String, String> m = new HashMap<>();
        for (String k : p.stringPropertyNames()) m.put(k, p.getProperty(k));
        return m;
    }
}
