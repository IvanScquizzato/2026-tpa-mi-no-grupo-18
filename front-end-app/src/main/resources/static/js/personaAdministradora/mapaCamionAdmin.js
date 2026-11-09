(function () {
    'use strict';

    const mapasInstanciados = {};
    let intervaloPollingActivo = null;

    function crearIconoPin(claseColor, iconoFa, conPulso) {
        const pulsoHtml = conPulso ? '<span class="dt-pin-camion-pulso"></span>' : '';
        return L.divIcon({
            className: 'dt-leaflet-pin-wrapper',
            html: pulsoHtml + '<div class="dt-pin-circulo ' + claseColor + '"><i class="fas ' + iconoFa + '"></i></div>',
            iconSize: conPulso ? [44, 44] : [38, 38],
            iconAnchor: conPulso ? [22, 22] : [19, 19],
            popupAnchor: [0, -20]
        });
    }

    function escaparHtml(str) {
        if (!str) return '';
        return String(str)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    function limpiarPolling() {
        if (intervaloPollingActivo) {
            clearInterval(intervaloPollingActivo);
            intervaloPollingActivo = null;
        }
    }

    function actualizarTelemetriaModal(camionId, pos) {
        if (!pos) return;

        const elTextoProgreso = document.getElementById('textoProgresoCamion-' + camionId);
        const elBarraProgreso = document.getElementById('barraProgresoCamion-' + camionId);
        const elDistancia = document.getElementById('distanciaCamion-' + camionId);
        const elTiempo = document.getElementById('tiempoCamion-' + camionId);
        const elBadgeEstado = document.getElementById('badgeEstadoCamion-' + camionId);
        const elTextoEstado = document.getElementById('textoEstadoCamion-' + camionId);

        const porcentaje = pos.porcentaje !== undefined ? pos.porcentaje : (pos.porcentajeProgreso || 0);
        const pct = Math.min(100, Math.max(0, Math.round(porcentaje)));

        if (elTextoProgreso) elTextoProgreso.textContent = pct + '%';
        if (elBarraProgreso) elBarraProgreso.style.width = pct + '%';

        const estado = pos.estado || 'EN_CAMINO';
        const enDestino = estado === 'DESTINO_ALCANZADO';
        const enDeposito = estado === 'EN_DEPOSITO';
        const enParada = estado === 'EN_PARADA' || pos.enParada === true;

        const kmRestantes = pos.distanciaRestanteKm !== undefined ? pos.distanciaRestanteKm : 0;
        const minRestantes = pos.tiempoRestanteMin !== undefined ? Math.ceil(pos.tiempoRestanteMin) : 0;

        if (elDistancia) {
            elDistancia.textContent = (enDestino || enParada) ? '0.00 km' : kmRestantes.toFixed(2) + ' km';
        }
        if (elTiempo) {
            if (enDestino) {
                elTiempo.textContent = 'Entregado';
            } else if (enParada) {
                elTiempo.textContent = 'En parada';
            } else if (enDeposito) {
                elTiempo.textContent = 'En depósito';
            } else {
                elTiempo.textContent = minRestantes + ' min';
            }
        }

        if (elBadgeEstado && elTextoEstado) {
            elBadgeEstado.classList.remove('enDeposito', 'enViaje', 'completado');
            if (enDestino) {
                elBadgeEstado.classList.add('completado');
                elTextoEstado.textContent = 'Recorrido finalizado';
            } else if (enParada) {
                elBadgeEstado.classList.add('enViaje');
                const numParada = pos.numeroParadaActual ? 'En Parada #' + pos.numeroParadaActual : 'En parada';
                elTextoEstado.textContent = numParada + ' · Entregando';
            } else if (enDeposito) {
                elBadgeEstado.classList.add('enDeposito');
                elTextoEstado.textContent = 'Esperando salida en depósito';
            } else {
                elBadgeEstado.classList.add('enViaje');
                elTextoEstado.textContent = 'En traslado en vivo';
            }
        }
    }

    function abrirSeguimientoCamion(camionId) {
        limpiarPolling();

        const modalEl = document.getElementById('modalRutaActiva-' + camionId);
        const mapEl = document.getElementById('mapaSeguimientoCamion-' + camionId);
        if (!modalEl || !mapEl || typeof L === 'undefined') return;

        const patente = mapEl.dataset.patente || 'Camión';
        const enViaje = mapEl.dataset.enViaje === 'true';
        const origenLat = parseFloat(mapEl.dataset.origenLat) || -34.598500;
        const origenLng = parseFloat(mapEl.dataset.origenLng) || -58.420100;

        const itemsParada = modalEl.querySelectorAll('.itemParadaModal');
        const paradas = [];
        itemsParada.forEach((el, idx) => {
            const lat = parseFloat(el.dataset.paradaLat);
            const lng = parseFloat(el.dataset.paradaLng);
            paradas.push({
                num: el.dataset.paradaNum || (idx + 1),
                nombre: el.dataset.paradaNombre || 'Entidad Beneficiaria',
                direccion: el.dataset.paradaDireccion || '',
                lat: !isNaN(lat) ? lat : (-34.617500 + idx * 0.005),
                lng: !isNaN(lng) ? lng : (-58.367500 - idx * 0.005)
            });
        });

        const destinoFinal = paradas.length > 0
            ? paradas[paradas.length - 1]
            : { lat: -34.617500, lng: -58.367500, nombre: 'Destino' };

        let estadoMapa = mapasInstanciados[camionId];

        if (!estadoMapa) {
            const map = L.map(mapEl, {
                zoomControl: true,
                scrollWheelZoom: true
            }).setView([origenLat, origenLng], 13);

            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                maxZoom: 19,
                attribution: '&copy; OpenStreetMap'
            }).addTo(map);

            const iconOrigen = crearIconoPin('dt-pin-origen', 'fa-warehouse', false);
            const iconDestino = crearIconoPin('dt-pin-destino', 'fa-hand-holding-heart', false);
            const iconCamion = crearIconoPin('dt-pin-camion', 'fa-truck', enViaje);

            const boundsPoints = [[origenLat, origenLng]];

            L.marker([origenLat, origenLng], { icon: iconOrigen })
                .addTo(map)
                .bindPopup('<strong>Depósito Central DonaTrack</strong><br>Av. Medrano 951, CABA');

            paradas.forEach((p) => {
                boundsPoints.push([p.lat, p.lng]);
                L.marker([p.lat, p.lng], { icon: iconDestino })
                    .addTo(map)
                    .bindPopup(
                        '<strong>Parada #' + escaparHtml(p.num) + ': ' + escaparHtml(p.nombre) + '</strong><br>' +
                        escaparHtml(p.direccion)
                    );
            });

            const markerCamion = L.marker([origenLat, origenLng], {
                icon: iconCamion,
                zIndexOffset: 1000
            }).addTo(map);
            markerCamion.bindPopup('<strong>Camión ' + escaparHtml(patente) + '</strong>');

            if (boundsPoints.length > 1) {
                const bounds = L.latLngBounds(boundsPoints);
                map.fitBounds(bounds, { padding: [35, 35] });
            }

            estadoMapa = {
                map: map,
                markerCamion: markerCamion,
                boundsPoints: boundsPoints
            };
            mapasInstanciados[camionId] = estadoMapa;

            // Asegurar geometría cargada en backend
            fetch('/api/rutas/calcular?iniciarSiActivo=' + encodeURIComponent(enViaje), {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({
                    origenLat: origenLat,
                    origenLng: origenLng,
                    destinoLat: destinoFinal.lat,
                    destinoLng: destinoFinal.lng
                })
            }).catch(() => {});
        }

        setTimeout(() => {
            estadoMapa.map.invalidateSize();
            if (estadoMapa.boundsPoints.length > 1) {
                estadoMapa.map.fitBounds(L.latLngBounds(estadoMapa.boundsPoints), { padding: [35, 35] });
            }
        }, 180);

        function consultarPosicion() {
            const url = '/api/rutas/posicion-actual?camionId=' + encodeURIComponent(camionId) +
                '&destinoLat=' + encodeURIComponent(destinoFinal.lat) +
                '&destinoLng=' + encodeURIComponent(destinoFinal.lng);

            fetch(url)
                .then(r => (r.ok && r.status === 200) ? r.json() : null)
                .then(pos => {
                    if (pos && pos.latitud !== undefined && pos.longitud !== undefined) {
                        estadoMapa.markerCamion.setLatLng([pos.latitud, pos.longitud]);
                        actualizarTelemetriaModal(camionId, pos);
                    }
                })
                .catch(() => {});
        }

        consultarPosicion();
        intervaloPollingActivo = setInterval(consultarPosicion, 1000);
    }

    function verificarHashModal() {
        const hash = window.location.hash || '';
        if (hash.startsWith('#modalRutaActiva-')) {
            const camionId = hash.replace('#modalRutaActiva-', '');
            if (camionId) {
                abrirSeguimientoCamion(camionId);
            }
        } else {
            limpiarPolling();
        }
    }

    window.addEventListener('hashchange', verificarHashModal);
    document.addEventListener('DOMContentLoaded', () => {
        verificarHashModal();

        document.querySelectorAll('a[href^="#modalRutaActiva-"]').forEach(link => {
            link.addEventListener('click', () => {
                const href = link.getAttribute('href') || '';
                const camionId = href.replace('#modalRutaActiva-', '');
                if (camionId) {
                    setTimeout(() => abrirSeguimientoCamion(camionId), 100);
                }
            });
        });
    });
})();
