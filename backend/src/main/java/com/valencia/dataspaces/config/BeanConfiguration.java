package com.valencia.dataspaces.config;

import com.valencia.dataspaces.domain.services.CarbonFootprintService;
import com.valencia.dataspaces.domain.services.LastMileOptimizationService;
import com.valencia.dataspaces.domain.services.PrivacyAnonymizationService;
import com.valencia.dataspaces.ports.outbound.AliaLegalValidatorPort;
import com.valencia.dataspaces.ports.outbound.CarbonCalculatorPort;
import com.valencia.dataspaces.ports.outbound.PersistencePort;
import com.valencia.dataspaces.ports.outbound.RouteOptimizerPort;
import com.valencia.dataspaces.ports.outbound.SemanticTransmuterPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public CarbonCalculatorPort carbonCalculatorPort() {
        return new CarbonFootprintService();
    }

    @Bean
    public PrivacyAnonymizationService privacyAnonymizationService(
            @Value("${app.privacy.salt:}") String privacySalt
    ) {
        return new PrivacyAnonymizationService(privacySalt);
    }

    @Bean
    public LastMileOptimizationService lastMileOptimizationService(
            PersistencePort persistencePort,
            RouteOptimizerPort routeOptimizerPort,
            SemanticTransmuterPort semanticTransmuterPort,
            AliaLegalValidatorPort aliaLegalValidatorPort
    ) {
        return new LastMileOptimizationService(
                persistencePort,
                routeOptimizerPort,
                semanticTransmuterPort,
                aliaLegalValidatorPort
        );
    }
}
