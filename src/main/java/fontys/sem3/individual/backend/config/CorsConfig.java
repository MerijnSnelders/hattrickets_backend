package fontys.sem3.individual.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")  // Voeg je frontend-domein toe
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .allowCredentials(true);  // Dit zorgt ervoor dat cookies worden meegestuurd
    }
//    @Bean
//    public WebMvcConfigurer corsConfigurer() {
//        return new WebMvcConfigurer() {
//            @Override
//            public void addCorsMappings(CorsRegistry registry) {
//                registry.addMapping("/**")  // Past CORS toe op alle endpoints
//                        .allowedOrigins("http://localhost:5173") // Frontend URL
//                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH") // Toegestane HTTP-methodes
//                        .allowedHeaders("*") // Alle headers toestaan
//                        .allowCredentials(true); // Cookies en authentication headers toestaan
//            }
//        };
//    }
}