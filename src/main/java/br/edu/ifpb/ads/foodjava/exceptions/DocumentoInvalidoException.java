package br.edu.ifpb.ads.foodjava.exceptions;

public class DocumentoInvalidoException extends RuntimeException {
    public DocumentoInvalidoException(String mensagem) {
        super(mensagem);
    }
}