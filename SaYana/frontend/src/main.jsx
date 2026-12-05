import { createRoot } from 'react-dom/client'
import { PrimeReactProvider } from 'primereact/api'
import 'primeicons/primeicons.css'
import 'primeflex/primeflex.css'
import './theme/tokens.css'
import './theme/sayana.css'
import './theme/resenas.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <PrimeReactProvider value={{ ripple: true }}>
    <App />
  </PrimeReactProvider>,
)
