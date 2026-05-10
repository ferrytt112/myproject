package com.recommend.shop.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    private final AppProperties appProperties;

    @PostConstruct
    public void initDirectories() throws IOException {
        Files.createDirectories(resolvePath(appProperties.getStaticDir()));
        Files.createDirectories(resolvePath(appProperties.getUploadDir()));
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path staticPath = resolvePath(appProperties.getStaticDir());
        String location = staticPath.toUri().toString();
        String userAssetsLocation = staticPath.resolve("user/assets").toUri().toString();
        registry.addResourceHandler("/static/**")
            .addResourceLocations(location);
        registry.addResourceHandler("/assets/**")
            .addResourceLocations(userAssetsLocation);
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/static/user/index.html");
        registry.addRedirectViewController("/static", "/static/user/index.html");
        registry.addRedirectViewController("/favicon.ico", "/static/user/favicon.ico");
        registry.addViewController("/auth").setViewName("forward:/static/user/index.html");
        registry.addViewController("/categories").setViewName("forward:/static/user/index.html");
        registry.addViewController("/recommend").setViewName("forward:/static/user/index.html");
        registry.addViewController("/cart").setViewName("forward:/static/user/index.html");
        registry.addViewController("/checkout").setViewName("forward:/static/user/index.html");
        registry.addViewController("/orders").setViewName("forward:/static/user/index.html");
        registry.addViewController("/orders/{orderId:[0-9]+}").setViewName("forward:/static/user/index.html");
        registry.addViewController("/profile").setViewName("forward:/static/user/index.html");
        registry.addViewController("/about").setViewName("forward:/static/user/index.html");
        registry.addViewController("/item/{itemId:[0-9]+}").setViewName("forward:/static/user/index.html");
        registry.addViewController("/search").setViewName("forward:/static/user/index.html");
    }

    private Path resolvePath(String path) {
        Path raw = Paths.get(path);
        if (raw.isAbsolute()) {
            return raw.normalize();
        }
        return Paths.get(System.getProperty("user.dir")).resolve(raw).normalize();
    }
}
