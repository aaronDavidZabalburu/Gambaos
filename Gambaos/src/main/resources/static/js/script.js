/* =====================================================================
   GAMBAOS · script.js  (Vanilla JS orientado a objetos)
   Ruta: src/main/resources/static/js/script.js
   ===================================================================== */
'use strict';

const STORAGE = Object.freeze({ TEMA: 'gambaos.tema', MIS_TAREAS: 'gambaos.misTareas' });
const FASES_CON_NOTA = new Set(['BLOQUEADO', 'FINALIZADO']);

/** localStorage tolerante a fallos (modo privado, cookies bloqueadas...). */
class Almacen {
    static leer(clave) { try { return localStorage.getItem(clave); } catch { return null; } }
    static guardar(clave, valor) { try { localStorage.setItem(clave, valor); } catch { /* ignorar */ } }
}

/** Modo oscuro / claro (Bootstrap 5.3 usa data-bs-theme en <html>). */
class GestorTema {
    constructor(boton) {
        if (!boton) return;
        this.boton = boton;
        this.icono = boton.querySelector('[data-tema-icono]');
        this.html = document.documentElement;
        this.pintar(this.actual);
        boton.addEventListener('click', () => this.alternar());
    }
    get actual() { return this.html.getAttribute('data-bs-theme') || 'dark'; }
    alternar() {
        const siguiente = this.actual === 'dark' ? 'light' : 'dark';
        Almacen.guardar(STORAGE.TEMA, siguiente);
        this.pintar(siguiente);
    }
    pintar(tema) {
        this.html.setAttribute('data-bs-theme', tema);
        if (this.icono) this.icono.className = tema === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-stars-fill';
        this.boton.setAttribute('aria-label', tema === 'dark' ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro');
    }
}

/** Avatares: imagen del responsable o, si falla/no existe, sus iniciales. */
class Avatar {
    static iniciales(nombre = '') {
        const partes = nombre.trim().split(/\s+/).filter(Boolean);
        if (!partes.length) return '?';
        return (partes[0][0] + (partes[1]?.[0] ?? '')).toUpperCase();
    }
    static hidratar(raiz = document) {
        raiz.querySelectorAll('.avatar').forEach(el => {
            const nombre = el.dataset.nombre ?? '';
            const img = el.querySelector('img');
            const mostrarIniciales = () => { el.textContent = Avatar.iniciales(nombre); };
            if (!img) return mostrarIniciales();
            img.addEventListener('error', mostrarIniciales, { once: true });
            if (img.complete && img.naturalWidth === 0) mostrarIniciales();
        });
    }
}

/** Lee los data-* de una tarjeta. */
class TareaDatos {
    static desdeCard(card) {
        const d = card.dataset;
        return {
            id: d.id ?? '',
            titulo: d.titulo ?? '',
            descripcion: d.descripcion ?? '',
            prioridad: d.prioridad ?? 'MEDIA',
            fase: d.fase ?? 'PENDIENTE',
            responsableId: d.responsableId ?? ''
        };
    }
}

/** Botón "Mis tareas": oculta las tarjetas cuyo responsable no es el usuario actual. */
class FiltroMisTareas {
    constructor(boton, usuario, alCambiar) {
        this.boton = boton;
        this.usuario = usuario;
        this.alCambiar = alCambiar;
        this.activo = Almacen.leer(STORAGE.MIS_TAREAS) === '1';
        if (!boton) return;
        boton.addEventListener('click', () => this.alternar());
        this.aplicar();
    }
    alternar() {
        this.activo = !this.activo;
        Almacen.guardar(STORAGE.MIS_TAREAS, this.activo ? '1' : '0');
        this.aplicar();
    }
    aplicar() {
        this.boton.setAttribute('aria-pressed', String(this.activo));
        document.querySelectorAll('.tarea-card').forEach(card => {
            const ocultar = this.activo && card.dataset.responsable !== this.usuario;
            card.classList.toggle('is-filtered', ocultar);
        });
        this.alCambiar?.();
    }
}

/** Formulario de tarea: selector de fase + nota técnica condicional. */
class FormularioTarea {
    constructor(form) {
        this.form = form;
        this.nota = form.elements.namedItem('notaTecnica');
        this.notaWrap = form.querySelector('[data-nota-wrap]');
        this.botonGuardar = form.querySelector('[data-guardar]');
        this.etiquetaGuardar = form.querySelector('[data-guardar-label]');

        form.querySelectorAll('input[name="fase"]').forEach(radio =>
            radio.addEventListener('change', () => this.sincronizarNota()));
        this.nota.addEventListener('input', () => this.nota.setCustomValidity(''));
        form.addEventListener('submit', ev => this.alEnviar(ev));
        this.sincronizarNota();
    }

    get fase() { return this.form.elements.namedItem('fase').value; }
    set fase(valor) { this.form.elements.namedItem('fase').value = valor; this.sincronizarNota(); }
    get requiereNota() { return FASES_CON_NOTA.has(this.fase); }

    /** BLOQUEADO / FINALIZADO => textarea habilitado y obligatorio. */
    sincronizarNota() {
        const requiere = this.requiereNota;
        this.nota.disabled = !requiere;      // un campo disabled no se envía
        this.nota.required = requiere;
        this.notaWrap.classList.toggle('is-required', requiere);
        if (!requiere) {
            this.nota.value = '';
            this.nota.setCustomValidity('');
        }
    }

    alEnviar(ev) {
        // Evita que cuente una nota formada solo por espacios.
        const vacia = this.requiereNota && !this.nota.value.trim();
        this.nota.setCustomValidity(vacia ? 'La nota técnica es obligatoria en esta fase.' : '');
        if (!this.form.checkValidity()) {
            ev.preventDefault();
            ev.stopPropagation();
        } else {
            this.botonGuardar.disabled = true;   // evita doble envío
        }
        this.form.classList.add('was-validated');
    }

    restablecer() {
        this.form.reset();
        this.form.elements.namedItem('id').value = '';   // reset() no limpia hidden modificados por JS
        this.form.classList.remove('was-validated');
        this.botonGuardar.disabled = false;
        this.sincronizarNota();
    }

    rellenar(d) {
        this.restablecer();
        const f = this.form.elements;
        f.namedItem('id').value = d.id;
        f.namedItem('titulo').value = d.titulo;
        f.namedItem('descripcion').value = d.descripcion;
        f.namedItem('prioridad').value = d.prioridad;
        f.namedItem('responsableId').value = d.responsableId;
        this.fase = d.fase;
    }

    preseleccionarResponsable(nombre) {
        const select = this.form.elements.namedItem('responsableId');
        const opcion = [...select.options].find(o => o.dataset.nombre === nombre);
        if (opcion) select.value = opcion.value;
    }

    enfocarTitulo() { this.form.elements.namedItem('titulo').focus(); }
    etiquetar(texto) { this.etiquetaGuardar.textContent = texto; }
}

/** Modal único para crear y editar (el modo lo decide el botón que lo abre). */
class ModalTarea {
    constructor(elemento, formulario, usuario) {
        this.el = elemento;
        this.formulario = formulario;
        this.usuario = usuario;
        this.titulo = elemento.querySelector('[data-modal-titulo]');

        elemento.addEventListener('show.bs.modal', ev => this.alAbrir(ev));
        elemento.addEventListener('shown.bs.modal', () => formulario.enfocarTitulo());
        elemento.addEventListener('hidden.bs.modal', () => formulario.restablecer());
    }

    alAbrir(ev) {
        const disparador = ev.relatedTarget;
        const editar = disparador?.dataset.modo === 'editar';
        this.titulo.textContent = editar ? 'Editar tarea' : 'Nueva tarea';
        this.formulario.etiquetar(editar ? 'Guardar cambios' : 'Crear tarea');

        if (editar) {
            const card = disparador.closest('.tarea-card');
            this.formulario.rellenar(TareaDatos.desdeCard(card));
        } else {
            this.formulario.restablecer();
            if (disparador?.dataset.fase) this.formulario.fase = disparador.dataset.fase;
            this.formulario.preseleccionarResponsable(this.usuario);
        }
    }
}

/** Orquestador de la vista del tablero. */
class TableroKanban {
    constructor() {
        this.usuario = document.body.dataset.usuario ?? '';
        this.carriles = [...document.querySelectorAll('.lane')];

        const modal = document.getElementById('modalTarea');
        if (modal) new ModalTarea(modal, new FormularioTarea(modal.querySelector('form')), this.usuario);

        this.filtro = new FiltroMisTareas(
            document.getElementById('btnMisTareas'), this.usuario, () => this.actualizarContadores());

        // Confirmación antes de eliminar
        document.addEventListener('submit', ev => {
            const form = ev.target;
            if (form instanceof HTMLFormElement && form.dataset.confirmar && !window.confirm(form.dataset.confirmar)) {
                ev.preventDefault();
            }
        });

        this.actualizarContadores();
    }

    actualizarContadores() {
        this.carriles.forEach(carril => {
            const total = carril.querySelectorAll('.tarea-card:not(.is-filtered)').length;
            carril.querySelector('[data-count]').textContent = total;
        });
    }
}

/** Efecto de foco: la luz de la tarjeta sigue al cursor (variables CSS --mx / --my). */
class Foco {
    static activar() {
        document.addEventListener('pointermove', ev => {
            const card = ev.target instanceof Element ? ev.target.closest('.tarea-card') : null;
            if (!card) return;
            const caja = card.getBoundingClientRect();
            card.style.setProperty('--mx', `${ev.clientX - caja.left}px`);
            card.style.setProperty('--my', `${ev.clientY - caja.top}px`);
        }, { passive: true });
    }
}

document.addEventListener('DOMContentLoaded', () => {
    new GestorTema(document.getElementById('btnTema'));
    Avatar.hidratar();
    Foco.activar();
    new TableroKanban();
});
