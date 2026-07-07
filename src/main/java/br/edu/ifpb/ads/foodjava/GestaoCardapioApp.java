package br.edu.ifpb.ads.foodjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

import br.edu.ifpb.ads.foodjava.controller.CardapioController;
import br.edu.ifpb.ads.foodjava.model.ItemCardapio;

public class GestaoCardapioApp extends Application {

    private CardapioController cardapioController = new CardapioController();
    private ListView<ItemCardapio> listaItens = new ListView<>();

    @Override
    public void start(Stage palcoGestao) {
        
        Label lblTitulo = new Label("Gestão do Cardápio (CRUD)");
        lblTitulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        // Puxa as comidas que já existem no JSON
        listaItens.getItems().addAll(cardapioController.getCardapio());

        // --- 1. FORMULÁRIO PARA ADICIONAR COMIDA ---
        TextField campoNome = new TextField(); campoNome.setPromptText("Nome do Prato");
        TextField campoDescricao = new TextField(); campoDescricao.setPromptText("Descrição");
        TextField campoPreco = new TextField(); campoPreco.setPromptText("Preço (ex: 25.50)");
        
        ComboBox<ItemCardapio.Categoria> cbCategoria = new ComboBox<>();
        cbCategoria.getItems().addAll(ItemCardapio.Categoria.values());
        cbCategoria.setValue(ItemCardapio.Categoria.PRATO_PRINCIPAL);

        // --- O BOTÃO DA FOTO COM TRAVA DE SEGURANÇA (600x400) ---
        Button btnSelecionarImagem = new Button("Escolher Foto");
        Label lblCaminhoImagem = new Label("Sem foto");
        final String[] caminhoDaImagem = {""}; 
        
        Label lblAvisoTamanho = new Label("* Obrigatório: Foto exata de 600x400 pixels");
        lblAvisoTamanho.setStyle("-fx-text-fill: #d32f2f; -fx-font-size: 11px;");

        btnSelecionarImagem.setOnAction(e -> {
            FileChooser seletorImagem = new FileChooser();
            seletorImagem.setTitle("Selecione a Foto do Prato (Exatamente 600x400)");
            // Filtra para só aceitar imagens no ecrã do Windows!
            seletorImagem.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
            
            File arquivoFoto = seletorImagem.showOpenDialog(palcoGestao);
            
            if (arquivoFoto != null) {
                // O sistema lê a imagem escondido para tirar as medidas
                javafx.scene.image.Image imgTeste = new javafx.scene.image.Image(arquivoFoto.toURI().toString());
                
                // A Barreira de Segurança
                if (imgTeste.getWidth() != 600 || imgTeste.getHeight() != 400) {
                    
                    mostrarAlerta(Alert.AlertType.WARNING, "Tamanho Inválido", 
                        "A foto que escolheste tem " + (int)imgTeste.getWidth() + "x" + (int)imgTeste.getHeight() + " pixels.\n\n" +
                        "O sistema só aceita imagens com EXATAMENTE 600x400 pixels para manter o padrão visual do cardápio. Cancela ou corta a imagem e tenta novamente.");
                    
                    // Rejeita e reseta o texto
                    caminhoDaImagem[0] = "";
                    lblCaminhoImagem.setText("Foto rejeitada");
                    lblCaminhoImagem.setStyle("-fx-text-fill: red;");
                    
                } else {
                    // Passou no teste! Guarda a foto.
                    caminhoDaImagem[0] = arquivoFoto.toURI().toString();
                    lblCaminhoImagem.setText(arquivoFoto.getName());
                    lblCaminhoImagem.setStyle("-fx-text-fill: green;");
                }
            }
        });

        Button btnAdicionar = new Button("Adicionar Novo");
        btnAdicionar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;");

        btnAdicionar.setOnAction(e -> {
            try {
                ItemCardapio novoItem = new ItemCardapio();
                novoItem.setNome(campoNome.getText());
                novoItem.setDescricao(campoDescricao.getText());
                novoItem.setPreco(Double.parseDouble(campoPreco.getText())); 
                novoItem.setCategoria(cbCategoria.getValue());
                novoItem.setDisponivel(true);
                novoItem.setImagemPath(caminhoDaImagem[0]);

                cardapioController.adicionarItem(novoItem);
                atualizarLista();
                
                // Limpa os campos após salvar
                campoNome.clear(); campoDescricao.clear(); campoPreco.clear();
                lblCaminhoImagem.setText("Sem foto");
                lblCaminhoImagem.setStyle("-fx-text-fill: black;");
                caminhoDaImagem[0] = "";
                
            } catch (NumberFormatException ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Erro de Preço", "Digita o preço usando um ponto (ex: 15.90)!");
            } catch (Exception ex) {
                mostrarAlerta(Alert.AlertType.ERROR, "Erro", ex.getMessage());
            }
        });

        // --- CAIXAS DE ORGANIZAÇÃO (LAYOUT) ---
        HBox formLayout = new HBox(10, campoNome, campoDescricao, campoPreco, cbCategoria);
        formLayout.setAlignment(Pos.CENTER);
        
        HBox formImagem = new HBox(10, btnSelecionarImagem, lblCaminhoImagem, btnAdicionar);
        formImagem.setAlignment(Pos.CENTER);
        
        VBox caixaImagemEAviso = new VBox(5, formImagem, lblAvisoTamanho);
        caixaImagemEAviso.setAlignment(Pos.CENTER);

        // --- 2. BOTÕES DE AÇÃO ---
        Button btnRemover = new Button("Remover Selecionado");
        btnRemover.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");
        
        btnRemover.setOnAction(e -> {
            ItemCardapio selecionado = listaItens.getSelectionModel().getSelectedItem();
            if (selecionado != null) {
                try {
                    cardapioController.removerItem(selecionado);
                    atualizarLista();
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Prato removido do cardápio!");
                } catch (br.edu.ifpb.ads.foodjava.exceptions.ItemVinculadoException ex) {
                    mostrarAlerta(Alert.AlertType.WARNING, "Ação Bloqueada", ex.getMessage());
                }
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleciona um prato na lista para o remover.");
            }
        });

        Button btnImportar = new Button("Importar Cardápio (JSON)");
        btnImportar.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;");
        
        btnImportar.setOnAction(e -> {
            FileChooser seletorArquivo = new FileChooser();
            seletorArquivo.setTitle("Selecionar Ficheiro JSON");
            seletorArquivo.getExtensionFilters().add(new FileChooser.ExtensionFilter("Ficheiros JSON", "*.json"));
            File arquivoEscolhido = seletorArquivo.showOpenDialog(palcoGestao);
            
            if (arquivoEscolhido != null) {
                try {
                    cardapioController.importarJsonExterno(arquivoEscolhido);
                    atualizarLista();
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Cardápio atualizado com novos pratos!");
                } catch (br.edu.ifpb.ads.foodjava.exceptions.ArquivoImportacaoException ex) {
                    mostrarAlerta(Alert.AlertType.ERROR, "Erro na Importação", ex.getMessage());
                }
            }
        });

        Button btnVoltar = new Button("Voltar");
        btnVoltar.setOnAction(e -> {
            try {
                PainelGerenteApp painel = new PainelGerenteApp();
                painel.start(new Stage());
                palcoGestao.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        HBox botoesLayout = new HBox(15, btnRemover, btnImportar, btnVoltar);
        botoesLayout.setAlignment(Pos.CENTER);

        VBox layoutPrincipal = new VBox(20, lblTitulo, formLayout, caixaImagemEAviso, listaItens, botoesLayout);
        layoutPrincipal.setPadding(new Insets(30));
        layoutPrincipal.setAlignment(Pos.CENTER);

        Scene cena = new Scene(layoutPrincipal, 850, 550);
        palcoGestao.setTitle("FoodJava - Gestão de Cardápio");
        palcoGestao.setScene(cena);
        
        javafx.application.Platform.runLater(() -> layoutPrincipal.requestFocus());
        palcoGestao.show();
    }

    private void atualizarLista() {
        listaItens.getItems().clear();
        listaItens.getItems().addAll(cardapioController.getCardapio());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}