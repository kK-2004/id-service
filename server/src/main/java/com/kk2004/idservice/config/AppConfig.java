package com.kk2004.idservice.config;

import com.kk2004.common.exception.GlobalExceptionHandler;
import com.kk2004.common.web.RequestContextFilter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@EnableConfigurationProperties(IdServiceProperties.class)
public class AppConfig {
    @Bean
    public GlobalExceptionHandler kkCommonGlobalExceptionHandler(Environment environment) {
        return new GlobalExceptionHandler(environment);
    }

    @Bean
    public RequestContextFilter kkCommonRequestContextFilter() {
        return new RequestContextFilter();
    }
}
