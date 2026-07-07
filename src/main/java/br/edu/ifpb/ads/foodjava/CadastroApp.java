package br.edu.ifpb.ads.foodjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CadastroApp extends Application {
    
    @Override
    public void start(Stage palcoCadastro) {
        
        // 1. CRIANDO OS ATORES
        Label lblTitulo = new Label("Novo Cliente - Cadastro");
        lblTitulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        
        Label lblNome = new Label("Nome Completo:");
        TextField campoNome = new TextField();
        
        Label lblCpf = new Label("CPF (Apenas números):");
        TextField campoCpf = new TextField();
        
        Label lblEndereco = new Label("Endereço de Entrega:");
        TextField campoEndereco = new TextField();
        
        Label lblEmail = new Label("E-mail:");
        TextField campoEmail = new TextField();
        
        Label lblSenha = new Label("Senha:");
        PasswordField campoSenha = new PasswordField();
        
        Button btnRegistrar = new Button("Registrar Conta");
        Label lblMensagem = new Label(); 
        
        // 2. PREPARANDO O CHÃO
        VBox layoutVertical = new VBox(10); 
        layoutVertical.setAlignment(Pos.CENTER);
        layoutVertical.setPadding(new Insets(30)); 
        
        layoutVertical.getChildren().addAll(
            lblTitulo, 
            lblNome, campoNome, 
            lblCpf, campoCpf, 
            lblEndereco, campoEndereco,
            lblEmail, campoEmail, 
            lblSenha, campoSenha, 
            btnRegistrar, lblMensagem
        );
        
        // 3. ABRINDO AS CORTINAS
        Scene cena = new Scene(layoutVertical, 400, 550); 
        palcoCadastro.setTitle("FoodJava - Cadastro");
        palcoCadastro.setScene(cena);
        
        // CORREÇÃO AQUI: Tira o foco do campo Nome
        javafx.application.Platform.runLater(() -> layoutVertical.requestFocus());
        palcoCadastro.show();

        // --- INTEGRAÇÃO COM O CONTROLLER ---
        br.edu.ifpb.ads.foodjava.controller.UsuarioController usuarioController = new br.edu.ifpb.ads.foodjava.controller.UsuarioController();
        
        btnRegistrar.setOnAction(evento -> {
            try {
                String nome = campoNome.getText();
                String cpf = campoCpf.getText();
                String email = campoEmail.getText();
                String senha = campoSenha.getText();
                String endereco = campoEndereco.getText(); 
                
                br.edu.ifpb.ads.foodjava.model.Cliente novoCliente = new br.edu.ifpb.ads.foodjava.model.Cliente(nome, email, cpf, senha, endereco);
                
                usuarioController.cadastrarUsuario(novoCliente);
                
                // Limpa os campos
                campoNome.clear(); campoCpf.clear(); campoEmail.clear();
                campoSenha.clear(); campoEndereco.clear();
                lblMensagem.setText(""); 
                
                Alert avisoSucesso = new Alert(Alert.AlertType.INFORMATION);
                avisoSucesso.setTitle("Cadastro Concluído");
                avisoSucesso.setHeaderText(null); 
                avisoSucesso.setContentText("Conta criada com sucesso! Clica em OK para fazer o Login.");
                avisoSucesso.showAndWait();
                
                MainApp telaLogin = new MainApp();
                telaLogin.start(new Stage()); 
                palcoCadastro.close(); 
                
            } 
            // --- O NOSSO NOVO ESCUDO DE EXCEÇÕES ---
            // Repara como agora apanhamos a SenhaInvalidaException e a UsuarioDuplicadoException!
            catch (br.edu.ifpb.ads.foodjava.exceptions.SenhaInvalidaException | 
                    br.edu.ifpb.ads.foodjava.exceptions.UsuarioDuplicadoException | 
                    br.edu.ifpb.ads.foodjava.exceptions.DocumentoInvalidoException | // <- ADICIONÁMOS ESTA!
                    br.edu.ifpb.ads.foodjava.exceptions.RegraNegocioException e) {
                
                lblMensagem.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                lblMensagem.setText(e.getMessage()); // Mostra a mensagem no ecrã!
                
            } catch (Exception e) {
                e.printStackTrace();
                lblMensagem.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                lblMensagem.setText("Erro ao registar: Verifica os dados digitados.");
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}