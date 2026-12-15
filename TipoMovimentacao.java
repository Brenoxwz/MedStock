package br.edu.unifan.medstock.model;

/**
 * Tipos de movimentação auditável suportados no controle de estoque.
 */
public enum TipoMovimentacao {
    /** Entrada de unidades no estoque (ex.: nota fiscal ou reposição). */
    ENTRADA,
    /** Saída de unidades por dispensação ou consumo interno. */
    SAIDA,
    /** Ajuste manual de inventário para definição direta do saldo. */
    AJUSTE,
    /** Baixa por descarte de lote vencido ou impróprio para uso. */
    DESCARTE_VENCIDO
}
