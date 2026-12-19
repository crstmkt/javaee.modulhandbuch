import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router'
import './index.css'
import App from './App.tsx'

// BrowserRouter statt des Hash-Routers von react-admin: echte Pfade wie /modulhandbuecher/1/planer,
// die Spring Boot für Deep-Links auf index.html zurückfallen lässt.
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <App />
    </BrowserRouter>
  </StrictMode>,
)
