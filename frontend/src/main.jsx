/**
 * Punto de entrada del frontend. Monta la aplicación React dentro del
 * <div id="root"> de index.html y activa el enrutador.
 */
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router';
import App from './App.jsx';
import './estilos/variables.css';
import './estilos/estilos.css';

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
);