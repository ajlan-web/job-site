package com.jobsite.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Hashtag helpers for Thoughts. */
public class HashtagUtil {
    // '#' must not be part of an HTML entity like &#39; (so no '&' or word char before it)
    private static final Pattern TAG = Pattern.compile("(?<![&\\w])#([A-Za-z0-9_]{2,30})");

    /** "Learning #Java and #sql #java" -> [java, sql]  (lowercase, unique, max 5) */
    public static List<String> extract(String text) {
        Set<String> set = new LinkedHashSet<>();
        Matcher m = TAG.matcher(text == null ? "" : text);
        while (m.find() && set.size() < 5) set.add(m.group(1).toLowerCase());
        return new ArrayList<>(set);
    }

    /** [java, sql] -> ",java,sql,"  (stored in DB so that a search for ",java," never matches "javascript") */
    public static String toColumn(List<String> tags) {
        return tags.isEmpty() ? "" : "," + String.join(",", tags) + ",";
    }

    public static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Safe HTML: everything is escaped first, then #tags become links to /feed?tag=... */
    public static String toHtml(String text) {
        String safe = escape(text == null ? "" : text);
        return TAG.matcher(safe).replaceAll(mr -> {
            String tag = mr.group(1);
            return Matcher.quoteReplacement("<a class=\"hashtag\" href=\"/feed?tag=" + tag.toLowerCase() + "\">#" + tag + "</a>");
        });
    }
}
