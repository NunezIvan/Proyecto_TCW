export const ECOSISTEMA = [
  {
    slug: 'sayana',
    nombre: 'SaYana',
    subtitulo: 'Hub e identidad',
    color: '#7A1C24',
    colorOscuro: '#4A1116',
    logo: '/brand/sayana-logo.png',
    tagline: 'Una sola identidad para toda la universidad',
    estado: 'Disponible ahora',
    descripcion:
      'SaYana es el punto de entrada al ecosistema digital de San Marcos: autentica a la comunidad y al público externo, y reúne las notificaciones, los comprobantes y la administración de todas las aplicaciones en un solo lugar.',
    funcionalidades: [
      {
        icono: 'pi-id-card',
        titulo: 'Identidad dual',
        texto: 'Acceso con correo institucional o externo y validación local de DNI o RUC.',
      },
      {
        icono: 'pi-bell',
        titulo: 'Bandeja central',
        texto: 'Notificaciones de todos los módulos con contador de no leídas y marcado de lectura.',
      },
      {
        icono: 'pi-wallet',
        titulo: 'Wallet de comprobantes',
        texto: 'Boletas y facturas del ecosistema, listas para consultar y descargar.',
      },
      {
        icono: 'pi-chart-bar',
        titulo: 'Administración e indicadores',
        texto: 'Usuarios, roles, catálogos y un dashboard con indicadores de uso y atención.',
      },
    ],
    integracion:
      'Bajo una misma sesión y roles, SaYana conecta Katu, Kipu y Kancha: cada operación de los módulos deja notificaciones y comprobantes en tu hub.',
    demo: 'switcher',
    galeria: [
      { src: '/preview/hub.png', alt: 'Panel del hub SaYana', caption: 'Hub con el conmutador de aplicaciones' },
      { src: '/preview/notificaciones.png', alt: 'Bandeja de notificaciones', caption: 'Bandeja central con contador' },
      { src: '/preview/wallet.png', alt: 'Wallet de comprobantes', caption: 'Mis comprobantes' },
      { src: '/preview/dashboard.png', alt: 'Dashboard de indicadores', caption: 'Dashboard de indicadores' },
    ],
  },
  {
    slug: 'katu',
    nombre: 'Katu',
    subtitulo: 'Pagos y comercio',
    color: '#0D9F6E',
    colorOscuro: '#064E36',
    logo: '/brand/katu-logo.png',
    tagline: 'Paga tus tasas y servicios en minutos',
    estado: 'Disponible ahora',
    descripcion:
      'Katu es el módulo de pagos, tasas y comercio del ecosistema: concentra el tarifario TUPA y los servicios de la universidad en un catálogo claro, con carrito, ticket de pago y comprobantes electrónicos.',
    funcionalidades: [
      {
        icono: 'pi-th-large',
        titulo: 'Catálogo y tarifario TUPA',
        texto: 'Servicios y tasas segmentados por perfil y facultad, con buscador y categorías.',
      },
      {
        icono: 'pi-shopping-cart',
        titulo: 'Carrito y ticket de pago',
        texto: 'Agrega servicios, genera un ticket con vigencia y paga por los canales habilitados.',
      },
      {
        icono: 'pi-credit-card',
        titulo: 'Pago simulado',
        texto: 'Yape, Plin y tarjeta como medios de pago simulados dentro del ecosistema.',
      },
      {
        icono: 'pi-file-check',
        titulo: 'Comprobantes electrónicos',
        texto: 'Boleta o factura con DNI/RUC, disponibles al instante en Mis comprobantes.',
      },
    ],
    integracion:
      'El comprobante que emite Katu valida automáticamente tu trámite en Kipu: ya no subes vouchers, el ecosistema cruza el pago por ti.',
    demo: 'katu',
  },
  {
    slug: 'kipu',
    nombre: 'Kipu',
    subtitulo: 'Trámites y mesa de partes',
    color: '#1D70D6',
    colorOscuro: '#0B3A73',
    logo: '/brand/kipu-logo.png',
    tagline: 'Trámites con seguimiento en tiempo real',
    estado: 'Disponible ahora',
    descripcion:
      'Kipu digitaliza la mesa de partes: catálogo de trámites con plantillas, solicitudes con archivos reales, seguimiento con timeline y revisión documental por requisito.',
    funcionalidades: [
      {
        icono: 'pi-send',
        titulo: 'Wizard de solicitud',
        texto: 'Pasos guiados con datos del solicitante y adjuntos PDF/JPG/PNG por requisito.',
      },
      {
        icono: 'pi-file',
        titulo: 'Catálogo y plantillas',
        texto: 'Trámites por facultad, requisitos, cronograma y formatos descargables.',
      },
      {
        icono: 'pi-clock',
        titulo: 'Seguimiento en vivo',
        texto: 'Estados del expediente y movimientos con fechas, sin llamadas ni colas.',
      },
      {
        icono: 'pi-check-square',
        titulo: 'Revisión documental',
        texto: 'Cada documento se marca Visto/Observado, con revisor, fecha y resumen consolidado.',
      },
    ],
    integracion:
      'Kipu avisa por notificaciones del hub cada vez que tu solicitud cambia de estado y enlaza la tasa con Katu.',
    demo: 'kipu',
  },
  {
    slug: 'kancha',
    nombre: 'Kancha',
    subtitulo: 'Espacios e incidencias',
    color: '#4338CA',
    colorOscuro: '#241C6B',
    logo: '/brand/kancha-logo.png',
    tagline: 'Reserva espacios y reporta incidencias',
    estado: 'Disponible ahora',
    descripcion:
      'Kancha gestiona los espacios de la universidad y su mantenimiento: reserva de recintos con disponibilidad y cotización, y tickets de incidencia geolocalizados con foto y seguimiento.',
    funcionalidades: [
      {
        icono: 'pi-calendar',
        titulo: 'Reserva de recintos',
        texto: 'Disponibilidad por fecha y hora, cotización automática y confirmación.',
      },
      {
        icono: 'pi-camera',
        titulo: 'Tickets con foto y ubicación',
        texto: 'Reporta una incidencia con evidencia y el punto exacto del campus.',
      },
      {
        icono: 'pi-sync',
        titulo: 'Estados de atención',
        texto: 'Reportado, asignado, en atención y resuelto, con responsables y tiempos.',
      },
      {
        icono: 'pi-bell',
        titulo: 'Avisos al instante',
        texto: 'Cada cambio de estado notifica al solicitante y al técnico asignado.',
      },
    ],
    integracion:
      'Kancha apoya la atención del campus y avisa al hub: tú sigues el ticket y el técnico recibe la asignación en su bandeja.',
    demo: 'kancha',
  },
]

export function elementoPorSlug(slug) {
  return ECOSISTEMA.find((elemento) => elemento.slug === (slug || 'sayana'))
}

export const FAQ_GENERAL = [
  {
    pregunta: '¿Cómo ingreso al ecosistema?',
    respuesta:
      'Con tu correo institucional @unmsm.edu.pe o creando una cuenta externa: con DNI si eres persona natural o con RUC si representas a una empresa.',
  },
  {
    pregunta: '¿Cómo pago una tasa o un servicio?',
    respuesta:
      'Busca el servicio en el catálogo, agrégalo al carrito y genera tu ticket de pago. Podrás pagarlo por los canales habilitados dentro de su vigencia.',
  },
  {
    pregunta: '¿Necesito subir el voucher de mi trámite?',
    respuesta:
      'No. El pago realizado en Katu se valida automáticamente al iniciar tu trámite en Kipu: ya no subes comprobantes a mano.',
  },
  {
    pregunta: '¿Cómo sigo mi expediente o mi incidencia?',
    respuesta:
      'Con el seguimiento en línea: cada cambio de estado queda registrado y te llega una notificación a tu bandeja central.',
  },
  {
    pregunta: '¿Dónde veo mis comprobantes?',
    respuesta:
      'En Mis comprobantes: boletas y facturas quedan disponibles para consultar y descargar en cualquier momento.',
  },
  {
    pregunta: '¿Qué aplicaciones forman el ecosistema?',
    respuesta:
      'SaYana (identidad y servicios), Katu (pagos), Kipu (trámites) y Kancha (espacios e incidencias), todas con una sola cuenta.',
  },
]
