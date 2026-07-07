package br.edu.ifpb.ads.foodjava.controller;

import java.util.List;
import br.edu.ifpb.ads.foodjava.model.Pedido;
import br.edu.ifpb.ads.foodjava.repository.PedidoRepository;

public class PedidoController {
    
    private PedidoRepository repository;
    private List<Pedido> pedidos;
    
    public PedidoController() {
        this.repository = new PedidoRepository();
        this.pedidos = repository.carregar();
    }
    
    public void registrarNovoPedido(Pedido novoPedido) {
        this.pedidos.add(novoPedido);
        this.repository.salvar(this.pedidos);
    }
    
    public List<Pedido> getPedidos() {
        return this.pedidos;
    }
    
    // A CORREÇÃO DO BUG DO CANCELAMENTO! 
    public void atualizarStatusPedido(Pedido pedidoAtualizado) {
        // Procuramos a posição exata daquele pedido usando o nosso novo ID!
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getId().equals(pedidoAtualizado.getId())) {
                pedidos.set(i, pedidoAtualizado); // Substituímos o velho pelo novo (cancelado)
                break;
            }
        }
        // Salvamos no ficheiro JSON! Agora o Alzheimer desapareceu.
        repository.salvar(pedidos);
    }
}