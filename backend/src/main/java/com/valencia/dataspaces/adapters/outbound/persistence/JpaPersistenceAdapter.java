package com.valencia.dataspaces.adapters.outbound.persistence;

import com.valencia.dataspaces.domain.models.CarbonEmissionSummary;
import com.valencia.dataspaces.domain.models.DataSpaceRecord;
import com.valencia.dataspaces.domain.models.DeliveryOrder;
import com.valencia.dataspaces.domain.models.DemoScenario;
import com.valencia.dataspaces.domain.models.LoadingZone;
import com.valencia.dataspaces.domain.models.Operator;
import com.valencia.dataspaces.domain.models.OrderStatus;
import com.valencia.dataspaces.domain.models.RoutePlan;
import com.valencia.dataspaces.domain.models.RouteStop;
import com.valencia.dataspaces.domain.models.ScenarioType;
import com.valencia.dataspaces.domain.models.Vehicle;
import com.valencia.dataspaces.domain.models.VehicleType;
import com.valencia.dataspaces.ports.outbound.PersistencePort;
import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class JpaPersistenceAdapter implements PersistencePort {

    private final OperatorJpaRepository operatorRepository;
    private final VehicleJpaRepository vehicleRepository;
    private final DeliveryOrderJpaRepository deliveryOrderRepository;
    private final LoadingZoneJpaRepository loadingZoneRepository;
    private final RoutePlanJpaRepository routePlanRepository;
    private final DataSpaceRecordJpaRepository dataSpaceRecordRepository;

    public JpaPersistenceAdapter(
            OperatorJpaRepository operatorRepository,
            VehicleJpaRepository vehicleRepository,
            DeliveryOrderJpaRepository deliveryOrderRepository,
            LoadingZoneJpaRepository loadingZoneRepository,
            RoutePlanJpaRepository routePlanRepository,
            DataSpaceRecordJpaRepository dataSpaceRecordRepository
    ) {
        this.operatorRepository = operatorRepository;
        this.vehicleRepository = vehicleRepository;
        this.deliveryOrderRepository = deliveryOrderRepository;
        this.loadingZoneRepository = loadingZoneRepository;
        this.routePlanRepository = routePlanRepository;
        this.dataSpaceRecordRepository = dataSpaceRecordRepository;
    }

    @Override
    public boolean hasDemoData() {
        return operatorRepository.count() > 0;
    }

    @Override
    @Transactional
    public void saveInitialData(
            List<Operator> operators,
            List<Vehicle> vehicles,
            List<DeliveryOrder> deliveries,
            List<LoadingZone> loadingZones
    ) {
        operatorRepository.saveAll(operators.stream().map(this::toEntity).toList());
        vehicleRepository.saveAll(vehicles.stream().map(this::toEntity).toList());
        deliveryOrderRepository.saveAll(deliveries.stream().map(this::toEntity).toList());
        loadingZoneRepository.saveAll(loadingZones.stream().map(this::toEntity).toList());
    }

    @Override
    @Transactional
    public DemoScenario loadScenario() {
        List<RoutePlan> currentRoutes = routePlanRepository.findByScenarioType(ScenarioType.CURRENT.name()).stream()
                .map(this::toDomain)
                .sorted(Comparator.comparing(RoutePlan::id))
                .toList();
        List<RoutePlan> optimizedRoutes = routePlanRepository.findByScenarioType(ScenarioType.OPTIMIZED.name()).stream()
                .map(this::toDomain)
                .sorted(Comparator.comparing(RoutePlan::id))
                .toList();

        return new DemoScenario(
                operatorRepository.findAll().stream().map(this::toDomain).sorted(Comparator.comparing(Operator::displayName)).toList(),
                vehicleRepository.findAll().stream().map(this::toDomain).sorted(Comparator.comparing(Vehicle::id)).toList(),
                deliveryOrderRepository.findAll().stream().map(this::toDomain).sorted(Comparator.comparing(DeliveryOrder::id)).toList(),
                loadingZoneRepository.findAll().stream().map(this::toDomain).sorted(Comparator.comparing(LoadingZone::id)).toList(),
                currentRoutes,
                optimizedRoutes,
                new CarbonEmissionSummary(0, 0, 0, 0, 0, 0, 0)
        );
    }

    @Override
    @Transactional
    public void replaceRoutes(ScenarioType scenarioType, List<RoutePlan> routePlans) {
        routePlanRepository.deleteAll(routePlanRepository.findByScenarioType(scenarioType.name()));
        routePlanRepository.saveAll(routePlans.stream().map(this::toEntity).toList());
    }

    @Override
    public void saveDataSpaceRecord(DataSpaceRecord record) {
        dataSpaceRecordRepository.save(toEntity(record));
    }

    private OperatorEntity toEntity(Operator operator) {
        OperatorEntity entity = new OperatorEntity();
        entity.setId(operator.id());
        entity.setDisplayName(operator.displayName());
        entity.setBusinessType(operator.businessType());
        entity.setAnonymizedExternalId(operator.anonymizedExternalId());
        return entity;
    }

    private Operator toDomain(OperatorEntity entity) {
        return new Operator(
                entity.getId(),
                entity.getDisplayName(),
                entity.getBusinessType(),
                entity.getAnonymizedExternalId()
        );
    }

    private VehicleEntity toEntity(Vehicle vehicle) {
        VehicleEntity entity = new VehicleEntity();
        entity.setId(vehicle.id());
        entity.setOperatorId(vehicle.operatorId());
        entity.setType(vehicle.type().name());
        entity.setCapacityKg(vehicle.capacityKg());
        entity.setCapacityM3(vehicle.capacityM3());
        entity.setEmissionFactorGramsPerKm(vehicle.emissionFactorGramsPerKm());
        entity.setAnonymizedPlateHash(vehicle.anonymizedPlateHash());
        return entity;
    }

    private Vehicle toDomain(VehicleEntity entity) {
        return new Vehicle(
                entity.getId(),
                entity.getOperatorId(),
                VehicleType.valueOf(entity.getType()),
                entity.getCapacityKg(),
                entity.getCapacityM3(),
                entity.getEmissionFactorGramsPerKm(),
                entity.getAnonymizedPlateHash()
        );
    }

    private DeliveryOrderEntity toEntity(DeliveryOrder order) {
        DeliveryOrderEntity entity = new DeliveryOrderEntity();
        entity.setId(order.id());
        entity.setOperatorId(order.operatorId());
        entity.setAnonymizedDriverId(order.anonymizedDriverId());
        entity.setAddress(order.address());
        entity.setArea(order.area());
        entity.setLatitude(order.latitude());
        entity.setLongitude(order.longitude());
        entity.setWeightKg(order.weightKg());
        entity.setVolumeM3(order.volumeM3());
        entity.setRequiredVehicleType(order.requiredVehicleType().name());
        entity.setStatus(order.status().name());
        return entity;
    }

    private DeliveryOrder toDomain(DeliveryOrderEntity entity) {
        return new DeliveryOrder(
                entity.getId(),
                entity.getOperatorId(),
                entity.getAnonymizedDriverId(),
                entity.getAddress(),
                entity.getArea(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getWeightKg(),
                entity.getVolumeM3(),
                VehicleType.valueOf(entity.getRequiredVehicleType()),
                OrderStatus.valueOf(entity.getStatus())
        );
    }

    private LoadingZoneEntity toEntity(LoadingZone loadingZone) {
        LoadingZoneEntity entity = new LoadingZoneEntity();
        entity.setId(loadingZone.id());
        entity.setName(loadingZone.name());
        entity.setAddress(loadingZone.address());
        entity.setLatitude(loadingZone.latitude());
        entity.setLongitude(loadingZone.longitude());
        entity.setCapacity(loadingZone.capacity());
        entity.setActiveReservations(loadingZone.activeReservations());
        entity.setTimeWindow(loadingZone.timeWindow());
        return entity;
    }

    private LoadingZone toDomain(LoadingZoneEntity entity) {
        return new LoadingZone(
                entity.getId(),
                entity.getName(),
                entity.getAddress(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getCapacity(),
                entity.getActiveReservations(),
                entity.getTimeWindow()
        );
    }

    private RoutePlanEntity toEntity(RoutePlan routePlan) {
        RoutePlanEntity entity = new RoutePlanEntity();
        entity.setId(routePlan.id());
        entity.setScenarioType(routePlan.scenarioType().name());
        entity.setOperatorId(routePlan.operatorId());
        entity.setVehicleId(routePlan.vehicleId());
        entity.setVehicleType(routePlan.vehicleType().name());
        entity.setTotalDistanceKm(routePlan.totalDistanceKm());
        entity.setTotalEmissionsKg(routePlan.totalEmissionsKg());
        List<RouteStopEntity> stops = routePlan.stops().stream()
                .map(stop -> toEntity(stop, entity))
                .toList();
        entity.setStops(new ArrayList<>(stops));
        return entity;
    }

    private RoutePlan toDomain(RoutePlanEntity entity) {
        return new RoutePlan(
                entity.getId(),
                ScenarioType.valueOf(entity.getScenarioType()),
                entity.getOperatorId(),
                entity.getVehicleId(),
                VehicleType.valueOf(entity.getVehicleType()),
                entity.getStops().stream().map(this::toDomain).toList(),
                entity.getTotalDistanceKm(),
                entity.getTotalEmissionsKg()
        );
    }

    private RouteStopEntity toEntity(RouteStop stop, RoutePlanEntity routePlan) {
        RouteStopEntity entity = new RouteStopEntity();
        entity.setRoutePlan(routePlan);
        entity.setOrderId(stop.orderId());
        entity.setSequenceNumber(stop.sequence());
        entity.setAddress(stop.address());
        entity.setArea(stop.area());
        entity.setLatitude(stop.latitude());
        entity.setLongitude(stop.longitude());
        entity.setLoadingZoneId(stop.loadingZoneId());
        return entity;
    }

    private RouteStop toDomain(RouteStopEntity entity) {
        return new RouteStop(
                entity.getOrderId(),
                entity.getSequenceNumber(),
                entity.getAddress(),
                entity.getArea(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getLoadingZoneId()
        );
    }

    private DataSpaceRecordEntity toEntity(DataSpaceRecord record) {
        DataSpaceRecordEntity entity = new DataSpaceRecordEntity();
        entity.setId(record.id());
        entity.setRecordType(record.recordType());
        entity.setProviderHash(record.providerHash());
        entity.setSemanticPayload(record.semanticPayload());
        entity.setCreatedAt(record.createdAt());
        return entity;
    }
}
