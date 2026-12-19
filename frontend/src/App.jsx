/**
 * Componente raíz: dibuja el encabezado y decide qué página mostrar
 * según la dirección del navegador (rutas de React Router).
 */
import { Navigate, Route, Routes } from 'react-router';
import Encabezado from './componentes/Encabezado.jsx';
import ClientesPage from './features/clientes/ClientesPage.jsx';
import ClienteFormPage from './features/clientes/ClienteFormPage.jsx';

function App() {
  return (
    <>
      <Encabezado />
      <main className="contenido">
        <Routes>
          <Route path="/" element={<Navigate to="/admin/clientes" replace />} />
          <Route path="/admin/clientes" element={<ClientesPage />} />
          <Route path="/admin/clientes/nuevo" element={<ClienteFormPage />} />
          <Route path="/admin/clientes/:id/editar" element={<ClienteFormPage />} />
          <Route path="*" element={<p>Página no encontrada.</p>} />
        </Routes>
      </main>
    </>
  );
}

export default App;