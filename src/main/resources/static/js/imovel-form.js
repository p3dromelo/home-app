/* Habilita os campos de valor só quando o alternador correspondente está ligado. */
document.addEventListener('DOMContentLoaded', function(){
    document.querySelectorAll('input[data-toggle]').forEach(function (chave) {
        var alvos = document.querySelectorAll('[data-depende="' + chave.dataset.toggle + '"]');
        function aplicar() {
            alvos.forEach(function (campo) { campo.disabled = !chave.checked; });
        } 
        chave.addEventListener('change', aplicar);
        aplicar();
    });
}); 