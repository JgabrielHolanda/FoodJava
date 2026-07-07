package br.edu.ifpb.ads.foodjava.exceptions;

public class CancelamentoNaoPermitidoException extends RuntimeException {
    public CancelamentoNaoPermitidoException(String mensagem) {
        super(mensagem);
    }
}