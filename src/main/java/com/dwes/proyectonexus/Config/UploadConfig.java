package com.dwes.proyectonexus.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class UploadConfig implements WebMvcConfigurer
{
    private static final String URL_IMAGENES = "/uploads/**";
    private static final String CARPETA_IMAGENES = "file:uploads/";
    private static final String URL_JS = "/js/**";
    private static final String CARPETA_JS = "classpath:/js/";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry)
    {
        registry.addResourceHandler(URL_IMAGENES)
            .addResourceLocations(CARPETA_IMAGENES);
        registry.addResourceHandler(URL_JS)
            .addResourceLocations(CARPETA_JS);
    }
}
