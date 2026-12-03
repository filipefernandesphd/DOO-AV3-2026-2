package model;
import model.*;

public final class Aluno extends Usuario {
    private final String matricula;

    public Aluno(String identificador, String nome, String email, String matricula) {
        super(identificador, nome, email);
        this.matricula = matricula;
    }

    public String getMatricula() {
        return matricula;
    }
}