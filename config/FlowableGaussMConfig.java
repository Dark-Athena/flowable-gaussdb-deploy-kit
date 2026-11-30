package demo.flowable;

import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.flowable.spring.SpringProcessEngineConfiguration;
import org.flowable.spring.boot.EngineConfigurationConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * M-mode dialect override. The Flowable Spring Boot starter has no
 * flowable.database-type property, so it must be set here.
 *
 * Keep "mysql": M mode accepts the MySQL create scripts; "postgres" breaks
 * on bytea / SERIAL / TIMESTAMP(3) WITHOUT TIME ZONE and on table-case checks.
 */
@Configuration
public class FlowableGaussMConfig {

    private static void apply(ProcessEngineConfigurationImpl cfg) {
        cfg.setDatabaseType("mysql");
    }

    @Bean
    public EngineConfigurationConfigurer<SpringProcessEngineConfiguration> gaussMProcess() {
        return FlowableGaussMConfig::apply;
    }

    // If the project also boots the App engine (CMMN/DMN), configure it too:
    //
    // @Bean
    // public AppEngineConfigurationConfigurer<SpringAppEngineConfiguration> gaussMApp() {
    //     return cfg -> cfg.setDatabaseType("mysql");
    // }
    //
    // The event registry inherits database type from the process/app
    // configuration through AbstractEngineConfigurator#initDbProperties.
}
