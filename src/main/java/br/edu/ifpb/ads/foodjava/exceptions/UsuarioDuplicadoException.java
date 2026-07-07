package br.edu.ifpb.ads.foodjava.exceptions;

public class UsuarioDuplicadoException extends RuntimeException {
    public UsuarioDuplicadoException(String mensagem) {
        super(mensagem);
    }
}