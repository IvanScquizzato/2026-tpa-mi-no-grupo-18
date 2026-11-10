document.addEventListener('DOMContentLoaded', () => {
    const calleInput = document.getElementById('calle');
    const alturaInput = document.getElementById('altura');
    const latitudInput = document.getElementById('latitud');
    const longitudInput = document.getElementById('longitud');
    const contenedorGeo = document.getElementById('contenedorGeocodificacion');
    const estadoBadge = document.getElementById('geocodificacionEstado');
    const estadoIcono = document.getElementById('geocodificacionIcono');
    const estadoTexto = document.getElementById('geocodificacionTexto');
    const form = document.querySelector('form.formularioRegistroRepresentante');

    if (!calleInput || !alturaInput) return;

    let mapa = null;
    let marcador = null;
    let timerDebounce = null;
    let enCurso = false;

    function mostrarEstado(tipo, texto) {
        if (!contenedorGeo || !estadoBadge) return;
        contenedorGeo.style.display = 'block';

        estadoBadge.className = 'geocodificacionEstado';
        if (tipo === 'cargando') {
            estadoBadge.classList.add('geoCargando');
            estadoIcono.className = 'fas fa-spinner fa-spin';
        } else if (tipo === 'exito') {
            estadoBadge.classList.add('geoExito');
            estadoIcono.className = 'fas fa-location-dot';
        } else if (tipo === 'advertencia') {
            estadoBadge.classList.add('geoAdvertencia');
            estadoIcono.className = 'fas fa-triangle-exclamation';
        }
        estadoTexto.textContent = texto;
    }

    function inicializarOActualizarMapa(lat, lng) {
        if (typeof L === 'undefined') {
            console.warn('Leaflet no está cargado');
            return;
        }

        const mapaEl = document.getElementById('mapaEntidad');
        if (!mapaEl) return;

        if (!mapa) {
            mapa = L.map('mapaEntidad').setView([lat, lng], 15);
            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                maxZoom: 19,
                attribution: '&copy; OpenStreetMap'
            }).addTo(mapa);

            marcador = L.marker([lat, lng], { draggable: true }).addTo(mapa);

            marcador.on('dragend', () => {
                const pos = marcador.getLatLng();
                latitudInput.value = pos.lat.toFixed(6);
                longitudInput.value = pos.lng.toFixed(6);
                mostrarEstado('exito', `Ubicación ajustada: (${pos.lat.toFixed(4)}, ${pos.lng.toFixed(4)})`);
            });
        } else {
            mapa.setView([lat, lng], 15);
            if (marcador) {
                marcador.setLatLng([lat, lng]);
            }
        }

        setTimeout(() => {
            if (mapa) mapa.invalidateSize();
        }, 150);
    }

    async function buscarCoordenadas() {
        const calle = calleInput.value.trim();
        const altura = alturaInput.value.trim();

        if (!calle || !altura) return null;

        enCurso = true;
        mostrarEstado('cargando', `Buscando ubicación de ${calle} ${altura}...`);

        const query = `${calle} ${altura}, CABA, Argentina`;
        const url = `https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(query)}&format=json&limit=1`;

        try {
            const resp = await fetch(url);
            if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
            const data = await resp.json();

            if (data && data.length > 0) {
                const lat = parseFloat(data[0].lat);
                const lng = parseFloat(data[0].lon);

                latitudInput.value = lat;
                longitudInput.value = lng;

                mostrarEstado('exito', `Ubicación detectada: ${calle} ${altura} (${lat.toFixed(4)}, ${lng.toFixed(4)})`);
                inicializarOActualizarMapa(lat, lng);
                enCurso = false;
                return { lat, lng };
            } else {
                // Si no se encuentra la altura exacta, fallback al centro de CABA permitiendo mover el marcador
                const fallbackLat = -34.6037;
                const fallbackLng = -58.3816;
                latitudInput.value = fallbackLat;
                longitudInput.value = fallbackLng;

                mostrarEstado('advertencia', 'No se encontró la dirección exacta. Podés arrastrar el marcador al lugar correcto.');
                inicializarOActualizarMapa(fallbackLat, fallbackLng);
                enCurso = false;
                return null;
            }
        } catch (err) {
            console.warn('Error al geocodificar dirección con OpenStreetMap:', err);
            mostrarEstado('advertencia', 'No se pudo conectar con el mapa. Se asignará ubicación por defecto.');
            enCurso = false;
            return null;
        }
    }

    function solicitarGeocodificacionConDebounce() {
        clearTimeout(timerDebounce);
        const calle = calleInput.value.trim();
        const altura = alturaInput.value.trim();

        if (calle && altura) {
            timerDebounce = setTimeout(() => {
                buscarCoordenadas();
            }, 700);
        }
    }

    calleInput.addEventListener('input', solicitarGeocodificacionConDebounce);
    alturaInput.addEventListener('input', solicitarGeocodificacionConDebounce);
    calleInput.addEventListener('blur', () => {
        if (calleInput.value.trim() && alturaInput.value.trim() && !latitudInput.value) {
            buscarCoordenadas();
        }
    });
    alturaInput.addEventListener('blur', () => {
        if (calleInput.value.trim() && alturaInput.value.trim() && !latitudInput.value) {
            buscarCoordenadas();
        }
    });

    if (form) {
        form.addEventListener('submit', async (e) => {
            const calle = calleInput.value.trim();
            const altura = alturaInput.value.trim();

            if (calle && altura && (!latitudInput.value || latitudInput.value === '')) {
                if (!enCurso) {
                    e.preventDefault();
                    await buscarCoordenadas();
                    form.submit();
                }
            }
        });
    }

    // Si ya viene con valores precargados
    if (calleInput.value.trim() && alturaInput.value.trim()) {
        if (latitudInput.value && longitudInput.value) {
            const lat = parseFloat(latitudInput.value);
            const lng = parseFloat(longitudInput.value);
            mostrarEstado('exito', `Ubicación cargada: (${lat.toFixed(4)}, ${lng.toFixed(4)})`);
            inicializarOActualizarMapa(lat, lng);
        } else {
            buscarCoordenadas();
        }
    }
});
