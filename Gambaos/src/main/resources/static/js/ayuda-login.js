// ============================================================================
// 1. CLASES Y HERENCIA (ES6)
// ============================================================================

/**
 * Clase base que representa una solicitud genérica de soporte.
 */
class SolicitudSoporte {
    constructor(nombre, email, mensaje) {
        this.nombre = nombre.trim();
        this.email = email.trim().toLowerCase();
        this.mensaje = mensaje.trim();
        this.fechaCreacion = new Date(); // Objeto predefinido Date
    }

    // Uso de objetos predefinidos: Date, Math y String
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

/**
 * Subclase que hereda de SolicitudSoporte para incidencias de acceso en el login.
 */
class IncidenciaAcceso extends SolicitudSoporte {
    constructor(nombre, email, motivo, mensaje) {
        super(nombre, email, mensaje); // Llamada al constructor de la clase padre
        this.motivo = motivo;
        this.referencia = this.generarCodigoReferencia();
        this.plataforma = navigator.platform || 'Navegador Web';
    }

    // Sobrescritura de método heredado usando super
    obtenerResumen() {
        return `${super.obtenerResumen()} · Motivo: ${this.motivo}`;
    }

    validarEmail() {
        // Objeto predefinido RegExp
        const patronEmail = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return patronEmail.test(this.email);
    }
}

// ============================================================================
// 2. MANIPULACIÓN DEL DOM Y VERIFICACIÓN EN NAVEGADOR
// ============================================================================

document.addEventListener('DOMContentLoaded', () => {
    console.info('[Gambaos] Módulo de soporte de acceso cargado correctamente.');

    const modalEl = document.getElementById('modalAyudaAcceso');
    const form = document.getElementById('formAyudaAcceso');
    const vistaConfirmacion = document.getElementById('vistaConfirmacionAyuda');
    const btnEnviar = document.getElementById('btnEnviarAyuda');

    if (!modalEl || !form) return;

	form.addEventListener('submit', async (e) => {
	    e.preventDefault();

	    // Lectura de valores desde el DOM
	    const nombre = document.getElementById('ayudaNombre').value;
	    const email = document.getElementById('ayudaEmail').value;
	    const motivo = document.getElementById('ayudaMotivo').value;
	    const mensaje = document.getElementById('ayudaMensaje').value;

	    // Instanciación de la clase hija
	    const incidencia = new IncidenciaAcceso(nombre, email, motivo, mensaje);

	    if (!incidencia.validarEmail()) {
	        console.warn('[Gambaos] Formato de correo no válido:', incidencia.email);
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

	        // Actualización de elementos existentes del DOM
	        document.getElementById('resumenTicketId').textContent = incidencia.referencia;
	        document.getElementById('resumenMotivo').textContent = incidencia.motivo;
	        document.getElementById('resumenEmail').textContent = incidencia.email;

	        // Creación dinámica de nodos en el DOM (createElement / appendChild)
	        const cuerpoConfirmacion = vistaConfirmacion.querySelector('.modal-body');
	        const infoAnterior = document.getElementById('resumenFechaExtra');
	        if (infoAnterior) infoAnterior.remove();

	        const parrafoFecha = document.createElement('p');
	        parrafoFecha.id = 'resumenFechaExtra';
	        parrafoFecha.className = 'text-secondary small mt-2 mb-0';
	        parrafoFecha.textContent = `Registrado el ${incidencia.formatearFechaHora()} (${incidencia.plataforma})`;
	        cuerpoConfirmacion.appendChild(parrafoFecha);

	        // Guardado en almacenamiento del navegador (JSON + sessionStorage)
	        sessionStorage.setItem('gambaos.ultimaIncidencia', JSON.stringify(payload));

	        // Verificación de ejecución en la consola del navegador
	        console.log('[Gambaos] Incidencia enviada por correo:', incidencia.obtenerResumen());
	        console.table({
	            Referencia: incidencia.referencia,
	            Usuario: incidencia.nombre,
	            Correo: incidencia.email,
	            Motivo: incidencia.motivo,
	            Fecha: incidencia.formatearFechaHora()
	        });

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
        const infoExtra = document.getElementById('resumenFechaExtra');
        if (infoExtra) infoExtra.remove();

        form.classList.remove('d-none');
        vistaConfirmacion.classList.add('d-none');
    });
});