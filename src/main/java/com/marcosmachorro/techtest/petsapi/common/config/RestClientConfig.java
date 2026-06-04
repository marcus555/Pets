package com.marcosmachorro.techtest.petsapi.common.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient petstoreRestClient(
            @Value("${petstore.base-url}") String petstoreBaseUrl,
            @Value("${petstore.connect-timeout}") Duration connectTimeout,
            @Value("${petstore.read-timeout}") Duration readTimeout) {

        return RestClient.builder()
                .baseUrl(petstoreBaseUrl)
                .requestFactory(clientHttpRequestFactory(connectTimeout, readTimeout))
                .build();
    }

    private SimpleClientHttpRequestFactory clientHttpRequestFactory(
            Duration connectTimeout,
            Duration readTimeout) {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        return requestFactory;
    }
}
