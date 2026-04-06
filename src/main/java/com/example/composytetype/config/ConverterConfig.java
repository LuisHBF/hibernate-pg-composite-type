package com.example.composytetype.config;

import com.example.composytetype.converter.TranslatedNameNativeConverter;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.support.GenericConversionService;

import java.lang.reflect.Field;

@Configuration
public class ConverterConfig {

    /**
     * Registers the converter in ProxyProjectionFactory's internal static ConversionService,
     * which is the one actually used by ProjectingMethodInterceptor during projection mapping.
     * This must run as a BeanFactoryPostProcessor to execute before repositories are initialized.
     */
    @Bean
    static BeanFactoryPostProcessor registerProjectionConverter() {
        return beanFactory -> {
            try {
                Class<?> factoryClass = Class.forName("org.springframework.data.projection.ProxyProjectionFactory");
                Field field = factoryClass.getDeclaredField("CONVERSION_SERVICE");
                field.setAccessible(true);
                GenericConversionService service = (GenericConversionService) field.get(null);
                service.addConverter(new TranslatedNameNativeConverter());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(
                    "Failed to register TranslatedNameNativeConverter in ProxyProjectionFactory", e);
            }
        };
    }
}
