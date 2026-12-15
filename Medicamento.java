package br.edu.unifan.medstock.model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * Entidade principal do catálogo e controle de estoque de medicamentos.
 *
 * <p>Concentra metadados regulatórios (EAN, princípio ativo, lote, validade,
 * controle especial) e regras de domínio para detecção de estoque mínimo
 * e proximidade de vencimento.</p>
 */
public class Medicamento {
    private String id;
    private String codigoBarras;
    private String nome;
    private String principioAtivo;
    private String categoria;
    private String dosagem;
    private String fabricante;
    private String lote;
    private String dataValidade;
    private int quantidadeAtual;
    private int estoqueMinimo;
    private String unidadeMedida;
    private String localizacao;
    private boolean controlado;

    /**
     * Construtor padrão utilizado na desserialização de dados.
     */
    public Medicamento() {
    }

    /**
     * Constrói um medicamento com todos os atributos de catálogo e estoque.
     *
     * @param id identificador único do medicamento
     * @param codigoBarras código EAN / código de barras
     * @param nome nome comercial ou denominação principal
     * @param principioAtivo substância ativa
     * @param categoria classe terapêutica
     * @param dosagem concentração/dosagem (ex.: {@code 500 mg})
     * @param fabricante laboratório fabricante
     * @param lote código do lote
     * @param dataValidade data de validade no formato ISO {@code yyyy-MM-dd}
     * @param quantidadeAtual saldo disponível em estoque
     * @param estoqueMinimo nível mínimo de segurança
     * @param unidadeMedida unidade de contagem (ex.: Comprimidos, Frascos)
     * @param localizacao endereço físico na farmácia
     * @param controlado {@code true} se exigir retenção de receita / controle especial
     */
    public Medicamento(String id, String codigoBarras, String nome, String principioAtivo,
                       String categoria, String dosagem, String fabricante, String lote,
                       String dataValidade, int quantidadeAtual, int estoqueMinimo,
                       String unidadeMedida, String localizacao, boolean controlado) {
        this.id = id;
        this.codigoBarras = codigoBarras;
        this.nome = nome;
        this.principioAtivo = principioAtivo;
        this.categoria = categoria;
        this.dosagem = dosagem;
        this.fabricante = fabricante;
        this.lote = lote;
        this.dataValidade = dataValidade;
        this.quantidadeAtual = quantidadeAtual;
        this.estoqueMinimo = estoqueMinimo;
        this.unidadeMedida = unidadeMedida;
        this.localizacao = localizacao;
        this.controlado = controlado;
    }

    /**
     * Indica se o saldo atual está igual ou abaixo do estoque mínimo configurado.
     *
     * @return {@code true} quando o estoque exige reposição
     */
    public boolean isEstoqueBaixo() {
        return quantidadeAtual <= estoqueMinimo;
    }

    /**
     * Verifica se o medicamento vence dentro da janela de dias informada (ou já venceu).
     *
     * @param diasLimite quantidade máxima de dias até o vencimento
     * @return {@code true} se estiver próximo do vencimento ou vencido
     */
    public boolean isProximoVencimento(int diasLimite) {
        return parseDataValidade()
                .map(validade -> ChronoUnit.DAYS.between(LocalDate.now(), validade) <= diasLimite)
                .orElse(false);
    }

    /**
     * Indica se a data de validade já ultrapassou a data corrente.
     *
     * @return {@code true} se o lote estiver vencido
     */
    public boolean isVencido() {
        return parseDataValidade()
                .map(validade -> validade.isBefore(LocalDate.now()))
                .orElse(false);
    }

    private Optional<LocalDate> parseDataValidade() {
        if (dataValidade == null || dataValidade.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(dataValidade.trim()));
        } catch (DateTimeParseException ignored) {
            return Optional.empty();
        }
    }

    /** @return identificador único do medicamento */
    public String getId() { return id; }

    /** @param id identificador único do medicamento */
    public void setId(String id) { this.id = id; }

    /** @return código de barras EAN */
    public String getCodigoBarras() { return codigoBarras; }

    /** @param codigoBarras código de barras EAN */
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    /** @return nome do medicamento */
    public String getNome() { return nome; }

    /** @param nome nome do medicamento */
    public void setNome(String nome) { this.nome = nome; }

    /** @return princípio ativo */
    public String getPrincipioAtivo() { return principioAtivo; }

    /** @param principioAtivo princípio ativo */
    public void setPrincipioAtivo(String principioAtivo) { this.principioAtivo = principioAtivo; }

    /** @return categoria terapêutica */
    public String getCategoria() { return categoria; }

    /** @param categoria categoria terapêutica */
    public void setCategoria(String categoria) { this.categoria = categoria; }

    /** @return dosagem do medicamento */
    public String getDosagem() { return dosagem; }

    /** @param dosagem dosagem do medicamento */
    public void setDosagem(String dosagem) { this.dosagem = dosagem; }

    /** @return fabricante do medicamento */
    public String getFabricante() { return fabricante; }

    /** @param fabricante fabricante do medicamento */
    public void setFabricante(String fabricante) { this.fabricante = fabricante; }

    /** @return código do lote */
    public String getLote() { return lote; }

    /** @param lote código do lote */
    public void setLote(String lote) { this.lote = lote; }

    /** @return data de validade no formato ISO {@code yyyy-MM-dd} */
    public String getDataValidade() { return dataValidade; }

    /** @param dataValidade data de validade no formato ISO {@code yyyy-MM-dd} */
    public void setDataValidade(String dataValidade) { this.dataValidade = dataValidade; }

    /** @return saldo atual em estoque */
    public int getQuantidadeAtual() { return quantidadeAtual; }

    /** @param quantidadeAtual saldo atual em estoque */
    public void setQuantidadeAtual(int quantidadeAtual) { this.quantidadeAtual = quantidadeAtual; }

    /** @return estoque mínimo de segurança */
    public int getEstoqueMinimo() { return estoqueMinimo; }

    /** @param estoqueMinimo estoque mínimo de segurança */
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    /** @return unidade de medida */
    public String getUnidadeMedida() { return unidadeMedida; }

    /** @param unidadeMedida unidade de medida */
    public void setUnidadeMedida(String unidadeMedida) { this.unidadeMedida = unidadeMedida; }

    /** @return localização física no estoque */
    public String getLocalizacao() { return localizacao; }

    /** @param localizacao localização física no estoque */
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    /** @return {@code true} se for medicamento controlado */
    public boolean isControlado() { return controlado; }

    /** @param controlado {@code true} se for medicamento controlado */
    public void setControlado(boolean controlado) { this.controlado = controlado; }
}
