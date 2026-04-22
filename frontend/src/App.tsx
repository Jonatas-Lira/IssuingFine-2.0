import TrajectoryMap from './components/TrajectoryMap';
import './index.css';

function App() {
  return (
    <div className="container">
      <header style={{ padding: '20px', textAlign: 'center', backgroundColor: '#282c34', color: 'white', marginBottom: '20px' }}>
        <h1>SMT - Sistema de Monitorização de Tráfego</h1>
        <p>Visualização de Trajetória em Tempo Real</p>
      </header>
      
      <main style={{ padding: '0 20px' }}>
        <TrajectoryMap />
      </main>
    </div>
  );
}

export default App;