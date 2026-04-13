package org.example.financeapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // This handler maps requests from the root path (/**) 
        // to the custom classpath location where style.css is located.
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static.css/");
    }
}
