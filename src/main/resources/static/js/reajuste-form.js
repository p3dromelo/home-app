/* Mostra só o campo do modo de reajuste escolhido (valor ou percentual). */
document.addEventListener('DOMContentLoaded', function () {
  const modo = document.getElementById('modo');
  if (!modo) { return; }
  const blocos = document.querySelectorAll('[data-modo]');

  function aplicar() {
    blocos.forEach(function (bloco) {
      const ativo = bloco.dataset.modo === modo.value;
      bloco.hidden = !ativo;
      bloco.querySelector('input').disabled = !ativo;
    });
  }

  modo.addEventListener('change', aplicar);
  aplicar();
});