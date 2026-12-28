/* Formulário de regra: ajusta textos por tipo e sugere valores e datas a partir do cadastro do imóvel. */
document.addEventListener('DOMContentLoaded', function () {
  const form = document.getElementById('form-regra');
  const tipo = document.getElementById('tipo');
  const valor = document.getElementById('valor');
  const dataInicio = document.getElementById('dataInicio');
  const dataFim = document.getElementById('dataFim');
  const dica = document.getElementById('dica-tipo');
  const dicaCadastro = document.getElementById('dica-cadastro');
  const rotuloInicio = document.getElementById('rotulo-inicio');
  if (!form || !tipo || !valor || !dataInicio || !dataFim || !dica || !dicaCadastro || !rotuloInicio) { return; }

  const dados = form.dataset;
  const novo = dados.novo === 'true';
  const nomesMeses = ['janeiro', 'fevereiro', 'março', 'abril', 'maio', 'junho', 'julho',
                      'agosto', 'setembro', 'outubro', 'novembro', 'dezembro'];

  const textos = {
    ATO: { inicio: 'Data do ato', dica: 'Pagamento único, na data informada.' },
    MENSAL: { inicio: 'Primeiro vencimento', dica: 'Uma parcela por mês, do primeiro ao último vencimento.' },
    ANUAL: { inicio: 'Primeiro vencimento', dica: 'Uma parcela por ano, do primeiro ao último vencimento.' }
  };

  function numero(texto) {
    return texto === undefined || texto === '' ? null : parseFloat(texto);
  }

  function dinheiro(n) {
    return n.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  function dataBr(iso) {
    const p = iso.split('-');
    return p[2] + '/' + p[1] + '/' + p[0];
  }

  /** O que o cadastro do imóvel diz sobre este tipo, e quanto já foi distribuído entre os credores. */
  function sugestao(t) {
    if (t === 'ATO') {
      return {
        cadastro: numero(dados.atoCadastro),
        distribuido: numero(dados.atoDistribuido) || 0,
        resumo: dados.atoData ? ' (em ' + dataBr(dados.atoData) + ')' : ''
      };
    }
    if (t === 'MENSAL') {
      const fim = dados.mensalFim ? ', até ' + dados.mensalFim.split('-').reverse().join('/') : '';
      return {
        cadastro: numero(dados.mensalCadastro),
        distribuido: numero(dados.mensalDistribuido) || 0,
        resumo: ' por mês' + fim
      };
    }
    if (t === 'ANUAL') {
      const mes = dados.anualMes ? ', em ' + nomesMeses[parseInt(dados.anualMes, 10) - 1] : '';
      return {
        cadastro: numero(dados.anualCadastro),
        distribuido: numero(dados.anualDistribuido) || 0,
        resumo: ' por ano' + mes
      };
    }
    return null;
  }

  function atualizarDicaCadastro(t) {
    const s = sugestao(t);
    if (!s || s.cadastro === null) {
      dicaCadastro.textContent = '';
      return null;
    }
    const restante = Math.max(0, Math.round((s.cadastro - s.distribuido) * 100) / 100);
    let texto = 'Cadastro: ' + dinheiro(s.cadastro) + s.resumo + '. Já distribuído: ' + dinheiro(s.distribuido) + '. ';
    texto += restante > 0 ? 'Falta distribuir ' + dinheiro(restante) + '.' : 'Nada falta distribuir.';
    dicaCadastro.textContent = texto;
    return restante;
  }

  function sugerir(t) {
    const restante = atualizarDicaCadastro(t);
    if (!novo || restante === null) { return; }
    if (valor.value === '' || valor.dataset.auto === '1') {
      valor.value = restante.toFixed(2).replace('.', ',');
      valor.dataset.auto = '1';
    }
    if (t === 'ATO') {
      if (dados.atoData && dataInicio.value === '') {
        dataInicio.value = dados.atoData;
        dataInicio.dataset.auto = '1';
      }
    } else if (dataInicio.dataset.auto === '1') {
      // a data veio da sugestão do ato; não serve para os outros tipos
      dataInicio.value = '';
      dataInicio.dataset.auto = '0';
    }
    if (t !== 'MENSAL' && dataFim.dataset.auto === '1') {
      dataFim.value = '';
      dataFim.dataset.auto = '0';
    }
    ajustarFim();
  }

  /** Mensal: o último vencimento usa o mês de "Mensais até" do cadastro e o mesmo dia do primeiro vencimento. */
  function ajustarFim() {
    if (!novo || tipo.value !== 'MENSAL' || !dados.mensalFim || !dataInicio.value) { return; }
    if (dataFim.value !== '' && dataFim.dataset.auto !== '1') { return; }
    const dia = parseInt(dataInicio.value.slice(8, 10), 10);
    const partes = dados.mensalFim.split('-').map(Number);
    const ultimoDia = new Date(partes[0], partes[1], 0).getDate();
    dataFim.value = dados.mensalFim + '-' + String(Math.min(dia, ultimoDia)).padStart(2, '0');
    dataFim.dataset.auto = '1';
  }

  function aplicar() {
    const t = textos[tipo.value];
    dica.textContent = t ? t.dica : '';
    rotuloInicio.textContent = t ? t.inicio : 'Primeiro vencimento';
    const ehAto = tipo.value === 'ATO';
    dataFim.disabled = ehAto;
    if (ehAto) { dataFim.value = ''; }
    sugerir(tipo.value);
  }

  valor.addEventListener('input', function () { valor.dataset.auto = '0'; });
  dataFim.addEventListener('input', function () { dataFim.dataset.auto = '0'; });
  dataInicio.addEventListener('input', function () { dataInicio.dataset.auto = '0'; });
  dataInicio.addEventListener('change', function () {
    dataInicio.dataset.auto = '0';
    ajustarFim();
  });
  tipo.addEventListener('change', aplicar);
  aplicar();
});