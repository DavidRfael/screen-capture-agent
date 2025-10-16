package br.com.chamado.chamado_crawler.utils;

import java.util.HashMap;
import java.util.Map;

public class TextCorrector {

    private static final Map<String, String> CORRECOES = new HashMap<>();

    static {

        CORRECOES.put("Sistemaindisponivel", "Sistema indisponível");
        CORRECOES.put("Sistemacomecouficarmuitolentoeagoraestaindisponivel", "Sistema começou ficar muito lento e agora está indisponível");
        CORRECOES.put("EscrituracaoFiscal", "Escrituração Fiscal");
        CORRECOES.put("O urgente", "Urgente");

    }

    public static String corrigir(String texto) {
        if (texto == null || texto.isBlank()) return "";
        return CORRECOES.getOrDefault(texto.trim(), texto.trim());
    }
}
