package ru.gorshkov.bank_rest.config;

import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.jasypt.iv.StringFixedIvGenerator;
import org.jasypt.salt.StringFixedSaltGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JasyptStringEncryptor {
    @Value("${encryption.password}")
    private String password;
    @Value("${encryption.salt}")
    private String salt;
    @Value("${encryption.iv}")
    private String iv;

    @Bean
    public StringEncryptor stringEncryptor() {
        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();

        config.setPassword(password);
        config.setAlgorithm("PBEWithMD5AndDES");
        config.setKeyObtentionIterations("1000");
        config.setPoolSize("1");
        config.setSaltGenerator(new StringFixedSaltGenerator(salt));
        config.setIvGenerator(new StringFixedIvGenerator(iv));
        config.setStringOutputType("base64");

        encryptor.setConfig(config);
        return encryptor;
    }
}
