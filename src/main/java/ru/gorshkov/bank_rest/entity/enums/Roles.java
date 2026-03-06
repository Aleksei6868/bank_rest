package ru.gorshkov.bank_rest.entity.enums;

import lombok.AllArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;

@AllArgsConstructor
public enum Roles implements GrantedAuthority {
    ADMIN("ADMIN"),
    USER("USER");

    private final String value;

    public String getValue() {
        return value;
    }

    @Override
    public @Nullable String getAuthority() {
        return getValue();
    }
}
