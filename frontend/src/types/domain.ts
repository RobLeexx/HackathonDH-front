export type VehicleType = 'DIESEL_VAN' | 'ELECTRIC_VAN' | 'CARGO_BIKE' | 'WALKING';
export type ScenarioType = 'CURRENT' | 'OPTIMIZED';
export type OrderStatus = 'PENDING' | 'ASSIGNED' | 'DELIVERED';

export interface Operator {
  id: string;
  displayName: string;
  businessType: string;
  anonymizedExternalId: string;
}

export interface Vehicle {
  id: string;
  operatorId: string;
  type: VehicleType;
  capacityKg: number;
  capacityM3: number;
  emissionFactorGramsPerKm: number;
  anonymizedPlateHash: string;
}

export interface DeliveryOrder {
  id: string;
  operatorId: string;
  anonymizedDriverId: string;
  address: string;
  area: string;
  latitude: number;
  longitude: number;
  weightKg: number;
  volumeM3: number;
  requiredVehicleType: VehicleType;
  status: OrderStatus;
}

export interface LoadingZone {
  id: string;
  name: string;
  address: string;
  latitude: number;
  longitude: number;
  capacity: number;
  activeReservations: number;
  timeWindow: string;
}

export interface RouteStop {
  orderId: string;
  sequence: number;
  address: string;
  area: string;
  latitude: number;
  longitude: number;
  loadingZoneId: string;
}

export interface RoutePlan {
  id: string;
  scenarioType: ScenarioType;
  operatorId: string;
  vehicleId: string;
  vehicleType: VehicleType;
  stops: RouteStop[];
  totalDistanceKm: number;
  totalEmissionsKg: number;
}

export interface CarbonEmissionSummary {
  currentKm: number;
  optimizedKm: number;
  currentCo2Kg: number;
  optimizedCo2Kg: number;
  savedCo2Kg: number;
  savingPercentage: number;
  reducedVehicles: number;
}

export interface DemoScenario {
  operators: Operator[];
  vehicles: Vehicle[];
  deliveries: DeliveryOrder[];
  loadingZones: LoadingZone[];
  currentRoutes: RoutePlan[];
  optimizedRoutes: RoutePlan[];
  metrics: CarbonEmissionSummary;
}

export interface ScenarioResult {
  scenario: DemoScenario;
  isMock: boolean;
}
