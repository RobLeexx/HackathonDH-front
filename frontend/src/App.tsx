import { useEffect, useMemo, useState } from 'react';
import {
  AlertCircle,
  Bike,
  Database,
  Leaf,
  MapPin,
  RefreshCw,
  Route,
  Sparkles,
  Truck
} from 'lucide-react';
import { MapView } from './components/MapView';
import { MetricCard } from './components/MetricCard';
import { ApiService } from './services/api';
import type { DemoScenario, VehicleType } from './types/domain';

type ScenarioMode = 'current' | 'optimized';

function formatNumber(value: number, digits = 1) {
  return new Intl.NumberFormat('es-ES', {
    maximumFractionDigits: digits,
    minimumFractionDigits: digits
  }).format(value);
}

function vehicleLabel(type: VehicleType) {
  return {
    DIESEL_VAN: 'Furgoneta diesel',
    ELECTRIC_VAN: 'Furgoneta electrica',
    CARGO_BIKE: 'Bicicleta de carga',
    WALKING: 'Reparto a pie'
  }[type];
}

export default function App() {
  const [scenario, setScenario] = useState<DemoScenario | null>(null);
  const [mode, setMode] = useState<ScenarioMode>('current');
  const [isMock, setIsMock] = useState(false);
  const [isLoading, setIsLoading] = useState(true);
  const [isOptimizing, setIsOptimizing] = useState(false);

  async function loadScenario() {
    setIsLoading(true);
    const result = await ApiService.getScenario();
    setScenario(result.scenario);
    setIsMock(result.isMock);
    setIsLoading(false);
  }

  async function optimizeRoutes() {
    setIsOptimizing(true);
    const result = await ApiService.optimizeRoutes();
    if (scenario) {
      setScenario({
        ...scenario,
        optimizedRoutes: result.routes,
        metrics: result.metrics
      });
    }
    setIsMock(result.isMock);
    setMode('optimized');
    setIsOptimizing(false);
  }

  useEffect(() => {
    void loadScenario();
  }, []);

  const metrics = scenario?.metrics;
  const selectedRoutes = useMemo(() => {
    if (!scenario) {
      return [];
    }
    return mode === 'current' ? scenario.currentRoutes : scenario.optimizedRoutes;
  }, [scenario, mode]);

  if (!scenario || !metrics) {
    return (
      <main className="app-shell app-shell--loading">
        <div className="loading-block">
          <RefreshCw className="spin" size={24} aria-hidden="true" />
          <span>{isLoading ? 'Cargando escenario logistico...' : 'Preparando datos demo...'}</span>
        </div>
      </main>
    );
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">Valencia Data Spaces Hub</p>
          <h1>CO2LastMile Data Space</h1>
        </div>
        <div className="topbar__actions">
          {isMock && (
            <div className="status-pill status-pill--warning">
              <AlertCircle size={16} aria-hidden="true" />
              <span>Backend no disponible: datos demo locales</span>
            </div>
          )}
          <button className="button button--ghost" type="button" onClick={loadScenario} title="Actualizar datos">
            <RefreshCw size={17} aria-hidden="true" />
            <span>Actualizar</span>
          </button>
          <button className="button button--primary" type="button" onClick={optimizeRoutes} disabled={isOptimizing}>
            <Sparkles size={18} aria-hidden="true" />
            <span>{isOptimizing ? 'Optimizando...' : 'Optimizar rutas'}</span>
          </button>
        </div>
      </header>

      <section className="metrics-grid" aria-label="Metricas de escenario">
        <MetricCard label="Km actuales" value={`${formatNumber(metrics.currentKm)} km`} helper="Escenario por operador" icon={Route} />
        <MetricCard label="Km optimizados" value={`${formatNumber(metrics.optimizedKm)} km`} helper="Rutas consolidadas" icon={Route} tone="success" />
        <MetricCard label="CO2 actual" value={`${formatNumber(metrics.currentCo2Kg, 2)} kg`} helper="Emisiones directas" icon={Truck} tone="warning" />
        <MetricCard label="CO2 optimizado" value={`${formatNumber(metrics.optimizedCo2Kg, 2)} kg`} helper="Con vehiculo bajo en emisiones" icon={Leaf} tone="success" />
        <MetricCard label="Ahorro CO2" value={`${formatNumber(metrics.savingPercentage, 0)}%`} helper={`${formatNumber(metrics.savedCo2Kg, 2)} kg evitados`} icon={Leaf} tone="success" />
        <MetricCard label="Vehiculos reducidos" value={`${metrics.reducedVehicles}`} helper="Menos rutas redundantes" icon={Bike} tone="success" />
      </section>

      <section className="workspace">
        <div className="map-panel">
          <div className="map-toolbar">
            <div className="segmented-control" role="tablist" aria-label="Seleccion de escenario">
              <button
                type="button"
                className={mode === 'current' ? 'is-active' : ''}
                onClick={() => setMode('current')}
              >
                Escenario actual
              </button>
              <button
                type="button"
                className={mode === 'optimized' ? 'is-active' : ''}
                onClick={() => setMode('optimized')}
              >
                Escenario optimizado
              </button>
            </div>
            <div className="legend">
              <span><i className="legend__line legend__line--current" />Actual</span>
              <span><i className="legend__line legend__line--optimized" />Optimizado</span>
              <span><i className="legend__dot" />Entrega</span>
              <span><i className="legend__zone" />Carga/descarga</span>
            </div>
          </div>
          <MapView
            deliveries={scenario.deliveries}
            loadingZones={scenario.loadingZones}
            currentRoutes={scenario.currentRoutes}
            optimizedRoutes={scenario.optimizedRoutes}
            mode={mode}
          />
        </div>

        <aside className="side-panel">
          <section>
            <div className="panel-heading">
              <Database size={17} aria-hidden="true" />
              <h2>Operadores</h2>
            </div>
            <div className="list">
              {scenario.operators.map((operator) => (
                <article className="list-row" key={operator.id}>
                  <strong>{operator.displayName}</strong>
                  <span>{operator.businessType}</span>
                </article>
              ))}
            </div>
          </section>

          <section>
            <div className="panel-heading">
              <Truck size={17} aria-hidden="true" />
              <h2>Vehiculos</h2>
            </div>
            <div className="list">
              {scenario.vehicles.map((vehicle) => (
                <article className="list-row list-row--split" key={vehicle.id}>
                  <div>
                    <strong>{vehicleLabel(vehicle.type)}</strong>
                    <span>{formatNumber(vehicle.capacityKg, 0)} kg · {formatNumber(vehicle.capacityM3, 1)} m3</span>
                  </div>
                  <b>{formatNumber(vehicle.emissionFactorGramsPerKm, 1)} g/km</b>
                </article>
              ))}
            </div>
          </section>

          <section>
            <div className="panel-heading">
              <MapPin size={17} aria-hidden="true" />
              <h2>Entregas</h2>
            </div>
            <div className="delivery-grid">
              {scenario.deliveries.map((delivery) => (
                <article className="delivery-chip" key={delivery.id}>
                  <strong>{delivery.id}</strong>
                  <span>{delivery.area}</span>
                </article>
              ))}
            </div>
          </section>

          <section>
            <div className="panel-heading">
              <MapPin size={17} aria-hidden="true" />
              <h2>Reservas carga/descarga</h2>
            </div>
            <div className="list">
              {scenario.loadingZones.map((zone) => (
                <article className="list-row list-row--split" key={zone.id}>
                  <div>
                    <strong>{zone.name}</strong>
                    <span>{zone.timeWindow}</span>
                  </div>
                  <b>{zone.activeReservations}/{zone.capacity}</b>
                </article>
              ))}
            </div>
          </section>

          <section>
            <div className="panel-heading">
              <Route size={17} aria-hidden="true" />
              <h2>Rutas visibles</h2>
            </div>
            <div className="list">
              {selectedRoutes.map((route) => (
                <article className="list-row list-row--split" key={route.id}>
                  <div>
                    <strong>{route.id.replaceAll('-', ' ')}</strong>
                    <span>{route.stops.length} paradas · {vehicleLabel(route.vehicleType)}</span>
                  </div>
                  <b>{formatNumber(route.totalDistanceKm)} km</b>
                </article>
              ))}
            </div>
          </section>
        </aside>
      </section>
    </main>
  );
}
