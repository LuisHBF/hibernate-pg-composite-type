package com.example.composytetype.converter;

import com.example.composytetype.dto.TranslatedNameNative;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts a PostgreSQL composite type string into a {@link TranslatedNameNative} record.
 *
 * <p>PostgreSQL serializes composite types in the format {@code (field1,field2,field3)}.
 * Values containing commas or quotes are wrapped in double quotes,
 * and literal quotes within a value are escaped as {@code ""}.
 *
 * <p>Example input: {@code ("Produto em Português","Product in English","Producto en Español")}
 */
@Component
public class TranslatedNameNativeConverter implements Converter<String, TranslatedNameNative> {

    @Override
    public TranslatedNameNative convert(String source) {
        if (source == null || source.isBlank()) {
            return new TranslatedNameNative(null, null, null);
        }
        String[] fields = parseComposite(source);
        return new TranslatedNameNative(
            getField(fields, 0),
            getField(fields, 1),
            getField(fields, 2)
        );
    }

    /**
     * Returns the value at the given index, or {@code null} if the index is out of bounds.
     */
    private static String getField(String[] fields, int index) {
        return fields.length > index ? fields[index] : null;
    }

    /**
     * Parses a PostgreSQL composite type string into an array of field values.
     *
     * <p>Strips the outer parentheses and splits fields by comma,
     * honoring double-quoted fields. An unquoted empty field is treated as {@code null}
     * (equivalent to PostgreSQL NULL).
     */
    private static String[] parseComposite(String composite) {
        // Strip outer parentheses: "(a,b,c)" → "a,b,c"
        String content = composite.substring(1, composite.length() - 1);

        List<String> fields = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();
        boolean insideQuotes = false;
        boolean fieldWasQuoted = false;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);

            if (insideQuotes) {
                if (c == '"') {
                    boolean escapedQuote = i + 1 < content.length() && content.charAt(i + 1) == '"';
                    if (escapedQuote) {
                        // "" inside a quoted field represents a literal quote character
                        currentField.append('"');
                        i++; // skip the second quote of the escape pair
                    } else {
                        insideQuotes = false; // closing quote
                    }
                } else {
                    currentField.append(c);
                }
            } else {
                if (c == '"') {
                    insideQuotes = true;
                    fieldWasQuoted = true;
                } else if (c == ',') {
                    // An unquoted empty field represents NULL in PostgreSQL
                    fields.add(isNull(fieldWasQuoted, currentField) ? null : currentField.toString());
                    currentField = new StringBuilder();
                    fieldWasQuoted = false;
                } else {
                    currentField.append(c);
                }
            }
        }

        // Add the last field (no trailing comma)
        fields.add(isNull(fieldWasQuoted, currentField) ? null : currentField.toString());
        return fields.toArray(new String[0]);
    }

    /**
     * Returns {@code true} if the field should be treated as {@code null}:
     * it was not quoted and has no content.
     */
    private static boolean isNull(boolean fieldWasQuoted, StringBuilder value) {
        return !fieldWasQuoted && value.isEmpty();
    }
}
