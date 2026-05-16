package com.quantpro.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/** 提供 {@link RestTemplate} Bean，供 {@link com.quantpro.service.ExchangeService} 调用交易所 HTTP API。 */
@Configuration
public class RestConfig {

    /** 默认构造的同步 HTTP 客户端，供交易所调用。 */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
