package model;

import java.math.BigDecimal;

public final class Aluno extends Usuario{

    private final String MATRICULA;

    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.MATRICULA =  Validacao.exigirTexto(matricula, "Martricula");
    }

    public String obterMatricula() {
        return MATRICULA;
    }

    @Override
    public int obterLimiteLivros() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'obterLimiteLivros'");
    }

    @Override
    public int obterPrazoDevolucao() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'obterPrazoDevolucao'");
    }

    @Override
    public BigDecimal obterMultaDiaria() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'obterMultaDiaria'");
    }

    

}

