package br.edu.ifpb.ads.foodjava.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import br.edu.ifpb.ads.foodjava.exceptions.CancelamentoNaoPermitidoException;
import br.edu.ifpb.ads.foodjava.exceptions.StatusInvalidoException;
import br.edu.ifpb.ads.foodjava.model.Pedido.StatusPedido;

public class PedidoTest {

    // Diferença aceita ao comparar valores double
    private static final double TOLERANCIA = 0.001;

    private ItemCardapio itemComPreco(double preco) {
        ItemCardapio item = new ItemCardapio();
        item.setPreco(preco);
        return item;
    }

    @Test
    public void somaOPrecoDosItens() {
        Pedido pedido = new Pedido();
        pedido.getPedidoCliente().add(itemComPreco(10.00));
        pedido.getPedidoCliente().add(itemComPreco(5.00));

        pedido.calcularTotal();

        assertEquals(15.00, pedido.getValorTotal(), TOLERANCIA);
    }

    @Test
    public void pedidoSemItensTemTotalZero() {
        Pedido pedido = new Pedido();

        pedido.calcularTotal();

        assertEquals(0.00, pedido.getValorTotal(), TOLERANCIA);
    }

    @Test
    public void avancaPorTodasAsEtapasAteAEntrega() {
        Pedido pedido = new Pedido();

        assertEquals(StatusPedido.AGUARDANDO_CONFIRMACAO, pedido.getStatusPedido());
        assertEquals(StatusPedido.CONFIRMADO, pedido.avancarStatus());
        assertEquals(StatusPedido.EM_PREPARO, pedido.avancarStatus());
        assertEquals(StatusPedido.SAIU_PARA_ENTREGA, pedido.avancarStatus());
        assertEquals(StatusPedido.ENTREGUE, pedido.avancarStatus());
    }

    @Test
    public void pedidoEntregueNaoAvancaMais() {
        Pedido pedido = new Pedido();
        for (int etapa = 0; etapa < 4; etapa++) {
            pedido.avancarStatus();
        }

        assertThrows(StatusInvalidoException.class, pedido::avancarStatus);
        assertEquals(StatusPedido.ENTREGUE, pedido.getStatusPedido());
    }

    @Test
    public void cancelaPedidoQueAguardaConfirmacao() {
        Pedido pedido = new Pedido();

        pedido.cancelarPedido();

        assertEquals(StatusPedido.CANCELADO, pedido.getStatusPedido());
    }

    @Test
    public void naoCancelaPedidoConfirmado() {
        Pedido pedido = new Pedido();
        pedido.avancarStatus();

        assertThrows(CancelamentoNaoPermitidoException.class, pedido::cancelarPedido);
        assertEquals(StatusPedido.CONFIRMADO, pedido.getStatusPedido());
    }

    @Test
    public void pedidoCanceladoNaoAvanca() {
        Pedido pedido = new Pedido();
        pedido.cancelarPedido();

        assertThrows(StatusInvalidoException.class, pedido::avancarStatus);
    }
}
