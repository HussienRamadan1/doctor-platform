package com.medcare.doctor_platform.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.admin.seed")
public class AdminSeedProperties {

    private String email;
    private String password;
    private String phone;
}
