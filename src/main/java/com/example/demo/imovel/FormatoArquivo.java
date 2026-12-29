package com.example.demo.imovel;

import java.util.Arrays;

/** Formatos aceitos, reconhecidos pelo conteúdo do arquivo, e não pelo nome que o navegador envia. */
enum FormatoArquivo {
    PDF("application/pdf", "pdf"),
    JPG("image/jpeg", "jpg"),
    PNG("image/png", "png"),
    WEBP("image/webp", "webp");

    private final String tipo;
    private final String extensao;

    FormatoArquivo(String tipo, String extensao) {
        this.tipo = tipo;
        this.extensao = extensao;
    }

    String tipo() {
        return tipo;
    }

    String extensao() {
        return extensao;
    }

    /** Recebe os primeiros 12 bytes do arquivo; devolve null se o formato não é aceito. */
    static FormatoArquivo detectar(byte[] b) {
        if (comecaCom(b, 0, '%', 'P', 'D', 'F', '-')) {
            return PDF;
        }
        if (comecaCom(b, 0, 0xFF, 0xD8, 0xFF)) {
            return JPG;
        }
        if (comecaCom(b, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A)) {
            return PNG;
        }
        if (comecaCom(b, 0, 'R', 'I', 'F', 'F') && comecaCom(b, 8, 'W', 'E', 'B', 'P')) {
            return WEBP;
        }
        return null;
    }

    private static boolean comecaCom(byte[] dados, int posicao, int... esperado) {
        if (dados.length < posicao + esperado.length) {
            return false;
        }
        byte[] trecho = Arrays.copyOfRange(dados, posicao, posicao + esperado.length);
        for (int i = 0; i < esperado.length; i++) {
            if ((trecho[i] & 0xFF) != esperado[i]) {
                return false;
            }
        }
        return true;
    }
}