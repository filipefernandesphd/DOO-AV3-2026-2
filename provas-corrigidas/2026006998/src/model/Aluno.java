package model;

import java.math.BigDecimal;

public class Aluno extends Usuario {
    private final String matricula;
    private static final String multa = "1.00";
    private static final int LIMITE_LIVROS = 3;
    private static final int PRAZO_DEVOLUCAO = 7;

    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = Validacao.exigirTexto(matricula, "matricula");
    }

    @Override
    public int obterLimiteLivros() {
        return this.LIMITE_LIVROS;
    }

    @Override
    public BigDecimal obterMultaDiaria() {
        return new BigDecimal(multa);
    }

    @Override
    public int obterPrazoDevolucao() {
        return this.PRAZO_DEVOLUCAO;
    }

    @Override
    public String obterDescricao() {
        return "Aluno | " + super.obterDescricao() + " | Matricula " + matricula;
    }

    public String obterMatricula() {
        return matricula;
    }

}
