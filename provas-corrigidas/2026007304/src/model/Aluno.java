package model;

import java.math.BigDecimal;

public abstract class Aluno extends Usuario{
    private static final int LIMITE_LIVROS = 3;
    private static final int PRAZO_DEVOLUCAO = 7;
    private static final BigDecimal MULTA_DIARIA = new BigDecimal(1.00);
    private final String matricula;

    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = Validacao.exigirTexto(matricula, "MATRICULA");
    }

    /** {@inheritDoc} */
    public static int getLimiteLivros() {
        return LIMITE_LIVROS;
    }

    /** {@inheritDoc} */
    public static int getPrazoDevolucao() {
        return PRAZO_DEVOLUCAO;
    }

    /** {@inheritDoc} */
    public static BigDecimal getMultaDiaria() {
        return MULTA_DIARIA;
    }
    
    /** {@inheritDoc} */
    public final String obterMatricula(){
        return "Aluno | " + "nome" + matricula;
    }

    public final void setMatricula(String matricula){
        matricula = this.matricula;
    }

} 