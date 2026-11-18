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

    // 2. Alternar tema oscuro/claro en la página de Login
    const btnTemaLogin = document.getElementById('btnTemaLogin');
    if (btnTemaLogin) {
        // Inicializar el icono según el tema guardado
        const currentTheme = document.documentElement.getAttribute('data-bs-theme');
        const icon = btnTemaLogin.querySelector('i');
        if (currentTheme === 'dark') {
            icon.classList.replace('bi-moon-fill', 'bi-sun-fill');
        }

        btnTemaLogin.addEventListener('click', () => {
            const html = document.documentElement;
            const isDark = html.getAttribute('data-bs-theme') === 'dark';
            const newTheme = isDark ? 'light' : 'dark';
            
            html.setAttribute('data-bs-theme', newTheme);
            localStorage.setItem('gambaos.tema', newTheme);
            
            if (newTheme === 'dark') {
                icon.classList.replace('bi-moon-fill', 'bi-sun-fill');
            } else {
                icon.classList.replace('bi-sun-fill', 'bi-moon-fill');
            }
        });
    }
});