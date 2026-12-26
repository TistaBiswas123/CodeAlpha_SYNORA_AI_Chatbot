package com.synora.ai;

import java.util.*;
import java.util.regex.*;

public class NlpEngine {
    private static final Set<String> STOP = Set.of("the","a","an","is","are","am","i","you","me","my","your","to","of","in","on","for","and","or","what","how","can","could","would","please","tell","about","do","does","it","this","that");
    public String normalize(String input) {
        return input == null ? "" : input.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
    }
    public List<String> tokens(String input) {
        String clean = normalize(input);
        if (clean.isBlank()) return List.of();
        List<String> out = new ArrayList<>();
        for (String token : clean.split(" ")) if (token.length() > 1 && !STOP.contains(token)) out.add(token);
        return out;
    }
    public double similarity(String input, String candidate) {
        Set<String> a = new HashSet<>(tokens(input)), b = new HashSet<>(tokens(candidate));
        if (a.isEmpty() || b.isEmpty()) return 0;
        Set<String> intersection = new HashSet<>(a); intersection.retainAll(b);
        Set<String> union = new HashSet<>(a); union.addAll(b);
        double jaccard = (double) intersection.size() / union.size();
        double coverage = (double) intersection.size() / Math.max(1, b.size());
        return 0.65 * jaccard + 0.35 * coverage;
    }
}
