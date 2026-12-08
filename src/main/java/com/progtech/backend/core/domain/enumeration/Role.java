package com.progtech.backend.core.domain.enumeration;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Role {
    ROLE_CUSTOMER,
    ROLE_SELLER,
    ROLE_DELIVERY,
    ROLE_ADMIN;

    @JsonCreator
    public static Role fromValue(String value) {
        if (value == null) {
            return null;
        }
        String formatted = value.toUpperCase().trim();
        if (!formatted.startsWith("ROLE_")) {
            formatted = "ROLE_" + formatted;
        }
        return Role.valueOf(formatted);
    }

    @JsonValue
    public String toValue() {
        return this.name();
    }
}
