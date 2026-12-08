document.addEventListener('DOMContentLoaded', () => {
    inicializarFiltrosMisiones();
    inicializarActualizacionEnVivo();
});

const URL_CONTENIDO_INCENTIVOS = '/personaDonante/incentivos/contenido';
const ENDPOINT_WS_INCENTIVOS = '/ws-incentivos';
const DESTINO_INCENTIVOS = '/user/queue/incentivos';
const ESPERA_AGRUPACION_MS = 300;
const ESPERA_RECONEXION_INICIAL_MS = 1000;
const ESPERA_RECONEXION_MAXIMA_MS = 30000;

let temporizadorRefresco = null;
let temporizadorReconexion = null;
let esperaReconexion = ESPERA_RECONEXION_INICIAL_MS;
let clienteStomp = null;
let refrescoEnCurso = false;
let refrescoPendiente = false;

function inicializarFiltrosMisiones() {
    const pestanas = document.querySelectorAll('.pestanaCategoriaMision');
    const buscador = document.getElementById('buscadorMisiones');
    const tarjetas = document.querySelectorAll('#listaMisiones .tarjetaMision');
    if (tarjetas.length === 0) return;

    let categoriaActiva = 'Todas';

    function aplicarFiltros() {
        const texto = (buscador?.value || '').trim().toLowerCase();

        tarjetas.forEach((tarjeta) => {
            const coincideCategoria = categoriaActiva === 'Todas' || tarjeta.dataset.categoria === categoriaActiva;
            const coincideTexto = texto === '' || tarjeta.textContent.toLowerCase().includes(texto);
            tarjeta.hidden = !(coincideCategoria && coincideTexto);
        });
    }

    pestanas.forEach((pestana) => {
        pestana.addEventListener('click', () => {
            pestanas.forEach((p) => p.classList.remove('activa'));
            pestana.classList.add('activa');
            categoriaActiva = pestana.dataset.categoria;
            aplicarFiltros();
        });
    });

    buscador?.addEventListener('input', aplicarFiltros);
}

/* ---------------------------------------------------------------------------
 * Actualización en vivo: el evento de RabbitMQ solo es una señal; la vista
 * pide el fragmento SSR y lo reemplaza sin recargar la página ni hacer polling.
 * ------------------------------------------------------------------------- */

function inicializarActualizacionEnVivo() {
    document.getElementById('botonActualizarIncentivos')
        ?.addEventListener('click', () => refrescarContenido());
    conectarActualizacionEnVivo();
}

function conectarActualizacionEnVivo() {
    if (typeof SockJS === 'undefined' || typeof Stomp === 'undefined') {
        mostrarAvisoDesconectado();
        programarReconexion();
        return;
    }

    const socket = new SockJS(ENDPOINT_WS_INCENTIVOS);
    const cliente = Stomp.over(socket);
    clienteStomp = cliente;
    cliente.debug = null;

    cliente.connect({}, () => {
        esperaReconexion = ESPERA_RECONEXION_INICIAL_MS;
        ocultarAvisoDesconectado();
        cliente.subscribe(DESTINO_INCENTIVOS, programarRefresco);
    }, () => {
        if (clienteStomp === cliente) {
            clienteStomp = null;
        }
        mostrarAvisoDesconectado();
        programarReconexion();
    });
}

function programarReconexion() {
    if (temporizadorReconexion !== null) return;

    const espera = esperaReconexion;
    esperaReconexion = Math.min(esperaReconexion * 2, ESPERA_RECONEXION_MAXIMA_MS);
    temporizadorReconexion = window.setTimeout(() => {
        temporizadorReconexion = null;
        conectarActualizacionEnVivo();
    }, espera);
}

function programarRefresco() {
    if (temporizadorRefresco !== null) {
        window.clearTimeout(temporizadorRefresco);
    }
    temporizadorRefresco = window.setTimeout(() => {
        temporizadorRefresco = null;
        refrescarContenido();
    }, ESPERA_AGRUPACION_MS);
}

async function refrescarContenido() {
    if (refrescoEnCurso) {
        refrescoPendiente = true;
        return;
    }

    const boton = document.getElementById('botonActualizarIncentivos');
    refrescoEnCurso = true;
    if (boton) boton.disabled = true;

    try {
        const respuesta = await fetch(URL_CONTENIDO_INCENTIVOS, {
            credentials: 'same-origin',
            headers: { 'X-Requested-With': 'XMLHttpRequest' }
        });

        if (respuesta.redirected) {
            window.location.href = '/login';
            return;
        }
        if (!respuesta.ok) {
            mostrarAvisoRefresco();
            return;
        }

        const html = await respuesta.text();
        const contenedor = document.getElementById('contenidoIncentivos');
        if (!contenedor) return;

        contenedor.outerHTML = html;
        ocultarAvisoRefresco();
        inicializarFiltrosMisiones();
    } catch (error) {
        mostrarAvisoRefresco();
    } finally {
        refrescoEnCurso = false;
        if (boton) boton.disabled = false;
        if (refrescoPendiente) {
            refrescoPendiente = false;
            programarRefresco();
        }
    }
}

function mostrarAvisoDesconectado() {
    const aviso = document.getElementById('avisoActualizacionIncentivos');
    if (aviso) aviso.hidden = false;
}

function ocultarAvisoDesconectado() {
    const aviso = document.getElementById('avisoActualizacionIncentivos');
    if (aviso) aviso.hidden = true;
}

function mostrarAvisoRefresco() {
    const aviso = document.getElementById('avisoRefrescoIncentivos');
    if (aviso) aviso.hidden = false;
}

function ocultarAvisoRefresco() {
    const aviso = document.getElementById('avisoRefrescoIncentivos');
    if (aviso) aviso.hidden = true;
}
