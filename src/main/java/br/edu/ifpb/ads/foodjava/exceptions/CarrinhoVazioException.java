package br.edu.ifpb.ads.foodjava.exceptions;

public class CarrinhoVazioException extends RuntimeException {
    public CarrinhoVazioException(String mensagem) {
        super(mensagem);
    }
}