package com.jarod.agentworkroom.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.jarod.agentworkroom.websearch.provider.*;

import java.util.List;

@Configuration
public class WebSearchProviderConfig {
    @Bean
    public List<SearchProvider> searchProviders(WebSearchProperties properties) {
        return List.of(
                new BingProvider(properties),
                new BaiduProvider(properties),
                new So360Provider(properties),
                new DuckDuckGoProvider(properties)
        );
    }
}
