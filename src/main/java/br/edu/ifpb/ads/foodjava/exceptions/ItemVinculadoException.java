package br.edu.ifpb.ads.foodjava.exceptions;

public class ItemVinculadoException extends RuntimeException {
    public ItemVinculadoException(String mensagem) {
        super(mensagem);
    }
}