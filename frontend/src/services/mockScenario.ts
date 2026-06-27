import type { DemoScenario } from '../types/domain';

export const mockScenario: DemoScenario = {
  operators: [
    { id: 'anon-marina', displayName: 'Marina Logistics', businessType: 'Paqueteria urbana', anonymizedExternalId: 'anon-marina' },
    { id: 'anon-horta', displayName: 'Horta Express', businessType: 'Retail y alimentacion', anonymizedExternalId: 'anon-horta' },
    { id: 'anon-turia', displayName: 'Turia Cargo', businessType: 'Microhub cero emisiones', anonymizedExternalId: 'anon-turia' }
  ],
  vehicles: [
    { id: 'veh-diesel', operatorId: 'anon-marina', type: 'DIESEL_VAN', capacityKg: 820, capacityM3: 6.5, emissionFactorGramsPerKm: 180.8, anonymizedPlateHash: 'anon-plate-diesel' },
    { id: 'veh-electric', operatorId: 'anon-horta', type: 'ELECTRIC_VAN', capacityKg: 560, capacityM3: 4.8, emissionFactorGramsPerKm: 0, anonymizedPlateHash: 'anon-plate-electric' },
    { id: 'veh-bike', operatorId: 'anon-turia', type: 'CARGO_BIKE', capacityKg: 80, capacityM3: 1.2, emissionFactorGramsPerKm: 0, anonymizedPlateHash: 'anon-bike' }
  ],
  deliveries: [
    { id: 'DEL-001', operatorId: 'anon-marina', anonymizedDriverId: 'anon-driver-1', address: 'Mercado Central', area: 'Ciutat Vella', latitude: 39.4745, longitude: -0.3798, weightKg: 8, volumeM3: 0.12, requiredVehicleType: 'DIESEL_VAN', status: 'PENDING' },
    { id: 'DEL-002', operatorId: 'anon-marina', anonymizedDriverId: 'anon-driver-1', address: 'Plaza de la Reina', area: 'Ciutat Vella', latitude: 39.4753, longitude: -0.3751, weightKg: 6, volumeM3: 0.08, requiredVehicleType: 'DIESEL_VAN', status: 'PENDING' },
    { id: 'DEL-003', operatorId: 'anon-horta', anonymizedDriverId: 'anon-driver-2', address: 'Calle Colon', area: 'Eixample', latitude: 39.4693, longitude: -0.3708, weightKg: 12, volumeM3: 0.2, requiredVehicleType: 'ELECTRIC_VAN', status: 'PENDING' },
    { id: 'DEL-004', operatorId: 'anon-horta', anonymizedDriverId: 'anon-driver-2', address: 'Calle Literato Azorin', area: 'Ruzafa', latitude: 39.4621, longitude: -0.373, weightKg: 10, volumeM3: 0.18, requiredVehicleType: 'ELECTRIC_VAN', status: 'PENDING' },
    { id: 'DEL-005', operatorId: 'anon-marina', anonymizedDriverId: 'anon-driver-3', address: 'Avenida Blasco Ibanez', area: 'Algiros', latitude: 39.4772, longitude: -0.3498, weightKg: 22, volumeM3: 0.35, requiredVehicleType: 'DIESEL_VAN', status: 'PENDING' },
    { id: 'DEL-006', operatorId: 'anon-horta', anonymizedDriverId: 'anon-driver-4', address: 'Avenida del Puerto', area: 'Camins al Grau', latitude: 39.4641, longitude: -0.3445, weightKg: 18, volumeM3: 0.3, requiredVehicleType: 'ELECTRIC_VAN', status: 'PENDING' },
    { id: 'DEL-007', operatorId: 'anon-turia', anonymizedDriverId: 'anon-driver-5', address: 'Plaza de Benimaclet', area: 'Benimaclet', latitude: 39.4845, longitude: -0.3624, weightKg: 9, volumeM3: 0.1, requiredVehicleType: 'CARGO_BIKE', status: 'PENDING' },
    { id: 'DEL-008', operatorId: 'anon-marina', anonymizedDriverId: 'anon-driver-3', address: 'Calle Archiduque Carlos', area: 'Patraix', latitude: 39.4591, longitude: -0.3967, weightKg: 14, volumeM3: 0.22, requiredVehicleType: 'DIESEL_VAN', status: 'PENDING' },
    { id: 'DEL-009', operatorId: 'anon-turia', anonymizedDriverId: 'anon-driver-5', address: 'Calle Caballeros', area: 'El Carmen', latitude: 39.4776, longitude: -0.378, weightKg: 7, volumeM3: 0.09, requiredVehicleType: 'CARGO_BIKE', status: 'PENDING' },
    { id: 'DEL-010', operatorId: 'anon-horta', anonymizedDriverId: 'anon-driver-4', address: 'Paseo Maritimo Malvarrosa', area: 'Malvarrosa', latitude: 39.4782, longitude: -0.3231, weightKg: 16, volumeM3: 0.25, requiredVehicleType: 'ELECTRIC_VAN', status: 'PENDING' }
  ],
  loadingZones: [
    { id: 'ZC-AYTO', name: 'Ayuntamiento', address: 'Plaza del Ayuntamiento', latitude: 39.4698, longitude: -0.3765, capacity: 4, activeReservations: 2, timeWindow: '08:00-11:00' },
    { id: 'ZC-MERCAT', name: 'Mercado Central', address: 'Avenida Maria Cristina', latitude: 39.4742, longitude: -0.3792, capacity: 3, activeReservations: 2, timeWindow: '07:30-10:30' },
    { id: 'ZC-RUZAFA', name: 'Ruzafa', address: 'Calle Sueca', latitude: 39.4626, longitude: -0.3752, capacity: 2, activeReservations: 1, timeWindow: '09:00-12:00' },
    { id: 'ZC-ALAMEDA', name: 'Alameda', address: 'Paseo de la Alameda', latitude: 39.4726, longitude: -0.3582, capacity: 3, activeReservations: 1, timeWindow: '10:00-13:30' },
    { id: 'ZC-PUERTO', name: 'Puerto', address: 'Avenida del Puerto', latitude: 39.4627, longitude: -0.3331, capacity: 5, activeReservations: 3, timeWindow: '06:30-09:30' }
  ],
  currentRoutes: [
    {
      id: 'current-marina',
      scenarioType: 'CURRENT',
      operatorId: 'anon-marina',
      vehicleId: 'veh-diesel',
      vehicleType: 'DIESEL_VAN',
      totalDistanceKm: 13.8,
      totalEmissionsKg: 2.5,
      stops: [
        { orderId: 'DEL-001', sequence: 1, address: 'Mercado Central', area: 'Ciutat Vella', latitude: 39.4745, longitude: -0.3798, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-002', sequence: 2, address: 'Plaza de la Reina', area: 'Ciutat Vella', latitude: 39.4753, longitude: -0.3751, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-005', sequence: 3, address: 'Avenida Blasco Ibanez', area: 'Algiros', latitude: 39.4772, longitude: -0.3498, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-008', sequence: 4, address: 'Calle Archiduque Carlos', area: 'Patraix', latitude: 39.4591, longitude: -0.3967, loadingZoneId: 'ZC-MERCAT' }
      ]
    },
    {
      id: 'current-horta',
      scenarioType: 'CURRENT',
      operatorId: 'anon-horta',
      vehicleId: 'veh-electric',
      vehicleType: 'ELECTRIC_VAN',
      totalDistanceKm: 12.4,
      totalEmissionsKg: 0,
      stops: [
        { orderId: 'DEL-003', sequence: 1, address: 'Calle Colon', area: 'Eixample', latitude: 39.4693, longitude: -0.3708, loadingZoneId: 'ZC-AYTO' },
        { orderId: 'DEL-004', sequence: 2, address: 'Calle Literato Azorin', area: 'Ruzafa', latitude: 39.4621, longitude: -0.373, loadingZoneId: 'ZC-AYTO' },
        { orderId: 'DEL-006', sequence: 3, address: 'Avenida del Puerto', area: 'Camins al Grau', latitude: 39.4641, longitude: -0.3445, loadingZoneId: 'ZC-AYTO' },
        { orderId: 'DEL-010', sequence: 4, address: 'Paseo Maritimo Malvarrosa', area: 'Malvarrosa', latitude: 39.4782, longitude: -0.3231, loadingZoneId: 'ZC-AYTO' }
      ]
    },
    {
      id: 'current-turia',
      scenarioType: 'CURRENT',
      operatorId: 'anon-turia',
      vehicleId: 'veh-bike',
      vehicleType: 'CARGO_BIKE',
      totalDistanceKm: 4.5,
      totalEmissionsKg: 0,
      stops: [
        { orderId: 'DEL-009', sequence: 1, address: 'Calle Caballeros', area: 'El Carmen', latitude: 39.4776, longitude: -0.378, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-007', sequence: 2, address: 'Plaza de Benimaclet', area: 'Benimaclet', latitude: 39.4845, longitude: -0.3624, loadingZoneId: 'ZC-MERCAT' }
      ]
    }
  ],
  optimizedRoutes: [
    {
      id: 'optimized-centro-cero-emisiones',
      scenarioType: 'OPTIMIZED',
      operatorId: 'dataspace-shared-routing',
      vehicleId: 'veh-bike',
      vehicleType: 'CARGO_BIKE',
      totalDistanceKm: 5.2,
      totalEmissionsKg: 0,
      stops: [
        { orderId: 'DEL-001', sequence: 1, address: 'Mercado Central', area: 'Ciutat Vella', latitude: 39.4745, longitude: -0.3798, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-009', sequence: 2, address: 'Calle Caballeros', area: 'El Carmen', latitude: 39.4776, longitude: -0.378, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-002', sequence: 3, address: 'Plaza de la Reina', area: 'Ciutat Vella', latitude: 39.4753, longitude: -0.3751, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-003', sequence: 4, address: 'Calle Colon', area: 'Eixample', latitude: 39.4693, longitude: -0.3708, loadingZoneId: 'ZC-MERCAT' },
        { orderId: 'DEL-004', sequence: 5, address: 'Calle Literato Azorin', area: 'Ruzafa', latitude: 39.4621, longitude: -0.373, loadingZoneId: 'ZC-MERCAT' }
      ]
    },
    {
      id: 'optimized-urbano-consolidado',
      scenarioType: 'OPTIMIZED',
      operatorId: 'dataspace-shared-routing',
      vehicleId: 'veh-electric',
      vehicleType: 'ELECTRIC_VAN',
      totalDistanceKm: 18.1,
      totalEmissionsKg: 0,
      stops: [
        { orderId: 'DEL-006', sequence: 1, address: 'Avenida del Puerto', area: 'Camins al Grau', latitude: 39.4641, longitude: -0.3445, loadingZoneId: 'ZC-PUERTO' },
        { orderId: 'DEL-010', sequence: 2, address: 'Paseo Maritimo Malvarrosa', area: 'Malvarrosa', latitude: 39.4782, longitude: -0.3231, loadingZoneId: 'ZC-PUERTO' },
        { orderId: 'DEL-005', sequence: 3, address: 'Avenida Blasco Ibanez', area: 'Algiros', latitude: 39.4772, longitude: -0.3498, loadingZoneId: 'ZC-PUERTO' },
        { orderId: 'DEL-007', sequence: 4, address: 'Plaza de Benimaclet', area: 'Benimaclet', latitude: 39.4845, longitude: -0.3624, loadingZoneId: 'ZC-PUERTO' },
        { orderId: 'DEL-008', sequence: 5, address: 'Calle Archiduque Carlos', area: 'Patraix', latitude: 39.4591, longitude: -0.3967, loadingZoneId: 'ZC-PUERTO' }
      ]
    }
  ],
  metrics: {
    currentKm: 30.7,
    optimizedKm: 23.3,
    currentCo2Kg: 2.5,
    optimizedCo2Kg: 0,
    savedCo2Kg: 2.5,
    savingPercentage: 100,
    reducedVehicles: 1
  }
};
