import { useEffect, useRef } from 'react';
import L from 'leaflet';
import type { DeliveryOrder, LoadingZone, RoutePlan } from '../types/domain';

interface MapViewProps {
  deliveries: DeliveryOrder[];
  loadingZones: LoadingZone[];
  currentRoutes: RoutePlan[];
  optimizedRoutes: RoutePlan[];
  mode: 'current' | 'optimized';
}

const valenciaCenter: L.LatLngExpression = [39.4699, -0.3763];

export function MapView({ deliveries, loadingZones, currentRoutes, optimizedRoutes, mode }: MapViewProps) {
  const containerRef = useRef<HTMLDivElement | null>(null);
  const mapRef = useRef<L.Map | null>(null);
  const layerRef = useRef<L.LayerGroup | null>(null);

  useEffect(() => {
    if (!containerRef.current || mapRef.current) {
      return;
    }

    mapRef.current = L.map(containerRef.current, {
      center: valenciaCenter,
      zoom: 13,
      zoomControl: false
    });
    L.control.zoom({ position: 'bottomright' }).addTo(mapRef.current);
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '&copy; OpenStreetMap contributors',
      maxZoom: 19
    }).addTo(mapRef.current);
    layerRef.current = L.layerGroup().addTo(mapRef.current);
  }, []);

  useEffect(() => {
    const map = mapRef.current;
    const layer = layerRef.current;
    if (!map || !layer) {
      return;
    }

    layer.clearLayers();

    loadingZones.forEach((zone) => {
      const occupancy = `${zone.activeReservations}/${zone.capacity}`;
      const marker = L.marker([zone.latitude, zone.longitude], {
        icon: L.divIcon({
          className: 'zone-marker',
          html: `<span>${occupancy}</span>`,
          iconSize: [40, 40],
          iconAnchor: [20, 20]
        })
      }).bindPopup(`<strong>${zone.name}</strong><br>${zone.address}<br>Reservas: ${occupancy}<br>${zone.timeWindow}`);
      marker.addTo(layer);
    });

    deliveries.forEach((delivery) => {
      const marker = L.circleMarker([delivery.latitude, delivery.longitude], {
        radius: 6,
        color: '#12324a',
        weight: 2,
        fillColor: '#f2c94c',
        fillOpacity: 0.95
      }).bindPopup(`<strong>${delivery.id}</strong><br>${delivery.address}<br>${delivery.area}`);
      marker.addTo(layer);
    });

    drawRoutes(layer, currentRoutes, mode === 'current' ? 0.95 : 0.18, ['#f97316', '#ef4444'], loadingZones);
    drawRoutes(layer, optimizedRoutes, mode === 'optimized' ? 0.95 : 0.18, ['#16a34a', '#0ea5e9'], loadingZones);

    const points: L.LatLngExpression[] = [
      ...deliveries.map((delivery) => [delivery.latitude, delivery.longitude] as L.LatLngExpression),
      ...loadingZones.map((zone) => [zone.latitude, zone.longitude] as L.LatLngExpression)
    ];
    if (points.length > 0) {
      map.fitBounds(L.latLngBounds(points), { padding: [28, 28], maxZoom: 14 });
    }
  }, [deliveries, loadingZones, currentRoutes, optimizedRoutes, mode]);

  return <div className="map-view" ref={containerRef} aria-label="Mapa logistico de Valencia" />;
}

function drawRoutes(
  layer: L.LayerGroup,
  routes: RoutePlan[],
  opacity: number,
  palette: string[],
  loadingZones: LoadingZone[]
) {
  routes.forEach((route, index) => {
    const firstZone = loadingZones.find((zone) => zone.id === route.stops[0]?.loadingZoneId);
    const coordinates: L.LatLngExpression[] = [
      ...(firstZone ? [[firstZone.latitude, firstZone.longitude] as L.LatLngExpression] : []),
      ...route.stops.map((stop) => [stop.latitude, stop.longitude] as L.LatLngExpression),
      ...(firstZone ? [[firstZone.latitude, firstZone.longitude] as L.LatLngExpression] : [])
    ];

    if (coordinates.length < 2) {
      return;
    }

    L.polyline(coordinates, {
      color: palette[index % palette.length],
      weight: opacity > 0.5 ? 5 : 3,
      opacity,
      lineCap: 'round',
      lineJoin: 'round'
    })
      .bindPopup(`<strong>${route.id}</strong><br>${route.totalDistanceKm} km<br>${route.totalEmissionsKg} kg CO2`)
      .addTo(layer);
  });
}
