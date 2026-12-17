/* Preenche o endereço a partir do CEP, usando a API pública do ViaCEP. */
document.addEventListener('DOMContentLoaded', function () {
  const campoCep = document.getElementById('cep');
  const status = document.getElementById('cep-status');
  if (!campoCep || !status) { return; }

  const campos = {
    logradouro: document.getElementById('logradouro'),
    numero: document.getElementById('numeroEndereco'),
    bairro: document.getElementById('bairro'),
    cidade: document.getElementById('cidade'),
    uf: document.getElementById('uf')
  };

  let ultimoCep = '';
  let controle = null;

  function aplicarMascara() {
    const digitos = campoCep.value.replace(/\D/g, '').slice(0, 8);
    campoCep.value = digitos.length > 5 ? digitos.slice(0, 5) + '-' + digitos.slice(5) : digitos;
    return digitos;
  }

  function preencher(dados) {
    campos.logradouro.value = dados.logradouro || '';
    campos.bairro.value = dados.bairro || '';
    campos.cidade.value = dados.localidade || '';
    campos.uf.value = dados.uf || '';
  }

  async function consultar(cep) {
    if (controle) { controle.abort(); }
    const meuControle = new AbortController();
    controle = meuControle;
    const prazo = setTimeout(function () { meuControle.abort(); }, 8000);
    status.textContent = 'Buscando endereço...';

    try {
      const resposta = await fetch('https://viacep.com.br/ws/' + cep + '/json/', { signal: meuControle.signal });
      if (!resposta.ok) { throw new Error('Resposta ' + resposta.status); }
      const dados = await resposta.json();

      if (dados.erro) {
        ultimoCep = '';
        status.textContent = 'CEP não encontrado. Preencha o endereço manualmente.';
        campos.logradouro.focus();
        return;
      }

      preencher(dados);
      status.textContent = 'Endereço preenchido. Confira e informe o número.';
      (dados.logradouro ? campos.numero : campos.logradouro).focus();
    } catch (erro) {
      if (meuControle !== controle) { return; }  // uma consulta mais nova substituiu esta
      ultimoCep = '';
      status.textContent = 'Não foi possível consultar o CEP agora. Preencha o endereço manualmente.';
    } finally {
      clearTimeout(prazo);
    }
  }

  campoCep.addEventListener('input', function () {
    const digitos = aplicarMascara();
    if (digitos.length < 8) {
      ultimoCep = '';
      status.textContent = '';
      return;
    }
    if (digitos !== ultimoCep) {
      ultimoCep = digitos;
      consultar(digitos);
    }
  });
});