package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Aluno extends Usuario{
    private final String matricula;

    public Aluno(String identificador, String nome, String email, String matricula){
        super(identificador, nome, email);
        this.matricula = Validacao.exigirTexto(matricula, "Matrícula");
    }

    public String obterMatricula(){
        return matricula;
    }

    @Override
    public int obterLimiteLivros(){
        return 3;
    }

    @Override
    public int obterPrazoDevolucao(){
        return 7;
    }

    @Override
    public BigDecimal obterMultaDiaria(){
        if(LocalDate.now().isAfter(LocalDate.now().minusDays(7))){
            return BigDecimal.valueOf(LocalDate.now().getDayOfMonth() * 1.0);
        }else{
            return BigDecimal.valueOf(0);
        }
    }

    @Override 
    public String obterDescricao(){
        return "Aluno | " + super.obterDescricao() + " | Matrícula: " + obterMatricula();
    }

}