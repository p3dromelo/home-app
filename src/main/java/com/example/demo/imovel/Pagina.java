package com.example.demo.imovel;

import java.util.ArrayList;
import java.util.List;

/** Fatia de uma lista, para exibir os itens de N em N. A numeração das páginas começa em 1. */
public class Pagina<T> {

    private final List<T> itens;
    private final int numero;
    private final int tamanho;
    private final int total;

    private Pagina(List<T> itens, int numero, int tamanho, int total) {
        this.itens = itens;
        this.numero = numero;
        this.tamanho = tamanho;
        this.total = total;
    }

    public static <T> Pagina<T> de(List<T> todos, int pagina, int tamanho) {
        int total = todos.size();
        int totalPaginas = Math.max(1, (int) Math.ceil(total / (double) tamanho));
        int numero = Math.min(Math.max(1, pagina), totalPaginas);
        int de = (numero - 1) * tamanho;
        int ate = Math.min(de + tamanho, total);
        return new Pagina<>(new ArrayList<>(todos.subList(de, ate)), numero, tamanho, total);
    }

    public List<T> getItens() { return itens; }

    public int getNumero() { return numero; }

    public int getTotal() { return total; }

    public int getTotalPaginas() {
        return Math.max(1, (int) Math.ceil(total / (double) tamanho));
    }

    public boolean isTemAnterior() { return numero > 1; }

    public boolean isTemProxima() { return numero < getTotalPaginas(); }

    /** Posição do primeiro item exibido (0 se a lista está vazia). */
    public int getInicio() { return total == 0 ? 0 : (numero - 1) * tamanho + 1; }

    /** Posição do último item exibido. */
    public int getFim() { return Math.min(numero * tamanho, total); }

    /** Até 5 números de página ao redor da atual. */
    public List<Integer> getPaginas() {
        int totalPaginas = getTotalPaginas();
        int fim = Math.min(totalPaginas, Math.max(1, numero - 2) + 4);
        int inicio = Math.max(1, fim - 4);
        List<Integer> paginas = new ArrayList<>();
        for (int p = inicio; p <= fim; p++) {
            paginas.add(p);
        }
        return paginas;
    }
}