document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('.formularioDonacion').forEach(inicializarFormularioDonacion);
});

function inicializarFormularioDonacion(form) {
    const filas = Array.from(form.querySelectorAll('.filaDonacionInsumo'));
    const boton = form.querySelector('.botonConfirmarDonacion');
    if (!boton) return;
    const textoBase = 'Confirmar donación';

    function filaValida(fila) {
        const check = fila.querySelector('.checkInsumo');
        const cant = fila.querySelector('.campoCantidadDonacion');
        if (!check || !cant) return false;
        if (check.disabled || !check.checked) return false;
        const valor = Number(cant.value);
        const max = Number(cant.max);
        return Number.isFinite(valor) && valor >= 1 && valor <= max;
    }

    function seleccionadas() {
        return filas.filter((fila) => {
            const check = fila.querySelector('.checkInsumo');
            return check && !check.disabled && check.checked;
        });
    }

    function actualizar() {
        filas.forEach((fila) => {
            const check = fila.querySelector('.checkInsumo');
            const cant = fila.querySelector('.campoCantidadDonacion');
            const habilitada = check && !check.disabled && check.checked;
            fila.classList.toggle('seleccionada', !!habilitada);
            if (cant) {
                cant.disabled = !habilitada;
                if (!habilitada) {
                    cant.classList.remove('error');
                } else {
                    const valor = Number(cant.value);
                    const max = Number(cant.max);
                    const invalida = cant.value !== '' && (!Number.isFinite(valor) || valor < 1 || valor > max);
                    cant.classList.toggle('error', invalida);
                }
            }
        });

        const sel = seleccionadas();
        const todasValidas = sel.length > 0 && sel.every(filaValida);
        boton.disabled = !todasValidas;
        boton.textContent = sel.length > 0 ? `${textoBase} (${sel.length})` : textoBase;
    }

    filas.forEach((fila) => {
        const check = fila.querySelector('.checkInsumo');
        const cant = fila.querySelector('.campoCantidadDonacion');
        if (check) check.addEventListener('change', actualizar);
        if (cant) {
            cant.addEventListener('input', () => {
                const max = Number(cant.max);
                let valor = Number(cant.value);
                if (cant.value !== '' && Number.isFinite(valor) && valor > max) {
                    cant.value = String(max);
                }
                actualizar();
            });
        }
    });

    form.addEventListener('submit', (evento) => {
        const sel = seleccionadas();
        if (sel.length === 0 || !sel.every(filaValida)) {
            evento.preventDefault();
            actualizar();
        }
    });

    actualizar();
}
