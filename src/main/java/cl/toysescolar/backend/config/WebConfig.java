package cl.toysescolar.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Value("${uploads.images.dir}")
    private String imagesDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry r) {
        r.addResourceHandler("/Images/**").addResourceLocations("file:" + imagesDir + "/");
    }

    @Bean
    public org.springframework.boot.CommandLineRunner init() {
        return args -> {
            Path p = Paths.get(imagesDir);
            if (!Files.exists(p)) Files.createDirectories(p);
        };
    }
}