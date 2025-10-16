package br.com.chamado.chamado_crawler.model;

import java.sql.Timestamp;

public class Chamado {
    private String data;
    private String titulo;
    private String descricao;
    private String areaImpactada;
    private String solicitante;
    private String prioridade;
    private String tela;
    private String arquivoImagem;

    public Chamado() {
    }

    public Chamado(String data, String titulo, String descricao, String areaImpactada, String solicitante, String prioridade, String tela, String arquivoImagem) {
        this.data = data;
        this.titulo = titulo;
        this.descricao = descricao;
        this.areaImpactada = areaImpactada;
        this.solicitante = solicitante;
        this.prioridade = prioridade;
        this.tela = tela;
        this.arquivoImagem = arquivoImagem;
    }

    public String getAreaImpactada() {
        return areaImpactada;
    }

    public void setAreaImpactada(String areaImpactada) {
        this.areaImpactada = areaImpactada;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(String solicitante) {
        this.solicitante = solicitante;
    }

    public String getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(String prioridade) {
        this.prioridade = prioridade;
    }

    public String getTela() {
        return tela;
    }

    public void setTela(String tela) {
        this.tela = tela;
    }

    public String getArquivoImagem() {
        return arquivoImagem;
    }

    public void setArquivoImagem(String arquivoImagem) {
        this.arquivoImagem = arquivoImagem;
    }
}
