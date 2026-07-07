package br.edu.ifpb.ads.foodjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import br.edu.ifpb.ads.foodjava.controller.PedidoController;
import br.edu.ifpb.ads.foodjava.model.Cliente;
import br.edu.ifpb.ads.foodjava.model.ItemCardapio;
import br.edu.ifpb.ads.foodjava.model.Pedido;

import java.util.ArrayList;
import java.util.List;

public class HistoricoClienteApp extends Application {

    private Cliente clienteLogado;

    public HistoricoClienteApp(Cliente cliente) {
        this.clienteLogado = cliente;
    }

    @Override
    public void start(Stage palcoHistorico) {
        
        Label lblTitulo = new Label("Os Meus Pedidos");
        lblTitulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        
        PedidoController pedidoController = new PedidoController();
        
        List<Pedido> pedidosDoCliente = new ArrayList<>();
        for (Pedido p : pedidoController.getPedidos()) {
            if (p.getCliente() != null && p.getCliente().getEmail().equals(clienteLogado.getEmail())) {
                pedidosDoCliente.add(p);
            }
        }
        
        ListView<Pedido> listaPedidos = new ListView<>();
        listaPedidos.getItems().addAll(pedidosDoCliente);
        
        Button btnVerDetalhes = new Button("Ver Detalhes");
        btnVerDetalhes.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnCancelar = new Button("Cancelar Pedido");
        btnCancelar.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnVoltar = new Button("Voltar ao Cardápio");
        
        // --- AÇÃO: VER DETALHES ---
        btnVerDetalhes.setOnAction(e -> {
            Pedido pedidoSelecionado = listaPedidos.getSelectionModel().getSelectedItem();
            if (pedidoSelecionado != null) {
                StringBuilder detalhes = new StringBuilder();
                detalhes.append("Data da Compra: ").append(pedidoSelecionado.getDataHora().toLocalDate()).append("\n\n");
                detalhes.append("--- ITENS DO PEDIDO ---\n");
                for (ItemCardapio item : pedidoSelecionado.getPedidoCliente()) {
                    detalhes.append("• ").append(item.getNome()).append(" (R$ ").append(item.getPreco()).append(")\n");
                }
                detalhes.append("\nTOTAL PAGO: R$ ").append(pedidoSelecionado.getValorTotal());

                Alert alertaDetalhes = new Alert(Alert.AlertType.INFORMATION);
                alertaDetalhes.setTitle("O Meu Recibo");
                alertaDetalhes.setHeaderText("Pedido #" + pedidoSelecionado.getId());
                alertaDetalhes.setContentText(detalhes.toString());
                alertaDetalhes.showAndWait();
            } else {
                Alert aviso = new Alert(Alert.AlertType.WARNING);
                aviso.setContentText("Seleciona um pedido na lista para ver o recibo.");
                aviso.showAndWait();
            }
        });

        // --- AÇÃO: CANCELAR ---
        btnCancelar.setOnAction(e -> {
            Pedido pedidoSelecionado = listaPedidos.getSelectionModel().getSelectedItem();
            
            if (pedidoSelecionado != null) {
                try {
                    pedidoSelecionado.cancelarPedido(); 
                    pedidoController.atualizarStatusPedido(pedidoSelecionado); 
                    listaPedidos.refresh(); 
                    
                    Alert aviso = new Alert(Alert.AlertType.INFORMATION);
                    aviso.setTitle("Sucesso");
                    aviso.setContentText("Pedido cancelado com sucesso!");
                    aviso.showAndWait();
                    
                } catch (br.edu.ifpb.ads.foodjava.exceptions.CancelamentoNaoPermitidoException ex) {
                    Alert erro = new Alert(Alert.AlertType.ERROR);
                    erro.setTitle("Cancelamento Bloqueado");
                    erro.setContentText(ex.getMessage());
                    erro.showAndWait();
                }
            } else {
                Alert aviso = new Alert(Alert.AlertType.WARNING);
                aviso.setContentText("Seleciona um pedido na lista para cancelar.");
                aviso.showAndWait();
            }
        });
        
        btnVoltar.setOnAction(e -> {
            try {
                CardapioApp telaCardapio = new CardapioApp(clienteLogado);
                telaCardapio.start(new Stage());
                palcoHistorico.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        
        HBox caixaBotoes = new HBox(15);
        caixaBotoes.setAlignment(Pos.CENTER);
        caixaBotoes.getChildren().addAll(btnVoltar, btnVerDetalhes, btnCancelar);
        
        VBox layout = new VBox(15);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(lblTitulo, listaPedidos, caixaBotoes);
        
        Scene cena = new Scene(layout, 550, 400);
        palcoHistorico.setTitle("FoodJava - Histórico");
        palcoHistorico.setScene(cena);
        palcoHistorico.show();
    }
}