package ru.gorshkov.bank_rest.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ru.gorshkov.bank_rest.dto.ResponseCardDto;
import ru.gorshkov.bank_rest.entity.Card;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "owner", expression = "java(card.getOwner().getFirstName() + \" \" + card.getOwner().getLastName())")
    @Mapping(target = "maskedCardNumber", source = "cardNumber", qualifiedByName = "maskCard")
    ResponseCardDto toResponseCardDto(Card card);

    @Named("maskCard")
    default String maskCard(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 16) return "****";
        return "**** **** **** " + cardNumber.substring(12);
    }

}
