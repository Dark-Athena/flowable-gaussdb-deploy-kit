import org.flowable.engine.impl.cfg.StandaloneProcessEngineConfiguration;

import java.util.Properties;

public class GaussProcessEngineConfiguration extends StandaloneProcessEngineConfiguration {
    public GaussProcessEngineConfiguration withTypeMappings(Properties mappings) {
        this.databaseTypeMappings = mappings;
        return this;
    }
}
