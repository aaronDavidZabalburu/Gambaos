document.addEventListener('DOMContentLoaded', () => {
    
    /* --- Lógica de la vista de Login --- */
    
    // 1. Mostrar/Ocultar contraseña
    const togglePasswordBtn = document.querySelector('.toggle-password');
    if (togglePasswordBtn) {
        togglePasswordBtn.addEventListener('click', function() {
            const passwordInput = document.getElementById('password');
            const icon = this.querySelector('i');
            
            if (passwordInput.type === 'password') {
                passwordInput.type = 'text';
                icon.classList.replace('bi-eye', 'bi-eye-slash');
            } else {
                passwordInput.type = 'password';
                icon.classList.replace('bi-eye-slash', 'bi-eye');
            }
        });
    }

    // 2. Alternar tema oscuro/claro (Login y Layout General)
    function configurarBotonTema(botonId, iconoMoon, iconoSun) {
        const btn = document.getElementById(botonId);
        if (!btn) return;

        const currentTheme = document.documentElement.getAttribute('data-bs-theme');
        const icon = btn.querySelector('i');
        if (currentTheme === 'dark' && icon) {
            icon.classList.replace(iconoMoon, iconoSun);
        }

        btn.addEventListener('click', () => {
            const html = document.documentElement;
            const isDark = html.getAttribute('data-bs-theme') === 'dark';
            const newTheme = isDark ? 'light' : 'dark';
            
            html.setAttribute('data-bs-theme', newTheme);
            localStorage.setItem('gambaos.tema', newTheme);
            
            if (icon) {
                if (newTheme === 'dark') {
                    icon.classList.replace(iconoMoon, iconoSun);
                } else {
                    icon.classList.replace(iconoSun, iconoMoon);
                }
            }
        });
    }

    configurarBotonTema('btnTemaLogin', 'bi-moon-fill', 'bi-sun-fill');
    configurarBotonTema('btnTemaGeneral', 'bi-moon', 'bi-sun');
});