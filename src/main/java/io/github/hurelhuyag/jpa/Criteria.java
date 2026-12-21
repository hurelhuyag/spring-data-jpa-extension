package io.github.hurelhuyag.jpa;

import org.jspecify.annotations.Nullable;

import java.util.regex.Pattern;

/**
 * Filter Criteria
 * @param attr entity attribute path
 * @param expr expression
 * @param arg argument which type is matched to attr type
 */
public record Criteria(String attr, Expr expr, @Nullable Object arg) {

    private static final Pattern PATTERN_ATTR = Pattern.compile("[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z_][a-zA-Z0-9_]*)*");

    public Criteria {
        if (!PATTERN_ATTR.matcher(attr).matches()) {
            throw new IllegalArgumentException("Invalid attribute name: " + attr);
        }
    }

    public static CB builder() {
        return new CB();
    }
}