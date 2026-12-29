/* Avisa antes do envio se o arquivo passa do limite de 10 MB. */
document.addEventListener('DOMContentLoaded', function () {
  const form = document.getElementById('form-anexo');
  const campo = document.getElementById('arquivo');
  const aviso = document.getElementById('aviso-tamanho');
  if (!form || !campo || !aviso) { return; }

  function conferir() {
    const arquivo = campo.files[0];
    const grande = arquivo && arquivo.size > 10 * 1024 * 1024;
    aviso.textContent = grande ? 'O arquivo passa de 10 MB. Escolha um menor.' : '';
    return !grande;
  }

  campo.addEventListener('change', conferir);
  form.addEventListener('submit', function (evento) {
    if (!conferir()) { evento.preventDefault(); }
  });
});