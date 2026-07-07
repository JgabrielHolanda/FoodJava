package br.edu.ifpb.ads.foodjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import br.edu.ifpb.ads.foodjava.controller.CardapioController;
import br.edu.ifpb.ads.foodjava.controller.PedidoController;
import br.edu.ifpb.ads.foodjava.model.Cliente;
import br.edu.ifpb.ads.foodjava.model.ItemCardapio;
import br.edu.ifpb.ads.foodjava.model.Pedido;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CardapioApp extends Application {

    private Cliente clienteLogado;
    private CardapioController cardapioController = new CardapioController();
    private List<ItemCardapio> carrinho = new ArrayList<>();
    
    private ListView<ItemCardapio> listaCardapio = new ListView<>();
    private Button btnFinalizar = new Button("Finalizar Pedido (0)");

    public CardapioApp(Cliente cliente) {
        this.clienteLogado = cliente;
    }

    @Override
    public void start(Stage palcoCardapio) {
        
        Label lblTitulo = new Label("Menu de Refeições");
        lblTitulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label lblBemVindo = new Label("Olá, " + clienteLogado.getNome() + "! Escolha o seu prato:");
        lblBemVindo.setStyle("-fx-font-size: 14px; -fx-text-fill: #555555;");

        // --- LINHA 50 CORRIGIDA: getCardapio() ---
        listaCardapio.getItems().addAll(cardapioController.getCardapio());

        // --- VITRINE ESTILIZADA PARA FOTOS 600x400 ---
        listaCardapio.setCellFactory(param -> new ListCell<ItemCardapio>() {
            private ImageView imageView = new ImageView();
            private Label lblNome = new Label();
            private Label lblDesc = new Label();
            private Label lblPreco = new Label();
            private VBox vboxTexto = new VBox(5, lblNome, lblDesc, lblPreco);
            private HBox hboxPrincipal = new HBox(15, imageView, vboxTexto);

            {
                lblNome.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
                lblDesc.setStyle("-fx-text-fill: #666666; -fx-font-size: 12px;");
                lblPreco.setStyle("-fx-font-weight: bold; -fx-text-fill: #2E7D32; -fx-font-size: 14px;");
                hboxPrincipal.setAlignment(Pos.CENTER_LEFT);
                hboxPrincipal.setPadding(new Insets(5));
                
                // Moldura retangular fixa proporcional às fotos de 600x400
                imageView.setFitWidth(120);
                imageView.setFitHeight(80);
                imageView.setPreserveRatio(true); 
            }

            @Override
            protected void updateItem(ItemCardapio item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    lblNome.setText(item.getNome());
                    lblDesc.setText(item.getDescricao());
                    lblPreco.setText(String.format("R$ %.2f", item.getPreco()));
                    
                    String caminhoFoto = item.getImagemPath();
                    
                    if (caminhoFoto != null && !caminhoFoto.trim().isEmpty()) {
                        try {
                            if (!caminhoFoto.startsWith("http") && !caminhoFoto.startsWith("file:")) {
                                File ficheiroFoto = new File(caminhoFoto);
                                if (ficheiroFoto.exists()) {
                                    caminhoFoto = ficheiroFoto.toURI().toString();
                                    Image foto = new Image(caminhoFoto, 120, 80, true, true);
                                    imageView.setImage(foto);
                                } else {
                                    imageView.setImage(null); 
                                }
                            } else {
                                Image foto = new Image(caminhoFoto, 120, 80, true, true);
                                imageView.setImage(foto);
                            }
                        } catch (Exception ex) {
                            imageView.setImage(null); 
                        }
                    } else {
                        imageView.setImage(null);
                    }
                    
                    setGraphic(hboxPrincipal);
                }
            }
        });

        // --- BOTÕES ---
        Button btnAdicionarAoCarrinho = new Button("Adicionar ao Pedido");
        btnAdicionarAoCarrinho.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;");
        
        btnFinalizar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnHistorico = new Button("Ver Meus Pedidos");
        btnHistorico.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white; -fx-font-weight: bold;");
        
        Button btnSair = new Button("Sair");
        btnSair.setStyle("-fx-text-fill: red;");

        // --- AÇÃO: ADICIONAR COMIDA AO CARRINHO ---
        btnAdicionarAoCarrinho.setOnAction(e -> {
            ItemCardapio itemSelecionado = listaCardapio.getSelectionModel().getSelectedItem();
            if (itemSelecionado != null) {
                carrinho.add(itemSelecionado);
                btnFinalizar.setText("Finalizar Pedido (" + carrinho.size() + ")");
            } else {
                Alert aviso = new Alert(Alert.AlertType.WARNING);
                aviso.setContentText("Selecione um prato da lista para adicionar.");
                aviso.showAndWait();
            }
        });

        // --- AÇÃO: HISTÓRICO DE PEDIDOS ---
        btnHistorico.setOnAction(e -> {
            try {
                HistoricoClienteApp telaHistorico = new HistoricoClienteApp(this.clienteLogado);
                telaHistorico.start(new Stage());
                palcoCardapio.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // --- AÇÃO: FINALIZAR PEDIDO (COM VALIDAÇÃO DE CARRINHO) ---
        btnFinalizar.setOnAction(e -> {
            try {
                // TRAVA DE SEGURANÇA: Carrinho Vazio!
                if (carrinho.isEmpty()) {
                    throw new br.edu.ifpb.ads.foodjava.exceptions.CarrinhoVazioException(
                        "Erro: O seu carrinho está vazio! Adicione pelo menos um prato antes de finalizar."
                    );
                }

                // 1. Montamos o Pedido Oficial
                Pedido novoPedido = new Pedido();
                novoPedido.setPedidoCliente(new ArrayList<>(carrinho)); 
                novoPedido.setCliente(this.clienteLogado); 
                novoPedido.setDataHora(LocalDateTime.now()); 
                novoPedido.calcularTotal(); 

                // 2. Registramos o pedido no JSON via Controller
                PedidoController pedidoController = new PedidoController();
                pedidoController.registrarNovoPedido(novoPedido);

                // 3. Sucesso e Limpeza
                Alert aviso = new Alert(Alert.AlertType.INFORMATION);
                aviso.setTitle("Sucesso!");
                aviso.setHeaderText("Pedido enviado para a cozinha!");
                aviso.setContentText("Acompanhe o status na tela de 'Ver Meus Pedidos'.");
                aviso.showAndWait();

                carrinho.clear();
                btnFinalizar.setText("Finalizar Pedido (0)");

            } catch (br.edu.ifpb.ads.foodjava.exceptions.CarrinhoVazioException ex) {
                Alert erro = new Alert(Alert.AlertType.WARNING);
                erro.setTitle("Carrinho Vazio");
                erro.setContentText(ex.getMessage());
                erro.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // --- BOTÃO DE SAÍDA ---
        btnSair.setOnAction(e -> {
            try {
                MainApp login = new MainApp();
                login.start(new Stage());
                palcoCardapio.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        HBox caixaBotoes = new HBox(10, btnAdicionarAoCarrinho, btnFinalizar, btnHistorico, btnSair);
        caixaBotoes.setAlignment(Pos.CENTER);

        VBox layout = new VBox(15, lblTitulo, lblBemVindo, listaCardapio, caixaBotoes);
        layout.setPadding(new Insets(25));
        layout.setAlignment(Pos.CENTER);

        Scene cena = new Scene(layout, 750, 500);
        palcoCardapio.setTitle("FoodJava - Cardápio");
        palcoCardapio.setScene(cena);
        palcoCardapio.show();
    }
}