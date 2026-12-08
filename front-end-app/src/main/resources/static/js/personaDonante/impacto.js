(function () {
  'use strict';

  var ALTURA_MAXIMA_BARRA = 180;

  function dibujarGraficoImpacto(periodos) {
    var contenedor = document.getElementById('graficoImpacto');
    if (!contenedor || !Array.isArray(periodos) || periodos.length === 0) {
      return;
    }

    var maximo = Math.max.apply(null, periodos.map(function (periodo) {
      return Number(periodo.cantidad) || 0;
    }).concat([1]));

    contenedor.innerHTML = '';

    periodos.forEach(function (periodo) {
      var cantidad = Number(periodo.cantidad) || 0;

      var columna = document.createElement('div');
      columna.className = 'columnaGraficoImpacto';

      var valor = document.createElement('span');
      valor.className = 'valorGraficoImpacto';
      valor.textContent = String(cantidad);

      var barra = document.createElement('div');
      barra.className = 'barraGraficoImpacto';
      barra.setAttribute('aria-hidden', 'true');
      barra.style.height = Math.max(
        4,
        Math.round((cantidad / maximo) * ALTURA_MAXIMA_BARRA)
      ) + 'px';

      var etiqueta = document.createElement('span');
      etiqueta.className = 'etiquetaGraficoImpacto';
      etiqueta.textContent = periodo.etiquetaCorta || periodo.periodo || '';

      columna.appendChild(valor);
      columna.appendChild(barra);
      columna.appendChild(etiqueta);
      contenedor.appendChild(columna);
    });
  }

  document.addEventListener('DOMContentLoaded', function () {
    dibujarGraficoImpacto(window.datosImpacto || []);

    var botonActualizar = document.getElementById('botonActualizarImpacto');
    if (botonActualizar) {
      botonActualizar.addEventListener('click', function () {
        window.location.reload();
      });
    }
  });
})();
