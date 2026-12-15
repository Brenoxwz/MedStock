package br.edu.unifan.medstock.model;

/**
 * Perfis de acesso suportados pelo sistema MedStock UNIFAN.
 *
 * <p>Define os papéis operacionais utilizados no controle de permissões
 * entre farmácia, corpo clínico e pacientes.</p>
 */
public enum PerfilUsuario {
    /** Administrador ou farmacêutico responsável pelo estoque e dispensação. */
    ADMIN_FARMACIA("Farmacêutico / Estoque"),
    /** Médico habilitado para emissão de receitas e consulta de disponibilidade. */
    MEDICO("Médico"),
    /** Paciente que acompanha suas receitas e gerencia alarmes de doses. */
    PACIENTE("Paciente");

    private final String descricao;

    /**
     * Constrói um perfil de usuário com descrição legível para exibição.
     *
     * @param descricao descrição amigável do perfil
     */
    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Retorna a descrição amigável do perfil de acesso.
     *
     * @return descrição textual do perfil
     */
    public String getDescricao() {
        return descricao;
    }
}
