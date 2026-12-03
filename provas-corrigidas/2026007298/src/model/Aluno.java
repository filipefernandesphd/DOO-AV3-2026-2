package model;

import java.math.BigDecimal;

public final class Aluno extends Usuario{
    private static final int LIMITE_LIVROS = 3; 
    private static final int PRAZO_DEVOLUCAO = 7;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal("1.00");
    private final String matricula;

    //validada matricula com validacao.exigir texto

    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = Validacao.exigirTexto(matricula, "Matrícula");
    }

    public String obterMatricula(){
        return matricula;
    }

    @Override
    public int obterLimiteLivros(){
        return LIMITE_LIVROS;
    }

    @Override
    public int obterPrazoDevolucao(){
        return PRAZO_DEVOLUCAO;
    }

     @Override
    public BigDecimal obterMultaDiaria() {
        return MULTA_DIARIA;
    }

    public String obterDescricao() {
        return "Aluno | " + super.obterDescricao() + " | Matrícula: " + matricula;
    }




}

