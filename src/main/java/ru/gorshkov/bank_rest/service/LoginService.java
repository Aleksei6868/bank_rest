package ru.gorshkov.bank_rest.service;

public interface LoginService {

    void authentication (String login, String password);
    String createToken (String login);

}
