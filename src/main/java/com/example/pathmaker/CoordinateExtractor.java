package com.example.pathmaker;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CoordinateExtractor {

    private static final Pattern LABELED_ANY_ORDER = Pattern.compile("(?is)\\bX\\s*[:=]\\s*(-?\\d+).*?\\bY\\s*[:=]\\s*(-?\\d+).*?\\bZ\\s*[:=]\\s*(-?\\d+)");
    private static final Pattern SIMPLE_TRIPLE = Pattern.compile("(?<!\\d)(-?\\d+)\\s*[,/ ]\\s*(-?\\d+)\\s*[,/ ]\\s*(-?\\d+)(?!\\d)");

    private CoordinateExtractor() {
    }

    public static Optional<CoordinatePoint> fromString(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }

        Matcher labeled = LABELED_ANY_ORDER.matcher(input);
        if (labeled.find()) {
            return Optional.of(new CoordinatePoint(
                    Integer.parseInt(labeled.group(1)),
                    Integer.parseInt(labeled.group(2)),
                    Integer.parseInt(labeled.group(3))
            ));
        }

        Matcher triple = SIMPLE_TRIPLE.matcher(input);
        if (triple.find()) {
            return Optional.of(new CoordinatePoint(
                    Integer.parseInt(triple.group(1)),
                    Integer.parseInt(triple.group(2)),
                    Integer.parseInt(triple.group(3))
            ));
        }

        return Optional.empty();
    }

    public static Optional<CoordinatePoint> fromComponent(Component component) {
        if (component == null) {
            return Optional.empty();
        }
        return fromString(PlainTextComponentSerializer.plainText().serialize(component));
    }
}
