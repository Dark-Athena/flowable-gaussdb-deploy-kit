package com.example.flowablegauss;

import org.flowable.app.spring.SpringAppEngineConfiguration;
import org.flowable.cmmn.spring.SpringCmmnEngineConfiguration;
import org.flowable.common.engine.impl.AbstractEngineConfiguration;
import org.flowable.content.spring.SpringContentEngineConfiguration;
import org.flowable.dmn.spring.SpringDmnEngineConfiguration;
import org.flowable.eventregistry.spring.SpringEventRegistryEngineConfiguration;
import org.flowable.form.spring.SpringFormEngineConfiguration;
import org.flowable.idm.spring.SpringIdmEngineConfiguration;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.lang.reflect.Field;
import java.util.Properties;

@Configuration(proxyBeanMethods = false)
public class GaussMFlowableUiAutoConfiguration {

    // Modeler/Admin configs map DatabaseMetaData product name to a flowable
    // database type with a hard-coded Properties table that has no GaussDB key.
    private static final String[] UI_DB_CONFIGS = {
            "org.flowable.ui.modeler.conf.ModelerDatabaseConfiguration",
            "org.flowable.ui.admin.conf.AdminDatabaseConfiguration"
    };

    private static void registerGaussDatabaseMappings() {
        for (String className : UI_DB_CONFIGS) {
            try {
                Class<?> type = Class.forName(className, false, GaussMFlowableUiAutoConfiguration.class.getClassLoader());
                Field field = type.getDeclaredField("databaseTypeMappings");
                field.setAccessible(true);
                Properties mappings = (Properties) field.get(null);
                mappings.setProperty("GaussDB", "mysql");
                mappings.setProperty("openGauss", "postgres");
            } catch (Throwable ignored) {
                // class absent in non-UI deployments
            }
        }
    }

    @Bean
    public static BeanPostProcessor gaussDatabaseTypeMappingRegistrar() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (bean instanceof DataSource) {
                    registerGaussDatabaseMappings();
                }
                return bean;
            }
        };
    }

    private static void useMysql(AbstractEngineConfiguration configuration) {
        configuration.setDatabaseType("mysql");
    }

    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration> gaussProcessConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringIdmEngineConfiguration> gaussIdmConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringDmnEngineConfiguration> gaussDmnConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringFormEngineConfiguration> gaussFormConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringContentEngineConfiguration> gaussContentConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringCmmnEngineConfiguration> gaussCmmnConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringAppEngineConfiguration> gaussAppConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }

    @Bean
    public EngineConfigurationConfigurer<SpringEventRegistryEngineConfiguration> gaussEventRegistryConfigurer() {
        return GaussMFlowableUiAutoConfiguration::useMysql;
    }
}