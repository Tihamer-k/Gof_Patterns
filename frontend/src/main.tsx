import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { I18nProvider } from './context/I18nContext';
import { AuthDataProvider } from './context/AuthDataContext';
import App from './App';
import './index.css';

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <I18nProvider>
      <AuthDataProvider>
        <App />
      </AuthDataProvider>
    </I18nProvider>
  </StrictMode>
);
