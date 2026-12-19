package de.javaee.modulhandbuch.backend.config;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Liefert den React-Build aus {@code classpath:/static/} aus. Pfade des React-Routers, für die es keine Datei
 * und ohne Dateiendung gibt, fallen auf {@code index.html} zurück; {@code /api}, {@code /v3} und {@code /api-docs} sind ausgenommen.
 */
@Configuration
class OberflaecheConfig implements WebMvcConfigurer {

    private static final String STATIC = "classpath:/static/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations(STATIC)
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String pfad, Resource ort) throws IOException {
                        Resource datei = ort.createRelative(pfad);
                        if (datei.exists() && datei.isReadable()) {
                            return datei;
                        }
                        if (istApi(pfad) || hatDateiendung(pfad)) {
                            return null;
                        }
                        Resource index = new ClassPathResource("static/index.html");
                        return index.exists() ? index : null;
                    }
                });
    }

    /** Fehlende Dateien (z. B. /favicon.png, /swagger-ui.html) bleiben 404; nur Router-Pfade fallen zurück. */
    static boolean hatDateiendung(String pfad) {
        return pfad.substring(pfad.lastIndexOf('/') + 1).contains(".");
    }

    static boolean istApi(String pfad) {
        return pfad.equals("api") || pfad.startsWith("api/") || pfad.startsWith("v3/") || pfad.startsWith("api-docs");
    }
}
