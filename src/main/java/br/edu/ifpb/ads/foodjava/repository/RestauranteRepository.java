package br.edu.ifpb.ads.foodjava.repository;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import br.edu.ifpb.ads.foodjava.model.Restaurante;

public class RestauranteRepository {

    public static final String CAMINHO_ARQUIVO = "dados/restaurante.json";
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // --- O NOSSO RADAR ---
    // Devolve true se o ficheiro existe, false se for a primeira vez a abrir o programa
    public boolean isConfigurado() {
        File arquivo = new File(CAMINHO_ARQUIVO);
        return arquivo.exists();
    }

    public void salvar(Restaurante restaurante) {
        File arquivo = new File(CAMINHO_ARQUIVO);
        
        if (arquivo.getParentFile() != null && !arquivo.getParentFile().exists()) {
            arquivo.getParentFile().mkdirs(); 
        }
        
        try (FileWriter escritorArquivo = new FileWriter(arquivo)) {
            gson.toJson(restaurante, escritorArquivo);
        } catch (IOException e) {
            System.out.println("Erro ao guardar dados do restaurante: " + e.getMessage());
        }
    }

    public Restaurante carregar() {
        if (!isConfigurado()) {
            return null; // Se não existe, não há nada para carregar
        }
        
        try (FileReader leitorArquivo = new FileReader(CAMINHO_ARQUIVO)) {
            return gson.fromJson(leitorArquivo, Restaurante.class);
        } catch (Exception e) {
            System.out.println("Erro ao ler o restaurante: " + e.getMessage());
            return null;
        }
    }
}