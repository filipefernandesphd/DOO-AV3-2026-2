package model;

import java.math.BigDecimal;

/** Dados comuns e regras polimórficas dos usuários da biblioteca. */
public abstract class Usuario implements IPoliticaEmprestimo {
    private final String identificador;
    private final String nome;
    private final String email;

    /**
     * Inicializa os dados obrigatórios compartilhados pelas categorias.
     *
     * @param identificador identificador único do usuário
     * @param nome nome do usuário
     * @param email endereço de correio eletrônico
     * @throws IllegalArgumentException quando um campo está vazio
     */
    protected Usuario(String identificador, String nome, String email) {
        this.identificador = Validacao.exigirTexto(identificador, "Identificador do usuário");
        this.nome = Validacao.exigirTexto(nome, "Nome");
        this.email = Validacao.exigirTexto(email, "E-mail");
    }

    /**
     * Obtém o identificador do usuário.
     * @return identificador único
     */
    public final String obterIdentificador() {
        return identificador;
    }

    /**
     * Obtém o nome do usuário.
     * @return nome cadastrado
     */
    public final String obterNome() {
        return nome;
    }

    /**
     * Obtém o e-mail do usuário.
     * @return endereço de correio eletrônico
     */
    public final String obterEmail() {
        return email;
    }

    /**
     * Descreve os dados compartilhados pelas categorias de usuário.
     * @return descrição dos dados comuns do usuário
     */
    public String obterDescricao() {
        return identificador + " | " + nome + " | " + email;
    }

    /** {@inheritDoc} */
    @Override
    public abstract int obterLimiteLivros();

    /** {@inheritDoc} */
    @Override
    public abstract int obterPrazoDevolucao();

    /** {@inheritDoc} */
    @Override
    public abstract BigDecimal obterMultaDiaria();
}
