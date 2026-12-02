// ============================================================================
// 1. CLASES Y HERENCIA (ES6)
// ============================================================================

class SolicitudSoporte {
    constructor(nombre, email, mensaje) {
        this.nombre = nombre.trim();
        this.email = email.trim().toLowerCase();
        this.mensaje = mensaje.trim();
        this.fechaCreacion = new Date();
    }

    generarCodigoReferencia() {
        const anio = this.fechaCreacion.getFullYear();
        const numeroAleatorio = Math.floor(1000 + Math.random() * 9000);
        return `#GAM-${anio}-${String(numeroAleatorio).padStart(4, '0')}`;
    }

    formatearFechaHora() {
        const fecha = this.fechaCreacion.toLocaleDateString('es-ES');
        const hora = this.fechaCreacion.toLocaleTimeString('es-ES', {
            hour: '2-digit',
            minute: '2-digit'
        });
        return `${fecha} a las ${hora}`;
    }

    obtenerResumen() {
        return `Ticket ${this.referencia} registrado por ${this.nombre} (${this.email})`;
    }
}

class IncidenciaAcceso extends SolicitudSoporte {
    constructor(nombre, email, motivo, mensaje) {
        super(nombre, email, mensaje);
        this.motivo = motivo;
        this.referencia = this.generarCodigoReferencia();
        this.plataforma = navigator.platform || 'Navegador Web';
    }

    obtenerResumen() {
        return `${super.obtenerResumen()} · Motivo: ${this.motivo}`;
    }

    validarEmail() {
        const patronEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return patronEmail.test(this.email);
    }
}

// ============================================================================
// 2. MANIPULACIÓN DEL DOM Y ENVÍO AL BACKEND
// ============================================================================

document.addEventListener('DOMContentLoaded', () => {
    const modalEl = document.getElementById('modalAyudaAcceso');
    const form = document.getElementById('formAyudaAcceso');
    const vistaConfirmacion = document.getElementById('vistaConfirmacionAyuda');
    const btnEnviar = document.getElementById('btnEnviarAyuda');

    if (!modalEl || !form) return;

    // Garantiza que el modal cuelgue de <body> para evitar conflictos de z-index/overflow dentro de layout.html
    if (modalEl.parentElement !== document.body) {
        document.body.appendChild(modalEl);
    }

    function rellenarDatosSesion() {
        const nombreSesion = document.body.dataset.usuarioNombre || '';
        const emailSesion = document.body.dataset.usuarioEmail || '';
        const inputNombre = document.getElementById('ayudaNombre');
        const inputEmail = document.getElementById('ayudaEmail');

        if (inputNombre && nombreSesion && !inputNombre.value) {
            inputNombre.value = nombreSesion;
        }
        if (inputEmail && emailSesion && !inputEmail.value) {
            inputEmail.value = emailSesion;
        }
    }

    modalEl.addEventListener('show.bs.modal', rellenarDatosSesion);

    form.addEventListener('submit', async (e) => {
        e.preventDefault();

        const nombre = document.getElementById('ayudaNombre').value;
        const email = document.getElementById('ayudaEmail').value;
        const motivo = document.getElementById('ayudaMotivo').value;
        const mensaje = document.getElementById('ayudaMensaje').value;

        const incidencia = new IncidenciaAcceso(nombre, email, motivo, mensaje);

        if (!incidencia.validarEmail()) {
            document.getElementById('ayudaEmail').focus();
            return;
        }

        btnEnviar.disabled = true;
        btnEnviar.textContent = 'Enviando...';

        try {
            const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

            const headers = { 'Content-Type': 'application/json' };
            if (csrfToken && csrfHeader) {
                headers[csrfHeader] = csrfToken;
            }

            const payload = {
                referencia: incidencia.referencia,
                nombre: incidencia.nombre,
                email: incidencia.email,
                motivo: incidencia.motivo,
                mensaje: incidencia.mensaje,
                fecha: incidencia.formatearFechaHora(),
                plataforma: incidencia.plataforma
            };

            const respuesta = await fetch('/api/soporte/acceso', {
                method: 'POST',
                headers: headers,
                body: JSON.stringify(payload)
            });

            const resultado = await respuesta.json();

            if (!respuesta.ok || !resultado.ok) {
                throw new Error(resultado.error || 'Error en el servidor al enviar el correo.');
            }

            document.getElementById('resumenTicketId').textContent = incidencia.referencia;
            document.getElementById('resumenMotivo').textContent = incidencia.motivo;
            document.getElementById('resumenEmail').textContent = incidencia.email;

            const cuerpoConfirmacion = vistaConfirmacion.querySelector('.modal-body');
            const infoAnterior = document.getElementById('resumenFechaExtra');
            if (infoAnterior) infoAnterior.remove();

            const parrafoFecha = document.createElement('p');
            parrafoFecha.id = 'resumenFechaExtra';
            parrafoFecha.className = 'text-secondary small mt-2 mb-0';
            parrafoFecha.textContent = `Registrado el ${incidencia.formatearFechaHora()} (${incidencia.plataforma})`;
            cuerpoConfirmacion.appendChild(parrafoFecha);

            sessionStorage.setItem('gambaos.ultimaIncidencia', JSON.stringify(payload));

            form.classList.add('d-none');
            vistaConfirmacion.classList.remove('d-none');
        } catch (error) {
            console.error('[Gambaos] Error al enviar incidencia:', error);
            alert('No se pudo enviar la incidencia: ' + error.message);
        } finally {
            btnEnviar.disabled = false;
            btnEnviar.textContent = 'Enviar';
        }
    });

    modalEl.addEventListener('hidden.bs.modal', () => {
        form.reset();
        rellenarDatosSesion();
        const infoExtra = document.getElementById('resumenFechaExtra');
        if (infoExtra) infoExtra.remove();

        form.classList.remove('d-none');
        vistaConfirmacion.classList.add('d-none');
    });
});