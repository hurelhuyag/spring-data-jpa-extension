/**
 * Null-marked: a type without {@code @Nullable} is non-null. Spring Data enforces this at runtime for repositories
 * in null-marked packages, and NullAway (or IntelliJ) checks it at compile time.
 */
@NullMarked
package io.github.hurelhuyag.jpa;

import org.jspecify.annotations.NullMarked;
