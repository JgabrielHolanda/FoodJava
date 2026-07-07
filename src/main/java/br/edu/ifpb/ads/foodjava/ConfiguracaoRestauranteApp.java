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

import br.edu.ifpb.ads.foodjava.model.Restaurante;
import br.edu.ifpb.ads.foodjava.model.Gerente;
import br.edu.ifpb.ads.foodjava.repository.RestauranteRepository;
import br.edu.ifpb.ads.foodjava.controller.UsuarioController;

public class ConfiguracaoRestauranteApp extends Application {

    @Override
    public void start(Stage palcoConfig) {
        
        Label lblTitulo = new Label("Configuração Inicial do Restaurante");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        TextField campoNome = new TextField();
        campoNome.setPromptText("Nome Fantasia (ex: Pizzaria do Mario)");
        
        TextField campoCnpj = new TextField();
        campoCnpj.setPromptText("CNPJ (Apenas números)");
        
        TextField campoEndereco = new TextField();
        campoEndereco.setPromptText("Endereço Completo");
        
        TextField campoTelefone = new TextField();
        campoTelefone.setPromptText("Telefone de Contacto");
        
        TextField campoCategoria = new TextField();
        campoCategoria.setPromptText("Categoria Culinária");

        Label lblGerente = new Label("Dados de Acesso do Gerente");
        lblGerente.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 15 0 0 0;");

        TextField campoEmailGerente = new TextField();
        campoEmailGerente.setPromptText("E-mail do Gerente");
        
        PasswordField campoSenhaGerente = new PasswordField();
        campoSenhaGerente.setPromptText("Senha de Acesso");

        Button btnSalvar = new Button("Concluir Configuração");
        
        btnSalvar.setOnAction(e -> {
            try {
                // 1. VALIDAÇÃO DE CNPJ PRIMEIRO (Se falhar, nem tenta o resto)
                if (!br.edu.ifpb.ads.foodjava.util.ValidadorDocumento.isCNPJ(campoCnpj.getText())) {
                    throw new br.edu.ifpb.ads.foodjava.exceptions.DocumentoInvalidoException("Erro: O CNPJ inserido não é verdadeiro!");
                }

                // 2. TENTAR CRIAR O GERENTE PRIMEIRO!
                // Se ele falhar na senha fraca, atira exceção e o Restaurante não é guardado!
                Gerente gerente = new Gerente();
                gerente.setNome("Gerente " + campoNome.getText());
                gerente.setEmail(campoEmailGerente.getText());
                gerente.setSenha(campoSenhaGerente.getText());
                gerente.setTelefone(campoTelefone.getText());
                
                UsuarioController usuarioController = new UsuarioController();
                usuarioController.cadastrarUsuario(gerente);

                // 3. AGORA SIM! Se chegou até aqui, é porque a senha e os dados estão 100% OK.
                // Guardamos o Restaurante em segurança!
                Restaurante restaurante = new Restaurante(
                    campoNome.getText(), 
                    campoCnpj.getText(), 
                    campoEndereco.getText(), 
                    campoTelefone.getText(), 
                    campoCategoria.getText()
                );
                RestauranteRepository restauranteRepo = new RestauranteRepository();
                restauranteRepo.salvar(restaurante);

                // 4. Sucesso e redirecionamento
                Alert aviso = new Alert(Alert.AlertType.INFORMATION);
                aviso.setTitle("Sucesso");
                aviso.setHeaderText("Sistema configurado!");
                aviso.setContentText("Restaurante e Gerente guardados com sucesso. Vamos para o Login.");
                aviso.showAndWait();

                MainApp telaLogin = new MainApp();
                telaLogin.start(new Stage());
                palcoConfig.close();

            } catch (br.edu.ifpb.ads.foodjava.exceptions.DocumentoInvalidoException docEx) {
                Alert erro = new Alert(Alert.AlertType.WARNING);
                erro.setTitle("Documento Inválido");
                erro.setContentText(docEx.getMessage());
                erro.showAndWait();
            } catch (br.edu.ifpb.ads.foodjava.exceptions.SenhaInvalidaException | 
                     br.edu.ifpb.ads.foodjava.exceptions.UsuarioDuplicadoException | 
                     br.edu.ifpb.ads.foodjava.exceptions.RegraNegocioException regraEx) {
                Alert erro = new Alert(Alert.AlertType.WARNING);
                erro.setTitle("Atenção");
                erro.setContentText(regraEx.getMessage());
                erro.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
                Alert erro = new Alert(Alert.AlertType.ERROR);
                erro.setTitle("Erro");
                erro.setContentText("Ocorreu um erro ao configurar o sistema.");
                erro.showAndWait();
            }
        });

        VBox layout = new VBox(12);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));
        layout.getChildren().addAll(
            lblTitulo, 
            campoNome, campoCnpj, campoEndereco, campoTelefone, campoCategoria,
            lblGerente,
            campoEmailGerente, campoSenhaGerente,
            btnSalvar
        );

        Scene cena = new Scene(layout, 450, 500);
        palcoConfig.setTitle("FoodJava - Primeira Execução");
        palcoConfig.setScene(cena);
        
        javafx.application.Platform.runLater(() -> layout.requestFocus());
        palcoConfig.show();
    }
}