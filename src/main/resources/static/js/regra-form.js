/* Ajusta o formulário de regra conforme o tipo de pagamento. */
 document.addEventListener('DOMContentLoaded', function() {
    const tipo = document.getElementById('tipo');
    const dataFim = document.getElementById('dataFim');
    const dica = document.getElementById('dica-tipo');
    const rotuloInicio = document.getElementById('rotulo-inicio');
    if (!tipo || !dataFim || !dica || !rotuloInicio) { return; }

    const textos = {
        ATO: {
            inicio: 'Data do ato',
            dica: 'Pagamenti único, na data informada.'
        },
        MENSAL: {
            inicio: 'Primeiro vencimento',
            dica: 'Uma parcela por mês, do primeiro ao último vencimento.'
        },
        ANUAL: {
            inicio: 'Primeiro vencimento',
            dica: 'Uma parcela por ano, do primeiro ao último vencimento.'
        },
    };

    function aplicar() {
        const t = textos[tipo.value];
        dica.textContent = t ? t.dica : '';
        rotuloInicio.textContent = t ? t.inicio : 'Primeiro vencimento';
        const ehAto = tipo.value === 'ATO';
        dataFim.disabled = ehAto;
        if (ehAto) { dataFim.value = ''; }
    }

    tipo.addEventListener('change', aplicar);
    aplicar();
 });