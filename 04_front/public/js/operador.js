import { OPERADOR_ID, REPARTIDOR_ID } from './config.js';
import {
  get,
  post,
  mostrarMensaje,
  formatearFecha,
  hoyISO,
  haceDiasISO,
  ultimoMensaje,
} from './api.js';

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

// ---------- Buscador de clientes ----------
const buscarClienteInput = document.getElementById('buscarCliente');
const btnBuscarCliente = document.getElementById('btnBuscarCliente');
const resultadosClientes = document.getElementById('resultadosClientes');
const clienteSeleccionadoTexto = document.getElementById('clienteSeleccionado');

let clienteSeleccionado = null;

async function buscarClientes() {
  const filtro = buscarClienteInput.value.trim();
  alternarCargando(btnBuscarCliente, true, 'Buscando...');
  try {
    const data = await get(`/api/clientes?filtro=${encodeURIComponent(filtro)}&page=1&size=10`);
    pintarClientes(data?.contenido ?? []);
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(btnBuscarCliente, false);
  }
}

function pintarClientes(clientes) {
  resultadosClientes.replaceChildren();

  if (!clientes.length) {
    const vacio = document.createElement('div');
    vacio.className = 'list-group-item texto-vacio small';
    vacio.textContent = 'No se encontraron clientes.';
    resultadosClientes.appendChild(vacio);
    return;
  }

  clientes.forEach((cliente) => {
    const boton = document.createElement('button');
    boton.type = 'button';
    boton.className = 'list-group-item list-group-item-action d-flex flex-wrap justify-content-between gap-2';
    boton.dataset.id = cliente.id;

    const nombre = document.createElement('span');
    nombre.className = 'fw-semibold';
    nombre.textContent = cliente.nombreCompleto;

    const documento = document.createElement('span');
    documento.className = 'texto-vacio small';
    documento.textContent = cliente.numeroDocumento;

    boton.append(nombre, documento);
    boton.addEventListener('click', () => seleccionarCliente(cliente, boton));
    resultadosClientes.appendChild(boton);
  });
}

function seleccionarCliente(cliente, boton) {
  clienteSeleccionado = cliente;
  clienteSeleccionadoTexto.textContent = `Cliente seleccionado: ${cliente.nombreCompleto} (${cliente.numeroDocumento})`;
  [...resultadosClientes.children].forEach((hijo) => hijo.classList.remove('active'));
  boton.classList.add('active');
}

btnBuscarCliente.addEventListener('click', buscarClientes);
buscarClienteInput.addEventListener('keydown', (evento) => {
  if (evento.key === 'Enter') {
    evento.preventDefault();
    buscarClientes();
  }
});

// ---------- Paquetes dinámicos ----------
const paquetesContenedor = document.getElementById('paquetes');
const paquetesVacio = document.getElementById('paquetesVacio');

function actualizarPaquetesVacio() {
  paquetesVacio.classList.toggle('d-none', paquetesContenedor.children.length > 0);
}

function agregarFilaPaquete() {
  const fila = document.createElement('div');
  fila.className = 'row g-2 align-items-end fila-paquete';
  fila.innerHTML = `
    <div class="col-12 col-md-7">
      <label class="form-label">Descripción</label>
      <input class="form-control" data-campo="descripcion" maxlength="250" required>
    </div>
    <div class="col-8 col-md-3">
      <label class="form-label">Peso (kg)</label>
      <input type="number" class="form-control" data-campo="pesoKg" min="0.01" step="0.01" required>
    </div>
    <div class="col-4 col-md-2">
      <button type="button" class="btn btn-outline-secondary w-100 btn-quitar-paquete">Quitar</button>
    </div>`;

  fila.querySelector('.btn-quitar-paquete').addEventListener('click', () => {
    fila.remove();
    actualizarPaquetesVacio();
  });

  paquetesContenedor.appendChild(fila);
  actualizarPaquetesVacio();
}

document.getElementById('btnAgregarPaquete').addEventListener('click', agregarFilaPaquete);

// ---------- Crear envío ----------
const formEnvio = document.getElementById('formEnvio');
const btnCrearEnvio = document.getElementById('btnCrearEnvio');
const resultadoEnvio = document.getElementById('resultadoEnvio');

function limpiarFormularioEnvio() {
  formEnvio.reset();
  paquetesContenedor.replaceChildren();
  actualizarPaquetesVacio();
  resultadosClientes.replaceChildren();
  clienteSeleccionado = null;
  clienteSeleccionadoTexto.textContent = 'Ningún cliente seleccionado.';
}

formEnvio.addEventListener('submit', async (evento) => {
  evento.preventDefault();

  if (!clienteSeleccionado) {
    mostrarMensaje('Selecciona un cliente antes de crear el envío.', 'danger');
    return;
  }

  const paquetes = [...paquetesContenedor.querySelectorAll('.fila-paquete')].map((fila) => ({
    descripcion: fila.querySelector('[data-campo="descripcion"]').value.trim(),
    pesoKg: Number(fila.querySelector('[data-campo="pesoKg"]').value),
  }));

  if (paquetes.some((p) => !p.descripcion || !(p.pesoKg > 0))) {
    mostrarMensaje('Completa la descripción y un peso mayor a 0.01 kg en cada paquete.', 'danger');
    return;
  }

  const valor = (nombre) => formEnvio.elements[nombre].value.trim();

  const body = {
    clienteId: clienteSeleccionado.id,
    nombreRemitente: valor('nombreRemitente'),
    contenido: valor('contenido') || null,
    nombreDestinatario: valor('nombreDestinatario'),
    telefonoDestinatario: valor('telefonoDestinatario'),
    direccionEntrega: valor('direccionEntrega'),
    referenciaEntrega: valor('referenciaEntrega') || null,
    ciudadEntrega: valor('ciudadEntrega'),
    registradoPor: OPERADOR_ID,
    paquetes,
  };

  alternarCargando(btnCrearEnvio, true, 'Creando...');
  try {
    const data = await post('/api/envios', body);
    mostrarMensaje(ultimoMensaje || 'Envío registrado correctamente.', 'success');

    resultadoEnvio.replaceChildren();
    const alerta = document.createElement('div');
    alerta.className = 'aviso';
    alerta.textContent = `Envío creado. Código de seguimiento: ${data.codigoSeguimiento}`;
    resultadoEnvio.appendChild(alerta);

    limpiarFormularioEnvio();
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(btnCrearEnvio, false);
  }
});

// ---------- Crear manifiesto ----------
const formManifiesto = document.getElementById('formManifiesto');
const fechaDesde = document.getElementById('fechaDesde');
const fechaHasta = document.getElementById('fechaHasta');
const btnBuscarEnvios = document.getElementById('btnBuscarEnvios');
const tablaEnvios = document.getElementById('tablaEnvios');
const contenedorTablaEnvios = document.getElementById('contenedorTablaEnvios');
const enviosVacio = document.getElementById('enviosVacio');
const zona = document.getElementById('zona');
const btnCrearManifiesto = document.getElementById('btnCrearManifiesto');
const contadorSeleccion = document.getElementById('contadorSeleccion');
const resultadoManifiesto = document.getElementById('resultadoManifiesto');

fechaDesde.value = haceDiasISO(30);
fechaHasta.value = hoyISO();

formManifiesto.addEventListener('submit', (evento) => evento.preventDefault());
tablaEnvios.addEventListener('change', actualizarBotonManifiesto);

function codigosMarcados() {
  return [...tablaEnvios.querySelectorAll('input[type="checkbox"]:checked')].map((checkbox) => checkbox.value);
}

function actualizarBotonManifiesto() {
  const total = codigosMarcados().length;
  contadorSeleccion.textContent = `${total} envío${total === 1 ? '' : 's'} seleccionado${total === 1 ? '' : 's'}`;
  if (btnCrearManifiesto.dataset.busy !== '1') {
    btnCrearManifiesto.disabled = total === 0;
  }
}

function pintarEnvios(envios) {
  tablaEnvios.replaceChildren();

  envios.forEach((envio) => {
    const fila = document.createElement('tr');

    const celdaCheck = document.createElement('td');
    const checkbox = document.createElement('input');
    checkbox.type = 'checkbox';
    checkbox.className = 'form-check-input';
    checkbox.value = envio.codigoSeguimiento;
    checkbox.setAttribute('aria-label', `Seleccionar envío ${envio.codigoSeguimiento}`);
    celdaCheck.appendChild(checkbox);
    fila.appendChild(celdaCheck);

    [
      { texto: envio.codigoSeguimiento },
      { texto: envio.nombreDestinatario },
      { texto: envio.direccionEntrega, clase: 'd-none d-md-table-cell' },
      { texto: envio.ciudadEntrega, clase: 'd-none d-md-table-cell' },
      { texto: formatearFecha(envio.fechaRegistro), clase: 'd-none d-lg-table-cell' },
    ].forEach(({ texto, clase }) => {
      const celda = document.createElement('td');
      if (clase) {
        celda.className = clase;
      }
      celda.textContent = texto ?? '';
      fila.appendChild(celda);
    });

    tablaEnvios.appendChild(fila);
  });

  const hay = envios.length > 0;
  contenedorTablaEnvios.classList.toggle('d-none', !hay);
  enviosVacio.classList.toggle('d-none', hay);
  if (!hay) {
    enviosVacio.textContent = ultimoMensaje || 'No hay envíos en estado INGRESADO para el rango seleccionado.';
  }

  actualizarBotonManifiesto();
}

async function cargarEnvios() {
  if (!fechaDesde.value || !fechaHasta.value) {
    mostrarMensaje('Indica las fechas desde y hasta.', 'danger');
    return;
  }

  alternarCargando(btnBuscarEnvios, true, 'Buscando...');
  try {
    const data = await get(
      `/api/envios?fechaDesde=${fechaDesde.value}&fechaHasta=${fechaHasta.value}&estado=INGRESADO&page=1&size=100`
    );
    pintarEnvios(data?.contenido ?? []);
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    alternarCargando(btnBuscarEnvios, false);
  }
}

btnBuscarEnvios.addEventListener('click', cargarEnvios);

btnCrearManifiesto.addEventListener('click', async () => {
  const codigos = codigosMarcados();
  if (!codigos.length) {
    return;
  }

  if (!zona.value.trim()) {
    mostrarMensaje('La zona es obligatoria.', 'danger');
    zona.focus();
    return;
  }

  const body = {
    repartidorId: REPARTIDOR_ID,
    zona: zona.value.trim(),
    registradoPor: OPERADOR_ID,
    codigosSeguimiento: codigos,
  };

  btnCrearManifiesto.dataset.busy = '1';
  alternarCargando(btnCrearManifiesto, true, 'Creando...');
  try {
    const data = await post('/api/despachos/manifiestos', body);
    mostrarMensaje(ultimoMensaje || 'Manifiesto creado correctamente.', 'success');

    resultadoManifiesto.replaceChildren();
    const alerta = document.createElement('div');
    alerta.className = 'aviso';
    alerta.textContent = `Manifiesto ${data.id} creado con ${data.totalEnvios} envío(s).`;
    resultadoManifiesto.appendChild(alerta);

    zona.value = '';
    await cargarEnvios();
  } catch (error) {
    mostrarMensaje(error.message, 'danger');
  } finally {
    btnCrearManifiesto.dataset.busy = '0';
    alternarCargando(btnCrearManifiesto, false);
    actualizarBotonManifiesto();
  }
});

actualizarPaquetesVacio();
