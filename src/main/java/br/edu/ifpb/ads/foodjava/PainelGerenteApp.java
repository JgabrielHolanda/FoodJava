package br.edu.ifpb.ads.foodjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import br.edu.ifpb.ads.foodjava.controller.PedidoController;
import br.edu.ifpb.ads.foodjava.model.ItemCardapio;
import br.edu.ifpb.ads.foodjava.model.Pedido;
import br.edu.ifpb.ads.foodjava.model.Pedido.StatusPedido;

import java.util.ArrayList;
import java.util.List;

public class PainelGerenteApp extends Application {

    private PedidoController pedidoController;
    private ListView<Pedido> listaPedidos;
    private Label lblResumo;
    private ComboBox<String> cbFiltro;

    @Override
    public void start(Stage palcoGerente) throws Exception {
        
        pedidoController = new PedidoController();
        
        Label lblTitulo = new Label("Painel de Controle - Cozinha");
        lblTitulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        // --- 1. A NOSSA NOVA CAIXA DE FILTROS ---
        HBox caixaFiltro = new HBox(10);
        caixaFiltro.setAlignment(Pos.CENTER);
        Label lblFiltro = new Label("Filtrar por Status:");
        
        cbFiltro = new ComboBox<>();
        cbFiltro.getItems().addAll(
            "TODOS", 
            "AGUARDANDO_CONFIRMACAO", 
            "CONFIRMADO", 
            "EM_PREPARO", 
            "SAIU_PARA_ENTREGA", 
            "ENTREGUE", 
            "CANCELADO"
        );
        cbFiltro.setValue("TODOS"); // Começa a mostrar tudo por padrão
        caixaFiltro.getChildren().addAll(lblFiltro, cbFiltro);
        
        listaPedidos = new ListView<>();
        
        // --- 2. O NOSSO RESUMO FINANCEIRO ---
        lblResumo = new Label();
        lblResumo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2E7D32;"); // Verde escuro para lembrar dinheiro!
        
        // Carrega os dados pela primeira vez ao abrir o ecrã
        atualizarListaEResumo();
        
        // Sempre que o gerente mudar a opção na caixa de filtro, o ecrã atualiza!
        cbFiltro.setOnAction(e -> atualizarListaEResumo());

        // --- OS NOSSOS BOTÕES ---
        Button btnVerDetalhes = new Button("Ver Detalhes do Pedido");
        btnVerDetalhes.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnAvancarStatus = new Button("Avançar Status");
        btnAvancarStatus.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnSair = new Button("Sair");
        btnSair.setStyle("-fx-text-fill: red;");
        
        btnVerDetalhes.setOnAction(e -> {
            Pedido pedidoSelecionado = listaPedidos.getSelectionModel().getSelectedItem();
            if (pedidoSelecionado != null) {
                StringBuilder talao = new StringBuilder();
                talao.append("Cliente: ").append(pedidoSelecionado.getCliente().getNome()).append("\n");
                talao.append("Endereço: ").append(pedidoSelecionado.getCliente().getEndereco()).append("\n\n");
                talao.append("--- ITENS A PREPARAR ---\n");
                for (ItemCardapio item : pedidoSelecionado.getPedidoCliente()) {
                    talao.append("• ").append(item.getNome()).append(" (R$ ").append(item.getPreco()).append(")\n");
                }
                talao.append("\nTOTAL DO PEDIDO: R$ ").append(pedidoSelecionado.getValorTotal());

                Alert alertaDetalhes = new Alert(Alert.AlertType.INFORMATION);
                alertaDetalhes.setTitle("Detalhes da Comanda");
                alertaDetalhes.setHeaderText("Pedido #" + pedidoSelecionado.getId());
                alertaDetalhes.setContentText(talao.toString());
                alertaDetalhes.showAndWait();
            } else {
                Alert aviso = new Alert(Alert.AlertType.WARNING);
                aviso.setContentText("Seleciona um pedido na lista para ver os detalhes.");
                aviso.showAndWait();
            }
        });

        btnAvancarStatus.setOnAction(e -> {
            Pedido pedidoSelecionado = listaPedidos.getSelectionModel().getSelectedItem();
            
            if (pedidoSelecionado != null) {
                try {
                    pedidoSelecionado.avancarStatus(); 
                    pedidoController.atualizarStatusPedido(pedidoSelecionado);
                    
                    // Atualiza a lista e o dinheiro depois de avançar!
                    atualizarListaEResumo(); 
                    
                    Alert aviso = new Alert(Alert.AlertType.INFORMATION);
                    aviso.setTitle("Status Atualizado");
                    aviso.setHeaderText(null);
                    aviso.setContentText("O pedido avançou para: " + pedidoSelecionado.getStatusPedido());
                    aviso.showAndWait();
                    
                } catch (br.edu.ifpb.ads.foodjava.exceptions.StatusInvalidoException ex) {
                    Alert erro = new Alert(Alert.AlertType.WARNING);
                    erro.setTitle("Aviso");
                    erro.setContentText(ex.getMessage());
                    erro.showAndWait();
                }
            } else {
                Alert aviso = new Alert(Alert.AlertType.WARNING);
                aviso.setContentText("Por favor, seleciona um pedido da lista primeiro.");
                aviso.showAndWait();
            }
        });
        
        Button btnGerirCardapio = new Button("Gerir Cardápio");
        btnGerirCardapio.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white; -fx-font-weight: bold;");
        
        btnGerirCardapio.setOnAction(e -> {
            try {
                GestaoCardapioApp telaCardapio = new GestaoCardapioApp();
                telaCardapio.start(new Stage());
                palcoGerente.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        
        btnSair.setOnAction(e -> {
            try {
                MainApp telaLogin = new MainApp();
                telaLogin.start(new Stage());
                palcoGerente.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        
        HBox caixaBotoes = new HBox(15);
        caixaBotoes.setAlignment(Pos.CENTER);
        caixaBotoes.getChildren().addAll(btnVerDetalhes, btnAvancarStatus,btnGerirCardapio, btnSair);
        
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        
        // Repara como a caixaFiltro e a lblResumo entraram no ecrã aqui:
        layout.getChildren().addAll(lblTitulo, caixaFiltro, listaPedidos, lblResumo, caixaBotoes);
        
        Scene cena = new Scene(layout, 700, 550); // Aumentei um pouco a altura para caber tudo bem
        palcoGerente.setTitle("FoodJava - Painel do Gerente");
        palcoGerente.setScene(cena);
        palcoGerente.show();
    }
    
    // --- O MÉTODO MÁGICO QUE FILTRA E SOMA O DINHEIRO ---
    private void atualizarListaEResumo() {
        String filtroAtual = cbFiltro.getValue();
        List<Pedido> todosPedidos = pedidoController.getPedidos();
        List<Pedido> pedidosFiltrados = new ArrayList<>();
        
        double faturamento = 0.0;
        int quantidade = 0;
        
        for (Pedido p : todosPedidos) {
            // A Lógica do Filtro
            if (filtroAtual.equals("TODOS") || p.getStatusPedido().name().equals(filtroAtual)) {
                pedidosFiltrados.add(p);
                
                // Somamos o dinheiro apenas dos que não foram cancelados
                if (p.getStatusPedido() != StatusPedido.CANCELADO) {
                    faturamento += p.getValorTotal();
                }
                quantidade++;
            }
        }
        
        // Atualiza a tela
        listaPedidos.getItems().setAll(pedidosFiltrados);
        lblResumo.setText(String.format("Resumo -> Pedidos no Filtro: %d | Faturamento Válido: R$ %.2f", quantidade, faturamento));
    }
}