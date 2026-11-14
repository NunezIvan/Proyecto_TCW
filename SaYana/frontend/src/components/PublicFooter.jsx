import { Link } from 'react-router-dom'

export default function PublicFooter({ credito }) {
  return (
    <footer className="public-footer">
      <img src="/brand/sayana-logo.png" alt="SaYana — eKoSysteM" className="public-footer-logo" />
      <span>SaYana · Ecosistema digital UNMSM</span>
      {credito ? (
        <span>
          Imagen del hero:{' '}
          <a
            href="https://commons.wikimedia.org/wiki/File:CCSM-UNMSM_Casona_de_San_Marcos_y_Parque_Univesitario.jpg"
            target="_blank"
            rel="noreferrer"
          >
            Kanon6996
          </a>{' '}
          · CC BY 3.0 · Wikimedia Commons
        </span>
      ) : (
        <Link to="/">Volver al inicio</Link>
      )}
    </footer>
  )
}
