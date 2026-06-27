package com.valencia.dataspaces.adapters.outbound.persistence;

import com.valencia.dataspaces.domain.models.DeliveryOrder;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.LoadingZone;
import com.valencia.dataspaces.domain.models.Operator;
import com.valencia.dataspaces.domain.models.OrderStatus;
import com.valencia.dataspaces.domain.models.RoutePlan;
import com.valencia.dataspaces.domain.models.ScenarioType;
import com.valencia.dataspaces.domain.models.Vehicle;
import com.valencia.dataspaces.domain.models.VehicleType;
import com.valencia.dataspaces.domain.services.PrivacyAnonymizationService;
import com.valencia.dataspaces.ports.outbound.CarbonCalculatorPort;
import com.valencia.dataspaces.ports.outbound.PersistencePort;
import com.valencia.dataspaces.ports.outbound.RouteOptimizerPort;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final PersistencePort persistencePort;
    private final RouteOptimizerPort routeOptimizerPort;
    private final PrivacyAnonymizationService privacyAnonymizationService;
    private final CarbonCalculatorPort carbonCalculatorPort;

    public DemoDataInitializer(
            PersistencePort persistencePort,
            RouteOptimizerPort routeOptimizerPort,
            PrivacyAnonymizationService privacyAnonymizationService,
            CarbonCalculatorPort carbonCalculatorPort
    ) {
        this.persistencePort = persistencePort;
        this.routeOptimizerPort = routeOptimizerPort;
        this.privacyAnonymizationService = privacyAnonymizationService;
        this.carbonCalculatorPort = carbonCalculatorPort;
    }

    @Override
    public void run(String... args) {
        if (persistencePort.hasDemoData()) {
            return;
        }

        String marinaOperator = privacyAnonymizationService.hashIdentifier("operator:marina-logistics");
        String hortaOperator = privacyAnonymizationService.hashIdentifier("operator:horta-express");
        String turiaOperator = privacyAnonymizationService.hashIdentifier("operator:turia-cargo");

        List<Operator> operators = List.of(
                new Operator(marinaOperator, "Marina Logistics", "Paqueteria urbana", marinaOperator),
                new Operator(hortaOperator, "Horta Express", "Retail y alimentacion", hortaOperator),
                new Operator(turiaOperator, "Turia Cargo", "Microhub cero emisiones", turiaOperator)
        );

        List<Vehicle> vehicles = List.of(
                new Vehicle(
                        privacyAnonymizationService.hashIdentifier("plate:6574-LMD"),
                        marinaOperator,
                        VehicleType.DIESEL_VAN,
                        820,
                        6.5,
                        carbonCalculatorPort.emissionFactorGramsPerKm(VehicleType.DIESEL_VAN),
                        privacyAnonymizationService.hashIdentifier("6574-LMD")
                ),
                new Vehicle(
                        privacyAnonymizationService.hashIdentifier("plate:2218-EVX"),
                        hortaOperator,
                        VehicleType.ELECTRIC_VAN,
                        560,
                        4.8,
                        carbonCalculatorPort.emissionFactorGramsPerKm(VehicleType.ELECTRIC_VAN),
                        privacyAnonymizationService.hashIdentifier("2218-EVX")
                ),
                new Vehicle(
                        privacyAnonymizationService.hashIdentifier("bike:turia-03"),
                        turiaOperator,
                        VehicleType.CARGO_BIKE,
                        80,
                        1.2,
                        carbonCalculatorPort.emissionFactorGramsPerKm(VehicleType.CARGO_BIKE),
                        privacyAnonymizationService.hashIdentifier("turia-bike-03")
                )
        );

        List<DeliveryOrder> deliveries = List.of(
                order("DEL-001", marinaOperator, "DRV-MAR-01", "Mercado Central", "Ciutat Vella", 39.4745, -0.3798, 8, 0.12, VehicleType.DIESEL_VAN),
                order("DEL-002", marinaOperator, "DRV-MAR-01", "Plaza de la Reina", "Ciutat Vella", 39.4753, -0.3751, 6, 0.08, VehicleType.DIESEL_VAN),
                order("DEL-003", hortaOperator, "DRV-HOR-04", "Calle Colon", "Eixample", 39.4693, -0.3708, 12, 0.20, VehicleType.ELECTRIC_VAN),
                order("DEL-004", hortaOperator, "DRV-HOR-04", "Calle Literato Azorin", "Ruzafa", 39.4621, -0.3730, 10, 0.18, VehicleType.ELECTRIC_VAN),
                order("DEL-005", marinaOperator, "DRV-MAR-07", "Avenida Blasco Ibanez", "Algiros", 39.4772, -0.3498, 22, 0.35, VehicleType.DIESEL_VAN),
                order("DEL-006", hortaOperator, "DRV-HOR-08", "Avenida del Puerto", "Camins al Grau", 39.4641, -0.3445, 18, 0.30, VehicleType.ELECTRIC_VAN),
                order("DEL-007", turiaOperator, "DRV-TUR-03", "Plaza de Benimaclet", "Benimaclet", 39.4845, -0.3624, 9, 0.10, VehicleType.CARGO_BIKE),
                order("DEL-008", marinaOperator, "DRV-MAR-07", "Calle Archiduque Carlos", "Patraix", 39.4591, -0.3967, 14, 0.22, VehicleType.DIESEL_VAN),
                order("DEL-009", turiaOperator, "DRV-TUR-03", "Calle Caballeros", "El Carmen", 39.4776, -0.3780, 7, 0.09, VehicleType.CARGO_BIKE),
                order("DEL-010", hortaOperator, "DRV-HOR-08", "Paseo Maritimo Malvarrosa", "Malvarrosa", 39.4782, -0.3231, 16, 0.25, VehicleType.ELECTRIC_VAN)
        );

        List<LoadingZone> loadingZones = List.of(
                new LoadingZone("ZC-AYTO", "Ayuntamiento", "Plaza del Ayuntamiento", 39.4698, -0.3765, 4, 2, "08:00-11:00"),
                new LoadingZone("ZC-MERCAT", "Mercado Central", "Avenida Maria Cristina", 39.4742, -0.3792, 3, 2, "07:30-10:30"),
                new LoadingZone("ZC-RUZAFA", "Ruzafa", "Calle Sueca", 39.4626, -0.3752, 2, 1, "09:00-12:00"),
                new LoadingZone("ZC-ALAMEDA", "Alameda", "Paseo de la Alameda", 39.4726, -0.3582, 3, 1, "10:00-13:30"),
                new LoadingZone("ZC-PUERTO", "Puerto", "Avenida del Puerto", 39.4627, -0.3331, 5, 3, "06:30-09:30")
        );

        persistencePort.saveInitialData(operators, vehicles, deliveries, loadingZones);
        DemoScenario seededScenario = persistencePort.loadScenario();
        List<RoutePlan> currentRoutes = routeOptimizerPort.buildCurrentRoutes(seededScenario);
        List<RoutePlan> optimizedRoutes = routeOptimizerPort.optimize(seededScenario);
        persistencePort.replaceRoutes(ScenarioType.CURRENT, currentRoutes);
        persistencePort.replaceRoutes(ScenarioType.OPTIMIZED, optimizedRoutes);
    }

    private DeliveryOrder order(
            String id,
            String operatorId,
            String driverId,
            String address,
            String area,
            double latitude,
            double longitude,
            double weightKg,
            double volumeM3,
            VehicleType requiredVehicleType
    ) {
        return new DeliveryOrder(
                id,
                operatorId,
                privacyAnonymizationService.hashIdentifier(driverId),
                address,
                area,
                latitude,
                longitude,
                weightKg,
                volumeM3,
                requiredVehicleType,
                OrderStatus.PENDING
        );
    }
}
