import { REPARTIDOR_ID } from './config.js';
import {
  get,
  post,
  mostrarMensaje,
  badgeEstado,
  formatearFecha,
  hoyISO,
  haceDiasISO,
  ultimoMensaje,
} from './api.js';

const FINALIZADOS = ['ENTREGADO', 'NO_ENTREGADO'];

// ---------- Utilidades ----------
function alternarCargando(boton, cargando, textoCargando = 'Procesando...') {
  if (cargando) {
    if (!boton.dataset.textoOriginal) {
      boton.dataset.textoOriginal = boton.textContent.trim();
    }
    boton.disabled = true;
    boton.innerHTML = `<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>${textoCargando}`;
  } else {
    boton.disabled = false;
    boton.textContent = boton.dataset.textoOriginal || '';
  }
}

// ---------- Referencias del DOM ----------
const listaPendientes = document.getElementById('listaPendientes');
const pendientesVacio = document.getElementById('pendientesVacio');
const listaEnRuta = document.getElementById('listaEnRuta');
const enRutaVacio = document.getElementById('enRutaVacio');

const detalleManifiesto = document.getElementById('detalleManifiesto');
const detalleTitulo = document.getElementById('detalleTitulo');
const detalleEstado = document.getElementById('detalleEstado');
const detalleInfo = document.getElementById('detalleInfo');
const detalleVacio = document.getElementById('detalleVacio');
const contenedorTablaDetalle = document.getElementById('contenedorTablaDetalle');
const tablaDetalle = document.getElementById('tablaDetalle');
const listaDetalleMovil = document.getElementById('listaDetalleMovil');
const btnOcultarDetalle = document.getElementById('btnOcultarDetalle');
const btnCerrarManifiesto = document.getElementById('btnCerrarManifiesto');

const modalEntregaEl = document.getElementById('modalEntrega');
const formEntrega = document.getElementById('formEntrega');
const recibidoPor = document.getElementById('recibidoPor');
const entregaInfo = document.getElementById('entregaInfo');
const btnRegistrarEntrega = document.getElementById('btnRegistrarEntrega');

const modalNoEntregaEl = document.getElementById('modalNoEntrega');
const formNoEntrega = document.getElementById('formNoEntrega');
const observacion = document.getElementById('observacion');
const noEntregaInfo = document.getElementById('noEntregaInfo');
const btnRegistrarNoEntrega = document.getElementById('btnRegistrarNoEntrega');

const modalEntrega = new bootstrap.Modal(modalEntregaEl);
const modalNoEntrega = new bootstrap.Modal(modalNoEntregaEl);

let manifiestoActual = null;
let enviosActuales = [];
let envioSeleccionado = null;

// ---------- Listas de manifiestos ----------
async function cargarPendientes() {
  try {
    const lista = await get(`/api/reparto/manifiestos/pendientes?repartidorId=${REPARTIDOR_ID}`);
    pintarManifiestos(listaPendientes, pendientesVacio, lista ?? [], ultimoMensaje);
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function cargarEnRuta() {
  try {
    const data = await get(
      `/api/despachos/manifiestos?fechaDesde=${haceDiasISO(30)}&fechaHasta=${hoyISO()}&repartidorId=${REPARTIDOR_ID}&estado=EN_RUTA&page=1&size=100`
    );
    pintarManifiestos(listaEnRuta, enRutaVacio, data?.contenido ?? [], ultimoMensaje);
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  }
}

async function cargarManifiestos() {
  await cargarPendientes();
  await cargarEnRuta();
}

function pintarManifiestos(contenedor, vacioEl, lista, mensajeVacio) {
  contenedor.replaceChildren();

  const hay = lista.length > 0;
  vacioEl.classList.toggle('d-none', hay);
  if (!hay) {
    vacioEl.textContent = mensajeVacio || 'No hay manifiestos.';
  }

  lista.forEach((manifiesto) => contenedor.appendChild(tarjetaManifiesto(manifiesto)));
}

function tarjetaManifiesto(manifiesto) {
  const columna = document.createElement('div');
  columna.className = 'col';

  const card = document.createElement('div');
  card.className = 'card h-100';
  card.innerHTML = `
    <div class="card-body d-flex flex-column">
      <div class="d-flex justify-content-between align-items-start gap-2 mb-3">
        <h3 class="h6 mb-0"></h3>
        <span class="badge-slot"></span>
      </div>
      <dl class="meta mb-3">
        <div><dt>Envíos</dt><dd class="total"></dd></div>
        <div><dt>Creado</dt><dd class="creado"></dd></div>
        <div><dt>Salida</dt><dd class="salida"></dd></div>
      </dl>
      <div class="d-grid gap-2 mt-auto"></div>
    </div>`;

  card.querySelector('h3').textContent = manifiesto.zona;
  card.querySelector('.badge-slot').innerHTML = badgeEstado(manifiesto.estado);

  card.querySelector('.total').textContent = String(manifiesto.totalEnvios ?? 0);
  card.querySelector('.creado').textContent = formatearFecha(manifiesto.fechaCreacion);
  card.querySelector('.salida').textContent = manifiesto.fechaSalida
    ? formatearFecha(manifiesto.fechaSalida)
    : 'Sin salida';

  const acciones = card.querySelector('.d-grid');

  if (manifiesto.estado === 'PREPARADO') {
    const btnIniciar = document.createElement('button');
    btnIniciar.type = 'button';
    btnIniciar.className = 'btn btn-primary';
    btnIniciar.textContent = 'Iniciar ruta';
    btnIniciar.addEventListener('click', () => iniciarRuta(manifiesto, btnIniciar));
    acciones.appendChild(btnIniciar);
  }

  const btnVer = document.createElement('button');
  btnVer.type = 'button';
  btnVer.className = 'btn btn-outline-secondary';
  btnVer.textContent = 'Ver envíos';
  btnVer.addEventListener('click', () => verEnvios(manifiesto, btnVer));
  acciones.appendChild(btnVer);

  columna.appendChild(card);
  return columna;
}

// ---------- Acciones sobre el manifiesto ----------
async function iniciarRuta(manifiesto, boton) {
  if (!confirm(`¿Iniciar ruta con el manifiesto de la zona "${manifiesto.zona}"?`)) {
    return;
  }

  alternarCargando(boton, true, 'Iniciando...');
  try {
    await post(`/api/reparto/manifiestos/${manifiesto.id}/salida`, { repartidorId: REPARTIDOR_ID });
    mostrarMensaje(ultimoMensaje || 'Reparto iniciado correctamente.', 'success');
    await cargarManifiestos();
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(boton, false);
  }
}

async function verEnvios(manifiesto, boton) {
  alternarCargando(boton, true, 'Cargando...');
  try {
    const envios = await get(`/api/despachos/manifiestos/${manifiesto.id}/envios`);
    manifiestoActual = manifiesto;
    enviosActuales = envios ?? [];
    pintarDetalle();
    detalleManifiesto.classList.remove('d-none');
    detalleManifiesto.scrollIntoView({ behavior: 'auto', block: 'start' });
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(boton, false);
  }
}

function ocultarDetalle() {
  detalleManifiesto.classList.add('d-none');
  manifiestoActual = null;
  enviosActuales = [];
}

// ---------- Detalle de envíos ----------
function pintarDetalle() {
  if (!manifiestoActual) {
    return;
  }

  detalleTitulo.textContent = `Manifiesto · ${manifiestoActual.zona}`;
  detalleEstado.innerHTML = badgeEstado(manifiestoActual.estado);
  detalleInfo.textContent = `${enviosActuales.length} envío(s) en el manifiesto`;

  tablaDetalle.replaceChildren();
  listaDetalleMovil.replaceChildren();

  const hay = enviosActuales.length > 0;
  detalleVacio.classList.toggle('d-none', hay);
  contenedorTablaDetalle.classList.toggle('oculto', !hay);
  if (!hay) {
    detalleVacio.textContent = 'El manifiesto no tiene envíos.';
  }

  enviosActuales.forEach((envio) => {
    tablaDetalle.appendChild(filaDetalle(envio));
    listaDetalleMovil.appendChild(tarjetaDetalleMovil(envio));
  });

  actualizarBotonCierre();
}

function filaDetalle(envio) {
  const fila = document.createElement('tr');

  [
    envio.codigoSeguimiento,
    envio.nombreDestinatario,
    envio.telefonoDestinatario,
    envio.direccionEntrega,
    envio.ciudadEntrega,
  ].forEach((texto) => {
    const celda = document.createElement('td');
    celda.textContent = texto ?? '';
    fila.appendChild(celda);
  });

  const celdaEstado = document.createElement('td');
  celdaEstado.innerHTML = badgeEstado(envio.estado);
  fila.appendChild(celdaEstado);

  const celdaAcciones = document.createElement('td');
  celdaAcciones.className = 'text-end';
  agregarAccionesEnvio(envio, celdaAcciones, false);
  fila.appendChild(celdaAcciones);

  return fila;
}

function tarjetaDetalleMovil(envio) {
  const card = document.createElement('div');
  card.className = 'card';
  card.innerHTML = `
    <div class="card-body d-flex flex-column gap-2">
      <div class="d-flex justify-content-between align-items-start gap-2">
        <span class="fw-semibold codigo"></span>
        <span class="estado-slot"></span>
      </div>
      <div>
        <p class="mb-0 fw-medium destinatario"></p>
        <p class="mb-0 small texto-vacio telefono"></p>
      </div>
      <div class="small">
        <p class="mb-0 texto-vacio direccion"></p>
        <p class="mb-0 texto-vacio ciudad"></p>
      </div>
      <div class="mt-2 acciones"></div>
    </div>`;

  card.querySelector('.codigo').textContent = envio.codigoSeguimiento ?? '';
  card.querySelector('.estado-slot').innerHTML = badgeEstado(envio.estado);
  card.querySelector('.destinatario').textContent = envio.nombreDestinatario ?? '';
  card.querySelector('.telefono').textContent = `Tel. ${envio.telefonoDestinatario ?? '—'}`;
  card.querySelector('.direccion').textContent = envio.direccionEntrega ?? '';
  card.querySelector('.ciudad').textContent = envio.ciudadEntrega ?? '';

  agregarAccionesEnvio(envio, card.querySelector('.acciones'), true);

  return card;
}

function agregarAccionesEnvio(envio, contenedor, movil) {
  if (manifiestoActual?.estado !== 'EN_RUTA' || envio.estado !== 'EN_RUTA') {
    return;
  }

  const grupo = document.createElement('div');
  grupo.className = movil ? 'd-grid gap-2' : 'd-flex gap-2 justify-content-end';

  const btnEntregado = document.createElement('button');
  btnEntregado.type = 'button';
  btnEntregado.className = movil ? 'btn btn-outline-success' : 'btn btn-accion btn-outline-success';
  btnEntregado.textContent = 'Entregado';
  btnEntregado.addEventListener('click', () => abrirEntrega(envio));

  const btnNoEntregado = document.createElement('button');
  btnNoEntregado.type = 'button';
  btnNoEntregado.className = movil ? 'btn btn-outline-danger' : 'btn btn-accion btn-outline-danger';
  btnNoEntregado.textContent = 'No entregado';
  btnNoEntregado.addEventListener('click', () => abrirNoEntrega(envio));

  grupo.append(btnEntregado, btnNoEntregado);
  contenedor.appendChild(grupo);
}

async function recargarDetalle() {
  if (!manifiestoActual) {
    return;
  }

  const envios = await get(`/api/despachos/manifiestos/${manifiestoActual.id}/envios`);
  enviosActuales = envios ?? [];
  pintarDetalle();
}

// ---------- Modales de entrega / no entrega ----------
function abrirEntrega(envio) {
  envioSeleccionado = envio;
  formEntrega.reset();
  entregaInfo.textContent = `${envio.codigoSeguimiento} · ${envio.nombreDestinatario}`;
  modalEntrega.show();
  modalEntregaEl.addEventListener('shown.bs.modal', () => recibidoPor.focus(), { once: true });
}

function abrirNoEntrega(envio) {
  envioSeleccionado = envio;
  formNoEntrega.reset();
  noEntregaInfo.textContent = `${envio.codigoSeguimiento} · ${envio.nombreDestinatario}`;
  modalNoEntrega.show();
  modalNoEntregaEl.addEventListener('shown.bs.modal', () => observacion.focus(), { once: true });
}

formEntrega.addEventListener('submit', async (evento) => {
  evento.preventDefault();

  if (!manifiestoActual || !envioSeleccionado) {
    return;
  }

  alternarCargando(btnRegistrarEntrega, true, 'Registrando...');
  try {
    await post(
      `/api/reparto/manifiestos/${manifiestoActual.id}/envios/${encodeURIComponent(envioSeleccionado.codigoSeguimiento)}/entrega`,
      { repartidorId: REPARTIDOR_ID, recibidoPor: recibidoPor.value.trim() }
    );
    modalEntrega.hide();
    mostrarMensaje(ultimoMensaje || 'Entrega registrada correctamente.', 'success');
    await recargarDetalle();
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(btnRegistrarEntrega, false);
  }
});

formNoEntrega.addEventListener('submit', async (evento) => {
  evento.preventDefault();

  if (!manifiestoActual || !envioSeleccionado) {
    return;
  }

  alternarCargando(btnRegistrarNoEntrega, true, 'Registrando...');
  try {
    await post(
      `/api/reparto/manifiestos/${manifiestoActual.id}/envios/${encodeURIComponent(envioSeleccionado.codigoSeguimiento)}/no-entrega`,
      { repartidorId: REPARTIDOR_ID, observacion: observacion.value.trim() }
    );
    modalNoEntrega.hide();
    mostrarMensaje(ultimoMensaje || 'No entrega registrada correctamente.', 'success');
    await recargarDetalle();
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(btnRegistrarNoEntrega, false);
  }
});

// ---------- Cierre del manifiesto ----------
function actualizarBotonCierre() {
  const listo =
    Boolean(manifiestoActual) &&
    manifiestoActual.estado === 'EN_RUTA' &&
    enviosActuales.length > 0 &&
    enviosActuales.every((envio) => FINALIZADOS.includes(envio.estado));

  if (btnCerrarManifiesto.dataset.busy !== '1') {
    btnCerrarManifiesto.disabled = !listo;
  }
}

btnOcultarDetalle.addEventListener('click', ocultarDetalle);

btnCerrarManifiesto.addEventListener('click', async () => {
  if (!manifiestoActual) {
    return;
  }

  if (!confirm('¿Cerrar el manifiesto? Esta acción no se puede deshacer.')) {
    return;
  }

  btnCerrarManifiesto.dataset.busy = '1';
  alternarCargando(btnCerrarManifiesto, true, 'Cerrando...');
  try {
    await post(`/api/reparto/manifiestos/${manifiestoActual.id}/cierre`, { repartidorId: REPARTIDOR_ID });
    mostrarMensaje(ultimoMensaje || 'Manifiesto cerrado correctamente.', 'success');
    ocultarDetalle();
    await cargarManifiestos();
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    btnCerrarManifiesto.dataset.busy = '0';
    alternarCargando(btnCerrarManifiesto, false);
    actualizarBotonCierre();
  }
});

// ---------- Arranque ----------
cargarManifiestos();
