package br.edu.ifpb.ads.foodjava.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import br.edu.ifpb.ads.foodjava.exceptions.StatusInvalidoException;
import br.edu.ifpb.ads.foodjava.exceptions.CancelamentoNaoPermitidoException;

public class Pedido {

    // --- REQUISITOS DO EDITAL 3.4 ---
    private String id; // O Identificador Único!
    private List<ItemCardapio> pedidoCliente = new ArrayList<>(); 
    private Cliente cliente;
    private StatusPedido statusPedido = StatusPedido.AGUARDANDO_CONFIRMACAO; 
    private LocalDateTime dataHora;
    private double valorTotal; // O Valor Total da compra!
    
    public Pedido() {
        // Gera um código de 6 letras e números automaticamente quando o pedido nasce!
        this.id = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
    
    // --- GETTERS E SETTERS ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public List<ItemCardapio> getPedidoCliente() { return pedidoCliente; }
    public void setPedidoCliente(List<ItemCardapio> pedidoCliente) { this.pedidoCliente = pedidoCliente; }
    
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime dataHora) { this.dataHora = dataHora; }
    
    public double getValorTotal() { return valorTotal; }
    
    public StatusPedido getStatusPedido() { return statusPedido; }
    
    // Calcula a soma de todas as comidas do carrinho
    public void calcularTotal() {
        double total = 0;
        if (pedidoCliente != null) {
            for (ItemCardapio item : pedidoCliente) {
                total += item.getPreco();
            }
        }
        this.valorTotal = total;
    }
    
    // --- LÓGICA DE NEGÓCIO ---
    public enum StatusPedido {
        AGUARDANDO_CONFIRMACAO, CONFIRMADO, EM_PREPARO, SAIU_PARA_ENTREGA, ENTREGUE, CANCELADO
    }
    
    public StatusPedido avancarStatus() {
        if(statusPedido == StatusPedido.AGUARDANDO_CONFIRMACAO) {
            statusPedido = StatusPedido.CONFIRMADO;
        }
        else if (statusPedido == StatusPedido.CONFIRMADO) {
            statusPedido = StatusPedido.EM_PREPARO;
        }
        else if (statusPedido == StatusPedido.EM_PREPARO) {
            statusPedido = StatusPedido.SAIU_PARA_ENTREGA;
        }
        else if (statusPedido == StatusPedido.SAIU_PARA_ENTREGA) {
            statusPedido = StatusPedido.ENTREGUE;
        }
        else {
            throw new StatusInvalidoException("Erro: O pedido já foi entregue, não pode avançar mais!");
        }
        return statusPedido;
    }

    public void cancelarPedido() {
        if (this.statusPedido == StatusPedido.AGUARDANDO_CONFIRMACAO) {
            this.statusPedido = StatusPedido.CANCELADO;
        } else {
            throw new CancelamentoNaoPermitidoException("Erro: O pedido já está a ser processado e não pode ser cancelado!");
        }
    }

    // A MAGIA VISUAL: Agora a lista vai mostrar o código do pedido, a quantidade e o preço!
    @Override
    public String toString() {
        int totalItens = (pedidoCliente != null) ? pedidoCliente.size() : 0;
        return String.format("Pedido #%s | %d itens | Total: R$ %.2f | Status: %s", id, totalItens, valorTotal, statusPedido);
    }
}