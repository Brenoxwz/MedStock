package br.edu.unifan.medstock.model;

/**
 * Representa um usuário cadastrado no MedStock UNIFAN
 * (Farmacêutico, Médico ou Paciente).
 */
public class Usuario {
    private String id;
    private String nome;
    private String email;
    private String senha;
    private PerfilUsuario perfil;
    private String registro;

    /**
     * Construtor padrão utilizado na desserialização de dados.
     */
    public Usuario() {
    }

    /**
     * Cria um usuário com todos os atributos obrigatórios de identificação e perfil.
     *
     * @param id identificador único do usuário
     * @param nome nome completo do usuário
     * @param email e-mail institucional utilizado no login
     * @param senha senha de acesso
     * @param perfil perfil de permissão no sistema
     * @param registro registro profissional (CRF/CRM) ou prontuário
     */
    public Usuario(String id, String nome, String email, String senha, PerfilUsuario perfil, String registro) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.perfil = perfil;
        this.registro = registro;
    }

    /** @return identificador único do usuário */
    public String getId() {
        return id;
    }

    /** @param id identificador único do usuário */
    public void setId(String id) {
        this.id = id;
    }

    /** @return nome completo do usuário */
    public String getNome() {
        return nome;
    }

    /** @param nome nome completo do usuário */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /** @return e-mail institucional do usuário */
    public String getEmail() {
        return email;
    }

    /** @param email e-mail institucional do usuário */
    public void setEmail(String email) {
        this.email = email;
    }

    /** @return senha cadastrada do usuário */
    public String getSenha() {
        return senha;
    }

    /** @param senha senha cadastrada do usuário */
    public void setSenha(String senha) {
        this.senha = senha;
    }

    /** @return perfil de acesso do usuário */
    public PerfilUsuario getPerfil() {
        return perfil;
    }

    /** @param perfil perfil de acesso do usuário */
    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }

    /** @return registro profissional (CRF/CRM) ou número de prontuário */
    public String getRegistro() {
        return registro;
    }

    /** @param registro registro profissional (CRF/CRM) ou número de prontuário */
    public void setRegistro(String registro) {
        this.registro = registro;
    }
}
