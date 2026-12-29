/* Aplica o tema salvo (ou o do sistema) antes de pintar a página e liga o botão de alternar. */
(function () {
    var raiz = document.documentElement;
    var salvo = null;
    try { salvo = localStorage.getItem('tema'); } catch (e) { /* armazenamento indisponível */ }

    var valido = salvo === 'dark' || salvo === 'light' ? salvo : null;
    var escuro = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    raiz.setAttribute('data-theme', valido || (escuro ? 'dark' : 'light'));

    document.addEventListener('DOMContentLoaded', function () {
        var botao = document.getElementById('alternar-tema');
        if (!botao) { return; }

        botao.addEventListener('click', function () {
            var novo = raiz.getAttribute('data-theme') === 'dark' ? 'light' : 'dark';
            raiz.setAttribute('data-theme', novo);
            try { localStorage.setItem('tema', novo); } catch (e) { /* ignora */ }
        });
    });
})();