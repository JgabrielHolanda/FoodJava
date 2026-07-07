package br.edu.ifpb.ads.foodjava.controller;

import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import br.edu.ifpb.ads.foodjava.exceptions.ArquivoImportacaoException;
import br.edu.ifpb.ads.foodjava.exceptions.ItemVinculadoException;
import br.edu.ifpb.ads.foodjava.model.ItemCardapio;
import br.edu.ifpb.ads.foodjava.model.Pedido;
import br.edu.ifpb.ads.foodjava.repository.ItemCardapioRepository;

public class CardapioController {

    private ItemCardapioRepository repository;
    private List<ItemCardapio> cardapio;

    public CardapioController() {
        this.repository = new ItemCardapioRepository();
        this.cardapio = repository.carregar();
    }

    public List<ItemCardapio> getCardapio() {
        return this.cardapio;
    }

    // --- ADICIONAR COMIDA NOVA ---
    public void adicionarItem(ItemCardapio item) {
        this.cardapio.add(item);
        this.repository.salvar(this.cardapio);
    }

    // --- REMOVER COMIDA (COM A REGRA DE SEGURANÇA DO EDITAL) ---
    public void removerItem(ItemCardapio itemParaRemover) {
        
        PedidoController pedidoController = new PedidoController();
        
        // Vamos varrer todos os pedidos da loja
        for (Pedido pedido : pedidoController.getPedidos()) {
            // Se o pedido ainda está na cozinha ou a caminho...
            if (pedido.getStatusPedido() != Pedido.StatusPedido.ENTREGUE &&
                pedido.getStatusPedido() != Pedido.StatusPedido.CANCELADO) {
                
                // Procuramos se a nossa comida está no meio do pedido da pessoa
                for (ItemCardapio itemNoPedido : pedido.getPedidoCliente()) {
                    if (itemNoPedido.getNome().equals(itemParaRemover.getNome())) {
                        // Ativamos o escudo! O Professor adora isto.
                        throw new ItemVinculadoException("Erro: O item '" + itemParaRemover.getNome() + "' está num pedido em andamento e não pode ser apagado!");
                    }
                }
            }
        }

        // Se ninguém estiver à espera dessa comida, podemos apagá-la à vontade!
        this.cardapio.removeIf(i -> i.getNome().equals(itemParaRemover.getNome()));
        this.repository.salvar(this.cardapio);
    }

    // --- A IMPORTAÇÃO MÁGICA DO JSON ---
    public void importarJsonExterno(File arquivoJson) {
        try (FileReader leitor = new FileReader(arquivoJson)) {
            
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<ArrayList<ItemCardapio>>(){}.getType();
            List<ItemCardapio> itensImportados = gson.fromJson(leitor, tipoLista);

            if (itensImportados == null || itensImportados.isEmpty()) {
                throw new ArquivoImportacaoException("O ficheiro JSON está vazio ou não é um cardápio válido.");
            }

            // Junta as comidas do ficheiro novo com as comidas que já tínhamos
            this.cardapio.addAll(itensImportados);
            this.repository.salvar(this.cardapio);

        } catch (ArquivoImportacaoException e) {
            throw e; // Lança a nossa exceção chique
        } catch (Exception e) {
            // Se der erro de leitura, avisa em vez de explodir o sistema
            throw new ArquivoImportacaoException("Erro fatal ao ler o ficheiro: Verifica se o formato JSON está correto.");
        }
    }
}