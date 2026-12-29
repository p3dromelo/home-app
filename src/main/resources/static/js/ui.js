/* Interações globais de UI: modal de confirmação reutilizável (<dialog>). */
(function () {
    document.addEventListener('DOMContentLoaded', function () {
        var dialog = document.getElementById('modal-confirmacao');

        if (!dialog || typeof dialog.showModal !== 'function') {
            document.addEventListener('submit', function (event) {
                var form = event.target;
                if (!form || !form.matches || !form.matches('form[data-confirm]')) { return; }
                if (!window.confirm(form.getAttribute('data-confirm'))) {
                    event.preventDefault();
                }
            });
            return;
        }

        var tituloEl = document.getElementById('modal-confirmacao-titulo');
        var msgEl = document.getElementById('modal-confirmacao-msg');
        var btnCancelar = dialog.querySelector('[data-modal-cancelar]');
        var btnConfirmar = dialog.querySelector('[data-modal-confirmar]');
        var formPendente = null;
        var submitterPendente = null;

        function fecharModal() {
            dialog.close();
        }

        document.addEventListener('submit', function (event) {
            var form = event.target;
            if (!form || !form.matches || !form.matches('form[data-confirm]')) { return; }

            if (form.dataset.confirmado === 'true') {
                delete form.dataset.confirmado;
                return;
            }

            event.preventDefault();
            formPendente = form;
            submitterPendente = event.submitter || null;

            var msg = form.getAttribute('data-confirm') || 'Deseja realmente continuar?';
            var titulo = form.getAttribute('data-confirm-titulo') || 'Confirmar ação';
            var rotulo = form.getAttribute('data-confirm-botao') || 'Confirmar';
            var ehPadrao = form.getAttribute('data-confirm-tipo') === 'padrao';

            if (tituloEl) { tituloEl.textContent = titulo; }
            if (msgEl) { msgEl.textContent = msg; }
            if (btnConfirmar) {
                btnConfirmar.textContent = rotulo;
                btnConfirmar.classList.toggle('modal__confirmar--danger', !ehPadrao);
                btnConfirmar.classList.toggle('btn-primary', ehPadrao);
            }

            dialog.showModal();
            if (btnCancelar) { btnCancelar.focus(); }
        });

        if (btnCancelar) {
            btnCancelar.addEventListener('click', fecharModal);
        }

        if (btnConfirmar) {
            btnConfirmar.addEventListener('click', function () {
                var form = formPendente;
                var submitter = submitterPendente;
                dialog.close();
                if (!form) { return; }

                form.dataset.confirmado = 'true';
                if (typeof form.requestSubmit === 'function') {
                    var alvo = submitter && submitter.form === form ? submitter : undefined;
                    form.requestSubmit(alvo);
                } else {
                    form.submit();
                }
            });
        }

        dialog.addEventListener('click', function (event) {
            if (event.target === dialog) { fecharModal(); }
        });

        dialog.addEventListener('close', function () {
            formPendente = null;
            submitterPendente = null;
        });
    });
})();