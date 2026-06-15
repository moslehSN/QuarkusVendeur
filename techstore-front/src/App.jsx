import ChatVendeur from './ChatVendeur';

function App() {
  return (
    <div style={{ padding: '20px', backgroundColor: '#eceff1', minHeight: '100vh' }}>
      <h1 style={{ textAlign: 'center', color: '#333' }}>Bienvenue sur TechStore</h1>
      {/* On appelle ton composant ici */}
      <ChatVendeur />
    </div>
  );
}

export default App;