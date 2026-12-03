package model;
import java.math.BigDecimal;

import model.Usuario;

public final class Aluno extends Usuario {
    private final String identificador;
    private final String nome;
    private final String email;
    private final String matricula;
    private static final int LIMITE_LIVROS = 3;
    private static final int PRAZO_DEVOLUCAO = 7;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("1.00");

    /**
     * @param identificador
     * @param nome
     * @param email
     * @param matricula 
     */
    
    protected Aluno(String identificador, String nome, String email, String matricula) {
        this.identificador = Validacao.exigirTexto(identificador, "Identificador do usuário");
        this.nome = Validacao.exigirTexto(nome, "Nome");
        this.email = Validacao.exigirTexto(email, "E-mail");
        this.matricula = Validacao.exigirTexto(email, "matricula");
    }

    private static Aluno novoAluno() {
        return new Aluno("A1", "Ana", "ana@instituicao.br", "2026001");
    }

     public String getIdentificador() {
        return identificador;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public final String obterMatricula() {
        return matricula;
    }

    /** {@inheritDoc} */
    @Override
    public int obterLimiteLivros() {
        return LIMITE_LIVROS;
    }

    /** {@inheritDoc} */
    @Override
    public int obterPrazoDevolucao() {
        return PRAZO_DEVOLUCAO;
    }

    /** {@inheritDoc} */
    @Override
    public BigDecimal obterMultaDiaria() {
        return MULTA_DIARIA;
    }

    /** {@inheritDoc} */
    @Override
    public String obterDescricao() {
        return "Aluno | " + super.obterDescricao() + " | Matrícula: " + matricula;
    }
}
