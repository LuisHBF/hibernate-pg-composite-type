package com.example.composytetype.domain;

import java.io.Serializable;

public record Translation(String pt, String en, String es, String defaultName) implements Serializable {

    public String get(Language language) {
        return switch (language) {
            case PT -> pt != null ? pt : defaultName;
            case EN -> en != null ? en : defaultName;
            case ES -> es != null ? es : defaultName;
        };
    }
}
