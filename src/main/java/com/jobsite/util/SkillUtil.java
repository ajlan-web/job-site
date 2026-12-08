package com.jobsite.util;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Helper for comma separated skills + skill match % (single place, so it is easy to upgrade later). */
public class SkillUtil {

    /** "java ,  SQL,,Java" -> ["java", "SQL"]  (trimmed, no empty, no duplicates, original spelling kept) */
    public static List<String> split(String csv) {
        List<String> out = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        if (csv == null) return out;
        for (String p : csv.split(",")) {
            String s = p.trim();
            if (s.isEmpty()) continue;
            if (seen.add(s.toLowerCase())) out.add(s);
        }
        return out;
    }

    /** "java ,  SQL,,Java" -> "java, SQL" */
    public static String normalize(String csv) {
        return String.join(", ", split(csv));
    }

    private static Set<String> lowerSet(String csv) {
        Set<String> set = new LinkedHashSet<>();
        for (String s : split(csv)) set.add(s.toLowerCase());
        return set;
    }

    /** Required skills (original spelling) that the student has. */
    public static List<String> matched(String studentSkills, String requiredSkills) {
        Set<String> have = lowerSet(studentSkills);
        List<String> out = new ArrayList<>();
        for (String r : split(requiredSkills)) if (have.contains(r.toLowerCase())) out.add(r);
        return out;
    }

    /** Required skills (original spelling) that the student does NOT have. */
    public static List<String> missing(String studentSkills, String requiredSkills) {
        Set<String> have = lowerSet(studentSkills);
        List<String> out = new ArrayList<>();
        for (String r : split(requiredSkills)) if (!have.contains(r.toLowerCase())) out.add(r);
        return out;
    }

    /** Skill match % = (required skills student has / total required skills) * 100 */
    public static int matchPercent(String studentSkills, String requiredSkills) {
        int total = split(requiredSkills).size();
        if (total == 0) return 0;
        return Math.round(matched(studentSkills, requiredSkills).size() * 100f / total);
    }
}
