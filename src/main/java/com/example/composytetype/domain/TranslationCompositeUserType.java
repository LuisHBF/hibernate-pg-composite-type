package com.example.composytetype.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.HibernateException;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.metamodel.spi.ValueAccess;
import org.hibernate.type.SqlTypes;
import org.hibernate.usertype.CompositeUserType;
import org.postgresql.util.PGobject;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TranslationCompositeUserType implements CompositeUserType<Translation> {

    @Embeddable
    public static class TranslationEmbeddable {

        private String defaultName;

        @JdbcTypeCode(SqlTypes.OTHER)
        @Column(columnDefinition = "translation_type")
        private Object translations;
    }

    @Override
    public Object getPropertyValue(Translation component, int property) throws HibernateException {
        return switch (property) {
            case 0 -> component.defaultName();
            case 1 -> {
                try {
                    PGobject pgObject = new PGobject();
                    pgObject.setType("translation_type");
                    pgObject.setValue(formatCompositeValue(component.pt(), component.en(), component.es()));
                    yield pgObject;
                } catch (SQLException e) {
                    throw new HibernateException("Failed to build PGobject for traducao_type", e);
                }
            }
            default -> throw new HibernateException("Invalid property index: " + property);
        };
    }

    @Override
    public Translation instantiate(ValueAccess values, SessionFactoryImplementor sessionFactory) {
        String defaultName = values.getValue(0, String.class);
        Object col1 = values.getValue(1, Object.class);

        if (col1 == null) {
            return new Translation(null, null, null, defaultName);
        }

        String compositeStr;
        if (col1 instanceof PGobject pgObj) {
            compositeStr = pgObj.getValue();
        } else {
            compositeStr = col1.toString();
        }

        if (Objects.isNull(compositeStr) || compositeStr.isBlank()) {
            return new Translation(null, null, null, defaultName);
        }

        String[] parts = parseCompositeValue(compositeStr);
        return new Translation(
            parts.length > 0 ? parts[0] : null,
            parts.length > 1 ? parts[1] : null,
            parts.length > 2 ? parts[2] : null,
            defaultName
        );
    }

    @Override
    public Class<?> embeddable() {
        return TranslationEmbeddable.class;
    }

    @Override
    public Class<Translation> returnedClass() {
        return Translation.class;
    }

    @Override
    public boolean equals(Translation x, Translation y) {
        return Objects.equals(x, y);
    }

    @Override
    public int hashCode(Translation x) {
        return Objects.hashCode(x);
    }

    @Override
    public Translation deepCopy(Translation value) {
        return value;
    }

    @Override
    public boolean isMutable() {
        return false;
    }

    @Override
    public Serializable disassemble(Translation value) {
        return value;
    }

    @Override
    public Translation assemble(Serializable cached, Object owner) {
        return (Translation) cached;
    }

    @Override
    public Translation replace(Translation detached, Translation managed, Object owner) {
        return detached;
    }

    private static String[] parseCompositeValue(String composite) {
        String inner = composite.substring(1, composite.length() - 1);
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean quoted = false;
        int i = 0;
        while (i < inner.length()) {
            char c = inner.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < inner.length() && inner.charAt(i + 1) == '"') {
                        current.append('"');
                        i += 2;
                        continue;
                    }
                    inQuotes = false;
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                    quoted = true;
                } else if (c == ',') {
                    parts.add(!quoted && current.length() == 0 ? null : current.toString());
                    current = new StringBuilder();
                    quoted = false;
                    i++;
                    continue;
                } else {
                    current.append(c);
                }
            }
            i++;
        }
        parts.add(!quoted && current.length() == 0 ? null : current.toString());
        return parts.toArray(new String[0]);
    }

    private static String formatCompositeValue(String pt, String en, String es) {
        return "(" + escapeField(pt) + "," + escapeField(en) + "," + escapeField(es) + ")";
    }

    private static String escapeField(String value) {
        if (value == null) {
            return "";
        }
        if (needsQuoting(value)) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static boolean needsQuoting(String value) {
        if (value.isEmpty()) {
            return true;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == ',' || c == '"' || c == '(' || c == ')' || c == ' ' || c == '\\' || c == '\n' || c == '\r' || c == '\t') {
                return true;
            }
        }
        return false;
    }
}
