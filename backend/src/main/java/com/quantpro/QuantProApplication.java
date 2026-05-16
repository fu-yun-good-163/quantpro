package com.quantpro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * QuantPro 后端入口：启用 Spring Boot，并扫描 {@code quantpro} 包下带前缀的配置属性类。
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class QuantProApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuantProApplication.class, args);
    }
}
