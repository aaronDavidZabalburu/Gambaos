(function () {
    'use strict';

    const COLORES = {
        'pendiente': '#64748b',
        'en-proceso': '#3b82f6',
        'bloqueado': '#ef4444',
        'finalizado': '#10b981'
    };

    // Clase base: lo común a cualquier gráfico
    class Grafico {
        constructor(el) {
            this.el = el;
        }
        render() {
            if (this.el) this.pintar();
        }
        pintar() {
            throw new Error('pintar() debe implementarse en la subclase');
        }
    }

    // Subclase: el donut de estados hereda de Grafico
    class DonutEstado extends Grafico {
        constructor(el, leyenda) {
            super(el);
            this.leyenda = leyenda;
        }

        pintar() {
            if (!this.leyenda) return;
            const total = Number(this.el.dataset.total) || 0;
            let acumulado = 0;
            const tramos = [];

            this.leyenda.querySelectorAll('li').forEach(li => {
                const color = COLORES[li.dataset.estado] || '#94a3b8';
                const valor = Number(li.dataset.valor) || 0;
                li.querySelector('.punto').style.setProperty('--c', color);

                if (total > 0 && valor > 0) {
                    const ini = (acumulado / total) * 100;
                    acumulado += valor;
                    const fin = (acumulado / total) * 100;
                    tramos.push(color + ' ' + ini + '% ' + fin + '%');
                }
            });

            // Sin tareas: se queda el gris de fondo definido en el CSS
            if (tramos.length) {
                this.el.style.background = 'conic-gradient(' + tramos.join(',') + ')';
            }
        }
    }

    function fechasRelativas() {
        const rtf = new Intl.RelativeTimeFormat('es', { numeric: 'auto' });
        const unidades = [
            ['day', 86400000],
            ['hour', 3600000],
            ['minute', 60000]
        ];

        document.querySelectorAll('time.tiempo-relativo').forEach(function (el) {
            const fecha = new Date(el.getAttribute('datetime'));
            if (isNaN(fecha)) return;

            const diff = fecha.getTime() - Date.now(); // negativo = pasado
            for (const [unidad, ms] of unidades) {
                if (Math.abs(diff) >= ms) {
                    el.textContent = rtf.format(Math.round(diff / ms), unidad);
                    el.title = fecha.toLocaleString('es-ES');
                    return;
                }
            }
            el.textContent = 'ahora mismo';
        });
    }

    document.addEventListener('DOMContentLoaded', function () {
        new DonutEstado(
            document.getElementById('donutEstado'),
            document.getElementById('leyendaEstado')
        ).render();
        fechasRelativas();
    });
})();