document.addEventListener('DOMContentLoaded', () => {

    /* =========================================================
     * 1. TEMA OSCURO/CLARO UNIFICADO (login + layout)
     * ========================================================= */
    const html = document.documentElement;
    const configBotonesTema = [
        { id: 'btnTemaLogin', moon: 'bi-moon-fill', sun: 'bi-sun-fill' },
        { id: 'btnTemaGeneral', moon: 'bi-moon', sun: 'bi-sun' }
    ];

    function pintarIconosTema(tema) {
        configBotonesTema.forEach(({ id, moon, sun }) => {
            const icon = document.getElementById(id)?.querySelector('i');
            if (!icon) return;
            icon.classList.remove(moon, sun);
            icon.classList.add(tema === 'dark' ? sun : moon);
        });
    }

    function aplicarTema(tema) {
        html.setAttribute('data-bs-theme', tema);
        localStorage.setItem('gambaos.tema', tema);
        pintarIconosTema(tema);
    }

    pintarIconosTema(html.getAttribute('data-bs-theme') || 'light');
    configBotonesTema.forEach(({ id }) => {
        document.getElementById(id)?.addEventListener('click', () => {
            const esOscuro = html.getAttribute('data-bs-theme') === 'dark';
            aplicarTema(esOscuro ? 'light' : 'dark');
        });
    });

    /* =========================================================
     * COPIAR CÓDIGO DE INVITACIÓN (global en tablero y perfil)
     * ========================================================= */
    function copiarTextoPortapapeles(texto) {
        if (navigator.clipboard && window.isSecureContext) {
            return navigator.clipboard.writeText(texto);
        }
        return new Promise((resolve, reject) => {
            try {
                const temp = document.createElement('textarea');
                temp.value = texto;
                temp.setAttribute('readonly', '');
                temp.style.position = 'fixed';
                temp.style.opacity = '0';
                document.body.appendChild(temp);
                temp.select();
                document.execCommand('copy');
                document.body.removeChild(temp);
                resolve();
            } catch (err) {
                reject(err);
            }
        });
    }

    document.addEventListener('click', (e) => {
        const btnCopiarCodigo = e.target.closest('[data-copiar-codigo]');
        if (!btnCopiarCodigo) return;
        const codigo = btnCopiarCodigo.dataset.copiarCodigo;
        if (codigo && btnCopiarCodigo.dataset.copiando !== 'true') {
            btnCopiarCodigo.dataset.copiando = 'true';
            const textoOriginal = btnCopiarCodigo.innerHTML;
            copiarTextoPortapapeles(codigo)
                .then(() => {
                    btnCopiarCodigo.innerHTML = '<i class="bi bi-check2"></i> <span>Copiado</span>';
                    setTimeout(() => {
                        btnCopiarCodigo.innerHTML = textoOriginal;
                        btnCopiarCodigo.dataset.copiando = 'false';
                    }, 1600);
                })
                .catch(() => {
                    btnCopiarCodigo.dataset.copiando = 'false';
                });
        }
    });

    /* =========================================================
     * Referencias del tablero (si no existe, salimos)
     * ========================================================= */
    const modalEl = document.getElementById('modalTarea');
    if (!modalEl && document.querySelectorAll('.kanban-column').length === 0) return;

    const body = document.body;
    const esProfesor = body.dataset.esProfesor === 'true';
    const tablero = document.querySelector('.kanban-board');
    const selectedTaskTitle = document.getElementById('selectedTaskTitle');
    const selectedTaskId = document.getElementById('selectedTaskId');
    const btnEditarGlobal = document.getElementById('btnEditarGlobal');
    const formEliminarGlobal = document.getElementById('formEliminarGlobal');

    const formTarea = document.getElementById('formTarea');
    const tareaId = document.getElementById('tareaId');
    const titulo = document.getElementById('titulo');
    const tituloContador = document.getElementById('tituloContador');
    const descripcion = document.getElementById('descripcion');
    const prioridad = document.getElementById('prioridad');
    const responsableId = document.getElementById('responsableId');
    const btnAsignarmeAMi = document.getElementById('btnAsignarmeAMi');
    const fase = document.getElementById('fase');
    const notaTecnica = document.getElementById('notaTecnica');
    const bloqueNotaTecnica = document.getElementById('bloqueNotaTecnica');
    const modalTituloTexto = document.getElementById('modalTareaTituloTexto');
    const modalSubtitulo = document.getElementById('modalTareaSubtitulo');

    const FASES_CON_NOTA = ['BLOQUEADO', 'FINALIZADO'];
    let movimientoPendiente = null;

    function actualizarContadorTitulo() {
        if (titulo && tituloContador) {
            tituloContador.textContent = `${titulo.value.length}/100`;
        }
    }

    if (titulo) titulo.addEventListener('input', actualizarContadorTitulo);

    if (btnAsignarmeAMi && responsableId) {
        btnAsignarmeAMi.addEventListener('click', (e) => {
            e.preventDefault();
            const miId = btnAsignarmeAMi.dataset.miId;
            if (miId) responsableId.value = miId;
        });
    }

    /* =========================================================
     * 2. SELECCIÓN DE TARJETAS Y #actionBar
     * ========================================================= */
    function seleccionarTarjeta(card) {
        document.querySelectorAll('.tarea-card.selected')
            .forEach(c => c.classList.remove('selected'));
        card.classList.add('selected');

        if (selectedTaskTitle) selectedTaskTitle.textContent = card.dataset.titulo || '';
        if (selectedTaskId) selectedTaskId.textContent = 'DAW-' + card.dataset.id;

        if (esProfesor) return;

        const miId = body.dataset.usuarioId || '';
        const esCreador = miId !== '' && card.dataset.creadorId === miId;
        const esResponsable = miId !== '' && card.dataset.responsableId === miId;

        if (btnEditarGlobal) {
            btnEditarGlobal.disabled = !(esCreador || esResponsable);
        }

        if (formEliminarGlobal) {
            formEliminarGlobal.action = '/tareas/' + card.dataset.id + '/eliminar';
            formEliminarGlobal.classList.toggle('d-none', !esCreador);
        }
    }

    /* =========================================================
     * 3. MODAL ÚNICO CREAR / EDITAR (desactivado en solo lectura)
     * ========================================================= */
    function prepararModalNueva(faseInicial) {
        if (!formTarea || esProfesor) return;
        movimientoPendiente = null;
        formTarea.reset();
        tareaId.value = '';
        if (modalTituloTexto) modalTituloTexto.textContent = 'Nueva tarea';
        if (modalSubtitulo) modalSubtitulo.textContent = 'El identificador DAW se asignará al crear';
        if (fase) fase.value = faseInicial || 'PENDIENTE';
        if (prioridad) prioridad.value = 'MEDIA';
        actualizarContadorTitulo();
        aplicarReglaNota();
    }

    function abrirModalEditar(cardParam, faseForzada) {
        if (esProfesor || !formTarea || !modalEl) return;
        const card = cardParam || document.querySelector('.tarea-card.selected');
        if (!card) return;

        formTarea.reset();
        tareaId.value = card.dataset.id || '';
        titulo.value = card.dataset.titulo || '';
        descripcion.value = card.dataset.descripcion || '';
        prioridad.value = card.dataset.prioridad || 'MEDIA';
        responsableId.value = card.dataset.responsableId || '';
        fase.value = faseForzada || card.dataset.fase || 'PENDIENTE';
        if (notaTecnica) {
            notaTecnica.value = card.dataset.notaTecnica || '';
        }
        if (modalTituloTexto) modalTituloTexto.textContent = 'Editar tarea';
        if (modalSubtitulo) modalSubtitulo.textContent = 'Identificador: DAW-' + card.dataset.id;

        actualizarContadorTitulo();
        aplicarReglaNota();
        bootstrap.Modal.getOrCreateInstance(modalEl).show();
    }
    if (modalEl && !esProfesor) {
        modalEl.addEventListener('show.bs.modal', (e) => {
            const trigger = e.relatedTarget;
            if (trigger && trigger.dataset.nuevaTarea === 'true') {
                prepararModalNueva(trigger.dataset.faseInicial || 'PENDIENTE');
            }
        });

        modalEl.addEventListener('hidden.bs.modal', () => {
            const m = movimientoPendiente;
            movimientoPendiente = null;
            if (!m || m.guardado) return;
            revertirMovimientoVisual(m);
        });
    }

    /* =========================================================
     * 4. REGLA DE NOTA TÉCNICA (BLOQUEADO / FINALIZADO)
     * ========================================================= */
    function exigeNota() {
        return fase && FASES_CON_NOTA.includes(fase.value);
    }

    function aplicarReglaNota() {
        if (!fase || !notaTecnica) return;
        const requiere = exigeNota();
        notaTecnica.disabled = !requiere;
        notaTecnica.required = requiere;
        if (!requiere) {
            notaTecnica.value = '';
            notaTecnica.classList.remove('is-invalid');
        }
        if (bloqueNotaTecnica) {
            bloqueNotaTecnica.classList.toggle('border-warning', requiere);
        }
    }

    if (fase) fase.addEventListener('change', aplicarReglaNota);

    if (formTarea && !esProfesor) {
        formTarea.addEventListener('submit', (e) => {
            if (exigeNota() && notaTecnica.value.trim() === '') {
                e.preventDefault();
                notaTecnica.classList.add('is-invalid');
                notaTecnica.focus();
                return;
            }
            if (movimientoPendiente) {
                movimientoPendiente.guardado = true;
            }
        });
    }

    /* =========================================================
     * 5. CONTADORES, BUSCADOR Y FILTRO "MIS TAREAS"
     * ========================================================= */
    const inputBuscar = document.getElementById('inputBuscar');
    const btnMisTareas = document.getElementById('btnMisTareas');
    let soloMisTareas = false;

    function actualizarContadores() {
        document.querySelectorAll('.kanban-column').forEach(col => {
            const contador = col.querySelector('[data-count]');
            if (contador) {
                contador.textContent = col.querySelectorAll('.tarea-card:not(.d-none)').length;
            }
        });
    }

    function aplicarFiltros() {
        const texto = inputBuscar ? inputBuscar.value.trim().toLowerCase() : '';
        const miId = body.dataset.usuarioId || '';

        document.querySelectorAll('.tarea-card').forEach(card => {
            const contenido = ((card.dataset.titulo || '') + ' ' + (card.dataset.descripcion || '') + ' ' + (card.dataset.responsable || '')).toLowerCase();
            const coincideTexto = contenido.includes(texto);
            const coincideUsuario = !soloMisTareas || (miId !== '' && card.dataset.responsableId === miId);
            card.classList.toggle('d-none', !(coincideTexto && coincideUsuario));
        });
        actualizarContadores();
    }

    if (inputBuscar) inputBuscar.addEventListener('input', aplicarFiltros);

    if (btnMisTareas) {
        btnMisTareas.addEventListener('click', () => {
            soloMisTareas = !soloMisTareas;
            btnMisTareas.classList.toggle('active', soloMisTareas);
            aplicarFiltros();
        });
    }

    /* =========================================================
     * 6. BITÁCORA ASÍNCRONA (fetch)
     * ========================================================= */
    const historialLista = document.getElementById('historialLista');

    async function cargarHistorial(id) {
        if (!historialLista) return;
        historialLista.innerHTML = '<div class="text-center py-4 text-secondary"><small>Cargando historial...</small></div>';

        try {
            const resp = await fetch('/tareas/' + id + '/historial');
            if (!resp.ok) throw new Error('HTTP ' + resp.status);
            const registros = await resp.json();

            historialLista.replaceChildren();

            if (!Array.isArray(registros) || !registros.length) {
                const vacio = document.createElement('div');
                vacio.className = 'text-center py-4 text-secondary small';
                vacio.textContent = 'Sin movimientos registrados.';
                historialLista.appendChild(vacio);
                return;
            }

            registros.forEach(r => {
                const item = document.createElement('div');
                item.className = 'border border-secondary-subtle rounded-3 p-3 bg-body-tertiary';

                const cab = document.createElement('div');
                cab.className = 'd-flex justify-content-between align-items-center mb-1 gap-2';

                const badgeFase = document.createElement('span');
                badgeFase.className = 'badge rounded-pill bg-primary bg-opacity-10 text-primary border border-primary-subtle';
                badgeFase.textContent = r.fase;

                const fechaEl = document.createElement('small');
                fechaEl.className = 'text-secondary';
                const fechaRaw = r.fechaEntrada || r.fecha;
                fechaEl.textContent = fechaRaw ? new Date(fechaRaw).toLocaleString('es-ES') : '';

                cab.append(badgeFase, fechaEl);
                item.appendChild(cab);

                const nota = document.createElement('p');
                nota.className = 'text-secondary small mb-0 mt-1';
                nota.textContent = (r.notaBloqueo && r.notaBloqueo.trim() !== '')
                    ? r.notaBloqueo
                    : 'Cambio de fase registrado en el tablero.';
                item.appendChild(nota);

                historialLista.appendChild(item);
            });
        } catch (err) {
            historialLista.replaceChildren();
            const error = document.createElement('div');
            error.className = 'alert alert-danger small mb-0';
            error.textContent = 'No se pudo cargar el historial de la tarea.';
            historialLista.appendChild(error);
            console.error(err);
        }
    }

    /* =========================================================
     * 7. COLUMNAS, COLOR POR FASE Y HUECOS
     * ========================================================= */
    function faseDeColumna(col) {
        return (col.dataset.fase || '').trim().toUpperCase();
    }

    function pintarFases() {
        document.querySelectorAll('.kanban-column').forEach(col => {
            const clave = faseDeColumna(col);
            col.querySelectorAll('.tarea-card').forEach(card => {
                card.dataset.faseColor = clave;
            });
        });
    }

    function contenedorDe(col) {
        return col.querySelector('.columna-tareas') || col;
    }

    function actualizarVacios() {
        document.querySelectorAll('.kanban-column').forEach(col => {
            const hueco = col.querySelector('.drop-placeholder');
            if (hueco) {
                hueco.classList.toggle('d-none', col.querySelectorAll('.tarea-card').length > 0);
            }
        });
    }

    function revertirMovimientoVisual(m) {
        if (m.siguiente && m.siguiente.parentNode === m.padre) {
            m.padre.insertBefore(m.card, m.siguiente);
        } else {
            const hueco = m.padre.querySelector('.drop-placeholder');
            m.padre.insertBefore(m.card, hueco || null);
        }
        m.card.dataset.fase = m.faseAnterior;
        m.card.dataset.faseColor = m.colorAnterior;
        actualizarContadores();
        actualizarVacios();
    }

    /* =========================================================
     * 8. DRAG & DROP ENTRE COLUMNAS (solo activo para ALUMNO)
     * ========================================================= */
    if (!esProfesor) {
        let arrastrada = null;

        document.querySelectorAll('.tarea-card').forEach(c => c.setAttribute('draggable', 'true'));

        function columnaEn(x) {
            const cols = Array.from(document.querySelectorAll('.kanban-column'));
            let mejor = null;
            let distMin = Infinity;
            cols.forEach(col => {
                const r = col.getBoundingClientRect();
                if (x >= r.left && x <= r.right) { mejor = col; distMin = -1; return; }
                if (distMin === -1) return;
                const d = Math.min(Math.abs(x - r.left), Math.abs(x - r.right));
                if (d < distMin) { distMin = d; mejor = col; }
            });
            return mejor;
        }

        function tokenCsrf() {
            const meta = document.querySelector('meta[name="_csrf"]');
            const metaH = document.querySelector('meta[name="_csrf_header"]');
            if (meta && metaH) return { header: metaH.content, token: meta.content };
            const input = document.querySelector('input[name="_csrf"]');
            if (input) return { header: 'X-CSRF-TOKEN', token: input.value };
            return null;
        }

        async function guardarFase(id, nuevaFase) {
            const headers = { 'Content-Type': 'application/json' };
            const csrf = tokenCsrf();
            if (csrf) headers[csrf.header] = csrf.token;

            const resp = await fetch('/tareas/' + id + '/mover', {
                method: 'POST',
                headers,
                body: JSON.stringify({ fase: nuevaFase })
            });
            const data = await resp.json().catch(() => ({}));
            if (!resp.ok || data.ok === false) {
                throw new Error(data.error || ('Error HTTP ' + resp.status));
            }
        }

        function limpiarResaltado() {
            document.querySelectorAll('.kanban-column.drag-over')
                .forEach(c => c.classList.remove('drag-over'));
        }

        function moverVisual(card, col, faseDestino) {
            const contenedor = contenedorDe(col);
            const hueco = contenedor.querySelector('.drop-placeholder');
            contenedor.insertBefore(card, hueco || null);
            card.dataset.fase = faseDestino;
            card.dataset.faseColor = faseDestino;
            actualizarContadores();
            actualizarVacios();

            card.classList.remove('just-dropped');
            void card.offsetWidth;
            card.classList.add('just-dropped');
            card.addEventListener('animationend', () => card.classList.remove('just-dropped'), { once: true });
        }

        document.addEventListener('dragstart', (e) => {
            const card = e.target.closest && e.target.closest('.tarea-card');
            if (!card) return;
            arrastrada = card;
            e.dataTransfer.effectAllowed = 'move';
            e.dataTransfer.setData('text/plain', card.dataset.id || '');
            card.classList.add('dragging');
        });

        document.addEventListener('dragend', () => {
            if (arrastrada) arrastrada.classList.remove('dragging');
            limpiarResaltado();
            arrastrada = null;
        });

        document.addEventListener('dragover', (e) => {
            if (!arrastrada) return;
            e.preventDefault();
            e.dataTransfer.dropEffect = 'move';
            const col = columnaEn(e.clientX);
            limpiarResaltado();
            if (col) col.classList.add('drag-over');

            if (tablero) {
                const r = tablero.getBoundingClientRect();
                if (e.clientX > r.right - 90) tablero.scrollLeft += 18;
                else if (e.clientX < r.left + 90) tablero.scrollLeft -= 18;
            }
        });

        document.addEventListener('drop', (e) => {
            if (!arrastrada) return;
            e.preventDefault();

            const card = arrastrada;
            const col = columnaEn(e.clientX);
            limpiarResaltado();
            if (!col || col.contains(card)) return;

            const faseDestino = faseDeColumna(col);
            const snapshot = {
                card,
                padre: card.parentNode,
                siguiente: card.nextSibling,
                faseAnterior: card.dataset.fase,
                colorAnterior: card.dataset.faseColor,
                guardado: false
            };

            if (FASES_CON_NOTA.includes(faseDestino)) {
                movimientoPendiente = snapshot;
                moverVisual(card, col, faseDestino);
                seleccionarTarjeta(card);
                abrirModalEditar(card, faseDestino);
                return;
            }

            moverVisual(card, col, faseDestino);
            guardarFase(card.dataset.id, faseDestino).catch(err => {
                revertirMovimientoVisual(snapshot);
                alert(err.message);
            });
        });
    } else {
        document.querySelectorAll('.tarea-card').forEach(c => c.setAttribute('draggable', 'false'));
    }

    /* =========================================================
     * EVENTOS DELEGADOS DE CLIC
     * ========================================================= */
    document.addEventListener('click', (e) => {
        const btnHistorial = e.target.closest('[data-ver-historial]');
        if (btnHistorial) {
            const card = btnHistorial.closest('.tarea-card');
            const id = btnHistorial.dataset.verHistorial || (card && card.dataset.id);
            if (id) cargarHistorial(id);
            return;
        }

        if (!esProfesor && e.target.closest('#btnEditarGlobal')) {
            movimientoPendiente = null;
            abrirModalEditar();
            return;
        }

        const card = e.target.closest('.tarea-card');
        if (card) seleccionarTarjeta(card);
    });

    /* =========================================================
     * INICIO
     * ========================================================= */
    pintarFases();
    actualizarVacios();
    actualizarContadores();
});

/* =========================================================
 * PANTALLA DE CARGA · GAMBAOS
 * ========================================================= */
(() => {
    const loader = document.getElementById('gambaosLoader');
    const loaderText = document.getElementById('gambaosLoaderText');
    if (!loader) return;

    const MIN_VISIBLE_MS = 350;
    const startTime = performance.now();

    const hideLoader = () => {
        const elapsed = performance.now() - startTime;
        const wait = Math.max(0, MIN_VISIBLE_MS - elapsed);
        setTimeout(() => loader.classList.add('is-hidden'), wait);
    };

    const showLoader = (mensaje = 'Cargando...') => {
        if (loaderText) loaderText.textContent = mensaje;
        loader.classList.remove('is-hidden');
    };

    window.addEventListener('load', hideLoader);
    setTimeout(() => loader.classList.add('is-hidden'), 3500);

    window.addEventListener('pageshow', (e) => {
        if (e.persisted) loader.classList.add('is-hidden');
    });

    window.GambaosLoader = {
        show: showLoader,
        hide: () => loader.classList.add('is-hidden')
    };
})();