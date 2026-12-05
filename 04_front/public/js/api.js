// Helper HTTP de la API de operaciones.
// Devuelve siempre `data` y lanza un Error con `detail`/`title` + `errores` si falla.
import { API_BASE } from './config.js';

// Último `mensaje` devuelto por la API (para mensajes de listas vacías).
export let ultimoMensaje = '';

function urlCompleta(url) {
  if (/^https?:\/\//i.test(url)) {
    return url;
  }
  const base = API_BASE.replace(/\/+$/, '');
  const ruta = url.replace(/^\/api(?=\/|$)/, '');
  return base + (ruta.startsWith('/') ? ruta : `/${ruta}`);
}

async function request(url, options = {}) {
  let respuesta;
  try {
    respuesta = await fetch(urlCompleta(url), options);
  } catch {
    throw new Error(
      'No se pudo conectar con la API. Verifica que esté corriendo y que permita CORS desde este origen.'
    );
  }

  const tipo = respuesta.headers.get('content-type') || '';
  const json = tipo.includes('json') ? await respuesta.json() : null;

  if (respuesta.ok) {
    ultimoMensaje = json?.mensaje ?? '';
    return json?.data;
  }

  const detalle = json?.detail || json?.title || `Error ${respuesta.status}`;
  const errores = Array.isArray(json?.errores) ? json.errores : [];
  const texto = errores.length
    ? `${detalle}: ${errores.map((e) => `${e.campo}: ${e.mensaje}`).join('; ')}`
    : detalle;

  const error = new Error(texto);
  error.errores = errores;
  throw error;
}

export function get(url) {
  return request(url);
}

export function post(url, body) {
  return request(url, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
}

const TOAST_DURACION = 15000;

const TOAST_TIPOS = {
  success: 'aviso-toast-success',
  danger: 'aviso-toast-danger',
  secondary: 'aviso-toast-secondary',
};

export function mostrarMensaje(texto, tipo = 'success') {
  const claseTipo = TOAST_TIPOS[tipo] ?? TOAST_TIPOS.secondary;

  let contenedor = document.getElementById('toast-container');
  if (!contenedor) {
    contenedor = document.createElement('div');
    contenedor.id = 'toast-container';
    contenedor.className = 'toast-container';
    document.body.appendChild(contenedor);
  }

  const aviso = document.createElement('div');
  aviso.className = `aviso-toast ${claseTipo}`;
  aviso.setAttribute('role', tipo === 'danger' ? 'alert' : 'status');
  aviso.setAttribute('aria-live', tipo === 'danger' ? 'assertive' : 'polite');

  const punto = document.createElement('span');
  punto.className = 'aviso-toast-punto';
  punto.setAttribute('aria-hidden', 'true');

  const cuerpo = document.createElement('span');
  cuerpo.className = 'aviso-toast-texto';
  cuerpo.textContent = texto;

  const cerrar = document.createElement('button');
  cerrar.type = 'button';
  cerrar.className = 'aviso-toast-cerrar';
  cerrar.setAttribute('aria-label', 'Cerrar');
  cerrar.textContent = '×';

  aviso.append(punto, cuerpo, cerrar);
  contenedor.appendChild(aviso);

  let temporizador;
  const quitar = () => {
    clearTimeout(temporizador);
    aviso.classList.remove('visible');
    aviso.addEventListener('transitionend', () => aviso.remove(), { once: true });
    setTimeout(() => aviso.remove(), 400);
  };

  cerrar.addEventListener('click', quitar);
  temporizador = setTimeout(quitar, TOAST_DURACION);

  requestAnimationFrame(() => {
    requestAnimationFrame(() => aviso.classList.add('visible'));
  });
}

const CLASES_ESTADO = {
  INGRESADO: 'bg-secondary-subtle text-secondary-emphasis',
  PREPARADO: 'bg-secondary-subtle text-secondary-emphasis',
  ASIGNADO_A_REPARTIDOR: 'bg-primary-subtle text-primary-emphasis',
  EN_RUTA: 'bg-primary-subtle text-primary-emphasis',
  ENTREGADO: 'bg-success-subtle text-success-emphasis',
  NO_ENTREGADO: 'bg-danger-subtle text-danger-emphasis',
  CERRADO: 'bg-dark text-white',
};

export function badgeEstado(estado) {
  const clase = CLASES_ESTADO[estado] || 'bg-secondary-subtle text-secondary-emphasis';
  return `<span class="badge ${clase}">${escaparHtml(estado ?? '')}</span>`;
}

export function formatearFecha(iso) {
  if (!iso) return '—';
  const fecha = new Date(iso);
  return Number.isNaN(fecha.getTime()) ? '—' : fecha.toLocaleString('es-PE');
}

function aISO(fecha) {
  const anio = fecha.getFullYear();
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  return `${anio}-${mes}-${dia}`;
}

export function hoyISO() {
  return aISO(new Date());
}

export function haceDiasISO(n) {
  const fecha = new Date();
  fecha.setDate(fecha.getDate() - n);
  return aISO(fecha);
}

function escaparHtml(texto) {
  return String(texto)
    .replaceAll('&', '&amp;')
    .replaceAll('<', '&lt;')
    .replaceAll('>', '&gt;')
    .replaceAll('"', '&quot;')
    .replaceAll("'", '&#39;');
}
