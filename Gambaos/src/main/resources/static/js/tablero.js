let tareaSeleccionada = null;
let filtroPrioridadActual = 'TODAS';
let dragPendingMove = null;
let tarjetaArrastrada = null;

document.addEventListener('DOMContentLoaded', () => {
    // Solo ejecutar si estamos en la vista del tablero
    if (!document.querySelector('.kanban-board')) return;

    actualizarContadores();
    inicializarSeleccionTarjetas();
    inicializarBuscadorYFiltros();
    inicializarDragAndDrop();
});

function actualizarContadores() {
    document.querySelectorAll('.columna-kanban').forEach(col => {
        const visibles = Array.from(col.querySelectorAll('.tarjeta-kanban'))
            .filter(card => !card.classList.contains('d-none')).length;
        const badge = col.querySelector('.col-counter');
        if (badge) badge.textContent = visibles;
    });
}

function inicializarSeleccionTarjetas() {
    document.querySelectorAll('.tarjeta-kanban').forEach(card => {
        card.addEventListener('click', () => {
            document.querySelectorAll('.tarjeta-kanban').forEach(c => c.classList.remove('border-primary', 'border-2'));
            card.classList.add('border-primary', 'border-2');

            tareaSeleccionada = {
                id: card.dataset.id,
                titulo: card.dataset.titulo,
                descripcion: card.dataset.descripcion || '',
                prioridad: card.dataset.prioridad || 'MEDIA',
                fase: card.dataset.fase || 'PENDIENTE',
                responsableId: card.dataset.responsableId || ''
            };

            const titleEl = document.getElementById('selectedTaskTitle');
            const codeEl = document.getElementById('selectedTaskCode');
            if (titleEl) titleEl.textContent = tareaSeleccionada.titulo;
            if (codeEl) codeEl.textContent = '[DAW-' + tareaSeleccionada.id + ']';

            const btnEditar = document.getElementById('btnEditarGlobal');
            const btnEliminar = document.getElementById('btnEliminarGlobal');
            if (btnEditar) btnEditar.disabled = false;
            if (btnEliminar) btnEliminar.disabled = false;
        });

        card.addEventListener('dblclick', () => {
            card.click();
            abrirModalEditarSeleccionada();
        });
    });
}

function inicializarBuscadorYFiltros() {
    const inputBuscar = document.getElementById('inputBuscarTarea');
    const btnLimpiar = document.getElementById('btnLimpiarBusqueda');

    if (inputBuscar) {
        inputBuscar.addEventListener('input', () => {
            if (btnLimpiar) btnLimpiar.classList.toggle('d-none', inputBuscar.value.trim() === '');
            aplicarFiltros();
        });
    }

    if (btnLimpiar) {
        btnLimpiar.addEventListener('click', () => {
            inputBuscar.value = '';
            btnLimpiar.classList.add('d-none');
            aplicarFiltros();
        });
    }

    document.querySelectorAll('.filtro-prio').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.filtro-prio').forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
            filtroPrioridadActual = btn.dataset.prioridad;
            const txtFiltro = document.getElementById('textoFiltroActivo');
            if (txtFiltro) {
                txtFiltro.textContent = filtroPrioridadActual === 'TODAS' ? 'Filtrar' : filtroPrioridadActual;
            }
            aplicarFiltros();
        });
    });
}

function aplicarFiltros() {
    const texto = (document.getElementById('inputBuscarTarea')?.value || '').toLowerCase().trim();
    document.querySelectorAll('.tarjeta-kanban').forEach(card => {
        const coincideTexto = !texto ||
            (card.dataset.titulo || '').toLowerCase().includes(texto) ||
            (card.dataset.responsableNombre || '').toLowerCase().includes(texto);
        const coincidePrio = filtroPrioridadActual === 'TODAS' ||
            (card.dataset.prioridad || '').toUpperCase() === filtroPrioridadActual;

        card.classList.toggle('d-none', !(coincideTexto && coincidePrio));
    });
    actualizarContadores();
}

function inicializarDragAndDrop() {
    document.querySelectorAll('.tarjeta-kanban').forEach(card => {
        card.addEventListener('dragstart', (e) => {
            tarjetaArrastrada = card;
            e.dataTransfer.effectAllowed = 'move';
            e.dataTransfer.setData('text/plain', card.dataset.id);
            setTimeout(() => card.classList.add('is-dragging'), 0);
        });

        card.addEventListener('dragend', () => {
            card.classList.remove('is-dragging');
            document.querySelectorAll('.columna-kanban').forEach(c => c.classList.remove('drag-over'));
            tarjetaArrastrada = null;
        });
    });

    document.querySelectorAll('.columna-kanban').forEach(col => {
        let dragCounter = 0;

        col.addEventListener('dragenter', (e) => {
            e.preventDefault();
            dragCounter++;
            col.classList.add('drag-over');
        });

        col.addEventListener('dragover', (e) => {
            e.preventDefault();
            e.dataTransfer.dropEffect = 'move';
        });

        col.addEventListener('dragleave', () => {
            dragCounter--;
            if (dragCounter <= 0) {
                dragCounter = 0;
                col.classList.remove('drag-over');
            }
        });

        col.addEventListener('drop', (e) => {
            e.preventDefault();
            dragCounter = 0;
            col.classList.remove('drag-over');

            const idArrastrado = e.dataTransfer.getData('text/plain');
            const card = tarjetaArrastrada
                || (idArrastrado ? document.querySelector(`.tarjeta-kanban[data-id="${idArrastrado}"]`) : null)
                || document.querySelector('.tarjeta-kanban.is-dragging');
            if (!card) return;

            const nuevaFase = col.dataset.fase;
            const faseAnterior = card.dataset.fase;
            if (nuevaFase === faseAnterior) return;

            if (nuevaFase === 'FINALIZADO') {
                dragPendingMove = { card, col, nuevaFase };
                document.getElementById('reflexionTareaTitulo').textContent = card.dataset.titulo;
                document.getElementById('inputReflexionTecnica').value = '';
                new bootstrap.Modal(document.getElementById('modalReflexionFinalizado')).show();
            } else {
                ejecutarMovimientoTarea(card, col, nuevaFase, '');
            }
        });
    });

    document.getElementById('btnConfirmarFinalizado')?.addEventListener('click', () => {
        if (!dragPendingMove) return;
        const reflexion = document.getElementById('inputReflexionTecnica').value.trim();
        const modalEl = document.getElementById('modalReflexionFinalizado');
        bootstrap.Modal.getInstance(modalEl)?.hide();
        ejecutarMovimientoTarea(dragPendingMove.card, dragPendingMove.col, dragPendingMove.nuevaFase, reflexion);
        dragPendingMove = null;
    });
}

function ejecutarMovimientoTarea(card, targetCol, nuevaFase, comentario) {
    // 1. Mover en el DOM con animación de aterrizaje
    const lista = targetCol.querySelector('.columna-tareas');
    const placeholder = lista.querySelector('.drop-placeholder');
    card.classList.remove('is-dragging', 'tarjeta-soltada');
    lista.insertBefore(card, placeholder);
    void card.offsetWidth;
    card.classList.add('tarjeta-soltada');

    card.dataset.fase = nuevaFase;
    if (tareaSeleccionada && tareaSeleccionada.id === card.dataset.id) {
        tareaSeleccionada.fase = nuevaFase;
    }
    actualizarContadores();

    // 2. Guardar en Spring Boot vía JSON (coincide con TareaController @RequestBody)
    const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
    const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

    const headers = { 'Content-Type': 'application/json' };
    if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;

    fetch(`/tareas/${card.dataset.id}/mover`, {
        method: 'POST',
        headers: headers,
        body: JSON.stringify({
            fase: nuevaFase,
            notaTecnica: comentario || ''
        })
    })
    .then(res => res.json())
    .then(data => {
        if (!data.ok) console.warn('Error del servidor al mover:', data.error);
    })
    .catch(err => console.warn('Error de red al guardar fase:', err));
}

function abrirModalNuevaTarea(faseInicial) {
    const form = document.getElementById('formTarea');
    if (!form) return;
    form.reset();
    form.action = '/tareas/guardar';
    document.getElementById('modalTareaLabel').textContent = 'Nueva tarea';
    const inputId = document.getElementById('tareaId');
    if (inputId) inputId.value = '';
    const selectFase = document.getElementById('tareaFase');
    if (selectFase && faseInicial) selectFase.value = faseInicial;
    new bootstrap.Modal(document.getElementById('modalTarea')).show();
}

function abrirModalEditarSeleccionada() {
    if (!tareaSeleccionada) return;
    const form = document.getElementById('formTarea');
    if (!form) return;
    form.action = '/tareas/guardar';
    document.getElementById('modalTareaLabel').textContent = 'Editar tarea · DAW-' + tareaSeleccionada.id;
    if (document.getElementById('tareaId')) document.getElementById('tareaId').value = tareaSeleccionada.id;
    if (document.getElementById('tareaTitulo')) document.getElementById('tareaTitulo').value = tareaSeleccionada.titulo;
    if (document.getElementById('tareaDescripcion')) document.getElementById('tareaDescripcion').value = tareaSeleccionada.descripcion;
    if (document.getElementById('tareaPrioridad')) document.getElementById('tareaPrioridad').value = tareaSeleccionada.prioridad;
    if (document.getElementById('tareaFase')) document.getElementById('tareaFase').value = tareaSeleccionada.fase;
    if (document.getElementById('tareaResponsable')) document.getElementById('tareaResponsable').value = tareaSeleccionada.responsableId;
    new bootstrap.Modal(document.getElementById('modalTarea')).show();
}

function abrirModalEliminarSeleccionada() {
    if (!tareaSeleccionada) return;
    const form = document.getElementById('formEliminarTarea');
    if (!form) return;
    form.action = `/tareas/${tareaSeleccionada.id}/eliminar`;
    const spanTitulo = document.getElementById('eliminarTareaTitulo');
    if (spanTitulo) spanTitulo.textContent = tareaSeleccionada.titulo;
    new bootstrap.Modal(document.getElementById('modalEliminar')).show();
}