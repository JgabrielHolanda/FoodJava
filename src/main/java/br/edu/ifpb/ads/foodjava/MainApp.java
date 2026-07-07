package br.edu.ifpb.ads.foodjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage palcoPrincipal) {
        
        // --- O RADAR DA PRIMEIRA EXECUÇÃO ---
        br.edu.ifpb.ads.foodjava.repository.RestauranteRepository radar = new br.edu.ifpb.ads.foodjava.repository.RestauranteRepository();
        
        if (!radar.isConfigurado()) {
            System.out.println("Primeira execução detetada! A abrir a tela de configuração...");
            ConfiguracaoRestauranteApp telaConfig = new ConfiguracaoRestauranteApp();
            telaConfig.start(palcoPrincipal);
            return; 
        }

        // 1. CRIAR OS ATORES
        Label lblTitulo = new Label("FoodJava - Login");
        lblTitulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;"); 
        
        Label lblEmail = new Label("E-mail do Utilizador:");
        TextField campoEmail = new TextField();
        campoEmail.setPromptText("exemplo@email.com"); 
        
        Label lblSenha = new Label("Senha:");
        PasswordField campoSenha = new PasswordField();
        campoSenha.setPromptText("Digita a tua senha");
        
        Button btnEntrar = new Button("Entrar no Sistema");
        Label lblMensagemErro = new Label();
        lblMensagemErro.setStyle("-fx-text-fill: red;"); 
        
        Button btnIrParaCadastro = new Button("Não tem conta? Registre-se aqui");
        btnIrParaCadastro.setStyle("-fx-background-color: transparent; -fx-text-fill: blue; -fx-underline: true; -fx-cursor: hand;");
        
        br.edu.ifpb.ads.foodjava.controller.UsuarioController usuarioController = new br.edu.ifpb.ads.foodjava.controller.UsuarioController();
        
        // --- A AÇÃO DO BOTÃO DE ENTRAR ---
        btnEntrar.setOnAction(evento -> {
            String emailDigitado = campoEmail.getText();
            String senhaDigitada = campoSenha.getText();
            
            boolean loginCorreto = usuarioController.fazerLogin(emailDigitado, senhaDigitada);
            
            if (loginCorreto) {
                try {
                    br.edu.ifpb.ads.foodjava.model.Usuario usuarioLogado = usuarioController.getUsuarioLogado();
                    
                    // --- A MÁGICA DO POLIMORFISMO (O PORTEIRO) ---
                    if (usuarioLogado instanceof br.edu.ifpb.ads.foodjava.model.Gerente) {
                        System.out.println("O Chefe chegou! A abrir o Painel do Gerente...");
                        PainelGerenteApp painelGerente = new PainelGerenteApp();
                        painelGerente.start(new Stage());
                        
                    } else if (usuarioLogado instanceof br.edu.ifpb.ads.foodjava.model.Cliente) {
                        System.out.println("Cliente na área! A abrir o Cardápio...");
                        br.edu.ifpb.ads.foodjava.model.Cliente clienteLogado = (br.edu.ifpb.ads.foodjava.model.Cliente) usuarioLogado;
                        CardapioApp telaCardapio = new CardapioApp(clienteLogado);
                        telaCardapio.start(new Stage());
                    }
                    
                    palcoPrincipal.close(); 
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    System.out.println("Erro ao abrir a tela: " + e.getMessage());
                }
                
            } else {
                lblMensagemErro.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                lblMensagemErro.setText("Erro: E-mail ou senha incorretos.");
            }
        }); // <- ERA ESTA A CHAVETA QUE FALTAVA NO TEU CÓDIGO!
        
        btnIrParaCadastro.setOnAction(evento -> {
            try {
                CadastroApp telaCadastro = new CadastroApp();
                telaCadastro.start(new Stage()); 
                palcoPrincipal.close(); 
            } catch (Exception e) {
                System.out.println("Erro ao trocar de ecrã: " + e.getMessage());
            }
        });
        
        // --- MONTAR O ECRÃ ---
        VBox layoutVertical = new VBox(15);
        layoutVertical.setAlignment(Pos.CENTER);
        layoutVertical.setPadding(new Insets(40));
        
        layoutVertical.getChildren().addAll(
            lblTitulo, lblEmail, campoEmail, lblSenha, campoSenha, 
            btnEntrar, lblMensagemErro, btnIrParaCadastro 
        );

        Scene cena = new Scene(layoutVertical, 400, 450); 
        palcoPrincipal.setTitle("FoodJava");
        palcoPrincipal.setScene(cena);
        
        javafx.application.Platform.runLater(() -> layoutVertical.requestFocus());
        palcoPrincipal.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}