document.addEventListener('DOMContentLoaded', function() {
    const botonCampanita = document.getElementById('botonCampanita');
    const menuNotificaciones = document.getElementById('menuNotificaciones');
    const badge = document.getElementById('badgeNotificaciones');
    const contadorTexto = document.getElementById('contadorNotificacionesTexto');
    const contenedorLista = document.getElementById('listaNotificacionesContenedor');

    function formatearFecha(fechaStr) {
        try {
            const d = new Date(fechaStr);
            if (isNaN(d.getTime())) return fechaStr;
            const dia = String(d.getDate()).padStart(2, '0');
            const mes = String(d.getMonth() + 1).padStart(2, '0');
            const anio = d.getFullYear();
            const hora = String(d.getHours()).padStart(2, '0');
            const min = String(d.getMinutes()).padStart(2, '0');
            return `${dia}/${mes}/${anio} ${hora}:${min}`;
        } catch (e) {
            return fechaStr;
        }
    }

    const STORAGE_KEY_VISTAS = 'donatrack_notificaciones_vistas_ids';
    let ultimasNotificaciones = [];

    function obtenerIdsVistos() {
        try {
            const raw = localStorage.getItem(STORAGE_KEY_VISTAS);
            return raw ? new Set(JSON.parse(raw)) : new Set();
        } catch (e) {
            return new Set();
        }
    }

    function marcarTodasComoVistas(lista) {
        try {
            const vistos = obtenerIdsVistos();
            lista.forEach(item => {
                if (item && item.id != null) {
                    vistos.add(item.id);
                }
            });
            localStorage.setItem(STORAGE_KEY_VISTAS, JSON.stringify(Array.from(vistos)));
        } catch (e) {
            // ignorar errores de storage
        }
        if (badge) {
            badge.style.display = 'none';
        }
    }

    function formatearMensaje(texto) {
        if (!texto) return '';
        return texto
            .replace(/https?:\/\/[^/\s]+(\/[^\s]+)/g, '<a href="$1" style="color: var(--colorPrimario); font-weight: 600; text-decoration: underline;">Ver seguimiento en vivo</a>')
            .replace(/(^|\s)(\/(?:personaDonante|entidadBeneficiaria)\/[^\s]+)/g, '$1<a href="$2" style="color: var(--colorPrimario); font-weight: 600; text-decoration: underline;">Ver seguimiento en vivo</a>');
    }

    function cargarNotificaciones(marcarVistasAlCargar = false) {
        fetch('/api/notificaciones')
            .then(r => r.json())
            .then(data => {
                if (Array.isArray(data) && data.length > 0) {
                    ultimasNotificaciones = data;

                    if (marcarVistasAlCargar || (menuNotificaciones && menuNotificaciones.style.display === 'flex')) {
                        marcarTodasComoVistas(data);
                    } else {
                        const vistos = obtenerIdsVistos();
                        const noVistas = data.filter(item => item && item.id != null && !vistos.has(item.id)).length;
                        if (noVistas > 0) {
                            badge.innerText = noVistas > 99 ? '99+' : noVistas;
                            badge.style.display = 'inline-block';
                        } else {
                            badge.style.display = 'none';
                        }
                    }

                    if (contadorTexto) {
                        contadorTexto.innerText = data.length + (data.length === 1 ? ' recibida' : ' recibidas');
                    }

                    contenedorLista.innerHTML = data.map(item => `
                        <div style="padding: 12px 16px; border-bottom: 1px solid #f1f5f9; display: flex; gap: 12px; align-items: flex-start; transition: background-color 0.2s;" onmouseover="this.style.backgroundColor='#f8fafc'" onmouseout="this.style.backgroundColor='transparent'">
                            <div style="width: 32px; height: 32px; border-radius: 50%; background-color: var(--colorPrimarioClaro); color: var(--colorPrimario); display: flex; align-items: center; justify-content: center; flex-shrink: 0; margin-top: 2px;">
                                <i class="fas fa-circle-info" style="font-size: 0.9rem;"></i>
                            </div>
                            <div style="flex: 1; min-width: 0;">
                                <p style="margin: 0; font-size: 0.85rem; color: var(--colorTextoOscuro); line-height: 1.4; word-break: break-word;">${formatearMensaje(item.mensaje)}</p>
                                <span style="display: block; margin-top: 4px; font-size: 0.72rem; color: var(--colorTextoClaro); font-weight: 500;">
                                    <i class="far fa-clock" style="margin-right: 4px;"></i>${item.fechaHora ? formatearFecha(item.fechaHora) : 'Reciente'}
                                </span>
                            </div>
                        </div>
                    `).join('');
                } else {
                    ultimasNotificaciones = [];
                    badge.style.display = 'none';
                    if (contadorTexto) {
                        contadorTexto.innerText = '0 recibidas';
                    }
                    contenedorLista.innerHTML = `
                        <div style="text-align: center; padding: 32px 16px; color: var(--colorTextoClaro);">
                            <i class="fas fa-bell-slash" style="font-size: 2rem; margin-bottom: 8px; opacity: 0.4;"></i>
                            <p style="margin: 0; font-size: 0.88rem; font-weight: 500;">No tenés notificaciones nuevas</p>
                        </div>
                    `;
                }
            })
            .catch(err => {
                console.error('Error cargando notificaciones:', err);
                if (contenedorLista) {
                    contenedorLista.innerHTML = `
                        <div style="text-align: center; padding: 20px; color: var(--colorError); font-size: 0.85rem;">
                            No se pudieron cargar las notificaciones.
                        </div>
                    `;
                }
            });
    }

    if (botonCampanita && menuNotificaciones) {
        cargarNotificaciones(false);

        botonCampanita.addEventListener('click', function(e) {
            e.stopPropagation();
            const isVisible = menuNotificaciones.style.display === 'flex';
            if (isVisible) {
                menuNotificaciones.style.display = 'none';
                botonCampanita.setAttribute('aria-expanded', 'false');
            } else {
                menuNotificaciones.style.display = 'flex';
                botonCampanita.setAttribute('aria-expanded', 'true');
                marcarTodasComoVistas(ultimasNotificaciones);
                cargarNotificaciones(true);
            }
        });

        document.addEventListener('click', function(e) {
            if (!menuNotificaciones.contains(e.target) && !botonCampanita.contains(e.target)) {
                menuNotificaciones.style.display = 'none';
                botonCampanita.setAttribute('aria-expanded', 'false');
            }
        });
    }
});
