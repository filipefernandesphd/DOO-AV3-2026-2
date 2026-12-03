package model;

public final class Aluno extends Usuario {

    public Aluno(String identificador, String nome, String email){
         super(identificador, nome, email);

         identificador = "Aluno";
         nome = "Ana";
         email = "ana@instituicao.br";
    }    
}
