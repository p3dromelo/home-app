/* Aplica o tema salvo (ou o do sistema) antes de pintar a página, liga o botão e ativa o easter egg de Natal. */
(function () {
    var raiz = document.documentElement;
    var TEMAS_VALIDOS = ['light', 'dark', 'natal'];
    var CLIQUES_EASTER_EGG = 5;
    var JANELA_MS = 2500;

    var salvo = null;
    try { salvo = localStorage.getItem('tema'); } catch (e) { /* armazenamento indisponível */ }

    var valido = TEMAS_VALIDOS.indexOf(salvo) !== -1 ? salvo : null;
    var escuro = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
    var temaInicial = valido || (escuro ? 'dark' : 'light');
    raiz.setAttribute('data-theme', temaInicial);

    function criarNeve() {
        if (document.getElementById('neve-natal')) { return; }

        var camada = document.createElement('div');
        camada.id = 'neve-natal';
        camada.className = 'neve-camada';
        camada.setAttribute('aria-hidden', 'true');

        var simbolos = ['❄', '❅', '❆', '•'];
        var totalFlocos = 38;

        for (var i = 0; i < totalFlocos; i++) {
            var floco = document.createElement('span');
            floco.className = 'floco';
            floco.textContent = simbolos[i % simbolos.length];

            var tamanho = (10 + Math.random() * 14).toFixed(1);
            var esquerda = (Math.random() * 100).toFixed(2);
            var duracao = (7 + Math.random() * 9).toFixed(2);
            var atraso = (-Math.random() * 12).toFixed(2);
            var deriva = ((Math.random() - 0.5) * 80).toFixed(1);
            var opacidade = (0.3 + Math.random() * 0.55).toFixed(2);

            floco.style.left = esquerda + '%';
            floco.style.fontSize = tamanho + 'px';
            floco.style.opacity = opacidade;
            floco.style.setProperty('--duracao', duracao + 's');
            floco.style.setProperty('--atraso', atraso + 's');
            floco.style.setProperty('--deriva', deriva + 'px');

            camada.appendChild(floco);
        }

        document.body.appendChild(camada);
    }

    function removerNeve() {
        var camada = document.getElementById('neve-natal');
        if (camada) { camada.remove(); }
    }

    function aplicarTema(tema) {
        raiz.setAttribute('data-theme', tema);
        try { localStorage.setItem('tema', tema); } catch (e) { /* ignora */ }
        if (tema === 'natal') {
            criarNeve();
        } else {
            removerNeve();
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        if (raiz.getAttribute('data-theme') === 'natal') {
            criarNeve();
        }

        var botao = document.getElementById('alternar-tema');
        if (!botao) { return; }

        var cliques = 0;
        var temporizador = null;

        botao.addEventListener('click', function () {
            var atual = raiz.getAttribute('data-theme');

            if (atual === 'natal') {
                cliques = 0;
                clearTimeout(temporizador);
                aplicarTema('light');
                return;
            }

            cliques += 1;
            clearTimeout(temporizador);
            temporizador = setTimeout(function () { cliques = 0; }, JANELA_MS);

            if (cliques >= CLIQUES_EASTER_EGG) {
                cliques = 0;
                clearTimeout(temporizador);
                aplicarTema('natal');
                return;
            }

            aplicarTema(atual === 'dark' ? 'light' : 'dark');
        });
    });
})();