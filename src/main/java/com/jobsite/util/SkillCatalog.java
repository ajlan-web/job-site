package com.jobsite.util;

import java.util.*;

/** Fixed lists of job roles and skills. Users PICK from these (no typing), so spelling never breaks the match. */
public class SkillCatalog {

    /** category -> skills (this is what the checkboxes show) */
    public static final Map<String, List<String>> SKILLS = new LinkedHashMap<>();
    /** group -> job roles (this is what the job title dropdown shows) */
    public static final Map<String, List<String>> ROLES = new LinkedHashMap<>();

    static {
        SKILLS.put("Programming", Arrays.asList("Java", "Python", "C", "C++", "JavaScript", "TypeScript", "PHP", "Kotlin", "Go"));
        SKILLS.put("Web Development", Arrays.asList("HTML", "CSS", "Bootstrap", "React", "Angular", "Node.js", "Spring Boot", "JSP/Servlets", "REST API"));
        SKILLS.put("Database", Arrays.asList("SQL", "MySQL", "PostgreSQL", "MongoDB", "Oracle"));
        SKILLS.put("Data & AI", Arrays.asList("Excel", "Statistics", "Data Visualization", "Power BI", "Tableau", "Pandas", "NumPy", "Machine Learning", "Deep Learning"));
        SKILLS.put("Cloud & DevOps", Arrays.asList("Git", "GitHub", "Linux", "Docker", "Kubernetes", "AWS", "Azure", "CI/CD"));
        SKILLS.put("Mobile Apps", Arrays.asList("Android", "Flutter", "React Native", "Swift"));
        SKILLS.put("Testing & Security", Arrays.asList("Manual Testing", "Selenium", "Networking", "Cybersecurity"));
        SKILLS.put("Design", Arrays.asList("Figma", "UI Design", "UX Research", "Photoshop", "Illustrator", "Canva"));
        SKILLS.put("Marketing & Content", Arrays.asList("SEO", "Social Media Marketing", "Content Writing", "Copywriting", "Email Marketing", "Google Analytics", "Video Editing"));
        SKILLS.put("HR", Arrays.asList("Recruitment", "Interviewing", "Onboarding", "Payroll", "Employee Engagement", "HR Policies"));
        SKILLS.put("Business & Finance", Arrays.asList("Business Analysis", "Project Management", "Operations", "Sales", "Customer Support", "Accounting", "Tally", "Financial Analysis"));
        SKILLS.put("Soft Skills", Arrays.asList("Communication", "Teamwork", "Problem Solving", "Leadership", "Time Management", "Presentation"));

        ROLES.put("Software & IT", Arrays.asList("Full Stack Developer", "Frontend Developer", "Backend Developer", "Java Developer",
                "Python Developer", "Mobile App Developer", "DevOps Engineer", "Cloud Engineer", "Cybersecurity Analyst", "QA / Test Engineer"));
        ROLES.put("Data & AI", Arrays.asList("Data Analyst", "Data Scientist", "Machine Learning Engineer", "Business Analyst"));
        ROLES.put("Design", Arrays.asList("UI/UX Designer", "Graphic Designer", "Video Editor"));
        ROLES.put("Marketing & Content", Arrays.asList("Digital Marketing Executive", "SEO Specialist", "Content Writer", "Social Media Manager"));
        ROLES.put("HR & Operations", Arrays.asList("HR Executive", "Recruiter", "Operations Executive", "Project Manager"));
        ROLES.put("Sales & Finance", Arrays.asList("Sales Executive", "Customer Support Executive", "Accountant", "Finance Executive"));
    }

    private static final Map<String, String> CANON = new HashMap<>();   // lowercase -> official spelling
    static {
        for (List<String> list : SKILLS.values())
            for (String s : list) CANON.put(s.toLowerCase(), s);
    }

    /** Official spelling of a skill, or null if it is not in our list. */
    public static String canonical(String s) {
        return s == null ? null : CANON.get(s.trim().toLowerCase());
    }

    /** Checkbox values -> valid, unique skills (invalid ones are ignored). */
    public static List<String> pick(String[] values) {
        Set<String> out = new LinkedHashSet<>();
        if (values != null) for (String v : values) {
            String c = canonical(v);
            if (c != null) out.add(c);
        }
        return new ArrayList<>(out);
    }

    /** "Java, SQL" -> {Java=true, SQL=true}  (used by the JSP to tick the checkboxes) */
    public static Map<String, Boolean> selectedMap(Collection<String> skills) {
        Map<String, Boolean> m = new HashMap<>();
        for (String s : skills) {
            String c = canonical(s);
            if (c != null) m.put(c, Boolean.TRUE);
        }
        return m;
    }

    public static Map<String, Boolean> selectedMap(String csv) {
        return selectedMap(SkillUtil.split(csv));
    }

    public static boolean isRole(String title) {
        for (List<String> list : ROLES.values()) if (list.contains(title)) return true;
        return false;
    }
}
