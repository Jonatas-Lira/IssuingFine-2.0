import { useState } from 'react';
import { MapContainer, TileLayer, Marker, Polyline, Popup } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';

import icon from 'leaflet/dist/images/marker-icon.png';
import iconShadow from 'leaflet/dist/images/marker-shadow.png';

let DefaultIcon = L.icon({
  iconUrl: icon,
  shadowUrl: iconShadow,
  iconSize: [25, 41],
  iconAnchor: [12, 41]
});
L.Marker.prototype.options.icon = DefaultIcon;

const TrajectoryMap = () => {
  const [plate, setPlate] = useState('ABC-1234');
  const [points, setPoints] = useState<[number, number][]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const fetchTrajectory = async () => {
    setLoading(true);
    setError(null);
    const query = `
      query {
        trajectoryByPlate(licensePlate: "${plate}") {
          latitude
          longitude
        }
      }
    `;

    try {
      const response = await fetch('http://localhost:8080/api/trajectory/graphql', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ query }),
      });

      const result = await response.json();

      if (result.data && result.data.trajectoryByPlate) {
        const formattedPoints: [number, number][] = result.data.trajectoryByPlate.map((h: any) => [
          h.latitude,
          h.longitude
        ]);
        setPoints(formattedPoints);
      } else {
        setPoints([]);
      }
    } catch (error) {
      console.error("Erro ao buscar dados:", error);
      alert("Erro ao conectar com a API Trajectory");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ padding: '20px' }}>
      <div style={{ marginBottom: '15px' }}>
        <input
          type="text"
          value={plate}
          onChange={(e) => setPlate(e.target.value)}
          placeholder="Digite a placa"
          style={{ padding: '8px', marginRight: '10px' }}
        />
        <button onClick={fetchTrajectory} disabled={loading}>
          {loading ? 'Buscando...' : 'Rastrear Veículo'}
        </button>
        {error && (
          <p style={{ color: 'red', marginTop: '8px' }}>{error}</p>
        )}

      </div>

      <div style={{ height: "500px", width: "100%", borderRadius: "12px", overflow: "hidden", border: "1px solid #333" }}>
        <MapContainer center={[-8.05428, -34.8813]} zoom={13} style={{ height: "100%", width: "100%" }}>
          <TileLayer url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png" />

          {points.length > 0 && (
            <>
              <Polyline positions={points} color="red" weight={4} dashArray="5, 10" />
              {points.map((pos, idx) => (
                <Marker key={idx} position={pos}>
                  <Popup>Passagem {idx + 1} <br /> Placa: {plate}</Popup>
                </Marker>
              ))}
            </>
          )}
        </MapContainer>
      </div>
    </div>
  );
};

export default TrajectoryMap;