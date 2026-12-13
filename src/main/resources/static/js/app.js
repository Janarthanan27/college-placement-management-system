document.addEventListener('DOMContentLoaded', () => {
    // Mobile sidebar toggle
    const toggleBtn = document.getElementById('sidebarToggle');
    const sidebar = document.getElementById('appSidebar');
    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('show');
        });
    }

    // Highlight active sidebar link based on current pathname
    const currentPath = window.location.pathname;
    document.querySelectorAll('#appSidebar .nav-link').forEach(link => {
        const href = link.getAttribute('href');
        if (href && (currentPath === href || (href.length > 1 && currentPath.startsWith(href + '/')))) {
            link.classList.add('active');
        }
    });

    // Confirmation prompts for delete/apply forms
    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', (e) => {
            const msg = form.getAttribute('data-confirm');
            if (msg && !window.confirm(msg)) {
                e.preventDefault();
            }
        });
    });

    // Optional instant client-side table search filter
    const quickFilterInput = document.getElementById('quickTableFilter');
    const filterableTable = document.getElementById('filterableTable');
    if (quickFilterInput && filterableTable) {
        quickFilterInput.addEventListener('input', () => {
            const query = quickFilterInput.value.toLowerCase().trim();
            filterableTable.querySelectorAll('tbody tr').forEach(row => {
                const text = row.textContent.toLowerCase();
                row.style.display = text.includes(query) ? '' : 'none';
            });
        });
    }
});

function fillDemoLogin(email, password) {
    const emailInput = document.getElementById('email');
    const passwordInput = document.getElementById('password');
    if (emailInput && passwordInput) {
        emailInput.value = email;
        passwordInput.value = password;
    }
}
