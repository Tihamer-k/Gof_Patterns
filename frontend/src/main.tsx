import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { AuthDataProvider } from './context/AuthDataContext';
import App from './App';
import './index.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <AuthDataProvider>
      <App />
    </AuthDataProvider>
  </StrictMode>
);
