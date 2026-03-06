package ru.gorshkov.bank_rest.dto;

import ru.gorshkov.bank_rest.entity.enums.Roles;

import java.util.List;

public record UserJwtDto(Long id,
                         String login,
                         List<Roles> roles) {

}
