document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('form[data-confirm]').forEach(form => {
        form.addEventListener('submit', event => {
            if (!window.confirm(form.dataset.confirm)) {
                event.preventDefault();
            }
        });
    });

    document.querySelectorAll('[data-flash]').forEach(flash => {
        const hide = () => {
            flash.classList.add('hide');
            setTimeout(() => flash.remove(), 300);
        };
        flash.querySelector('[data-dismiss]')?.addEventListener('click', hide);
        setTimeout(hide, 6000);
    });

    document.querySelector('[data-toggle-nav]')?.addEventListener('click', () => {
        document.getElementById('nav-links')?.classList.toggle('open');
    });

    document.querySelectorAll('[data-autosubmit]').forEach(el => {
        el.addEventListener('change', () => el.form.submit());
    });

    document.querySelectorAll('.progress > span, .bar span').forEach(bar => {
        const target = bar.style.width;
        bar.style.width = '0';
        requestAnimationFrame(() => setTimeout(() => { bar.style.width = target; }, 60));
    });
});
