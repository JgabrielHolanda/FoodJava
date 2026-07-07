package br.edu.ifpb.ads.foodjava.repository;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import br.edu.ifpb.ads.foodjava.model.ItemCardapio;

public class ItemCardapioRepository implements IRepository<ItemCardapio>{

    public static final String CAMINHO_ARQUIVO = "dados/cardapio.json";
    
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();
    
    @Override
    public void salvar(List<ItemCardapio> cardapio) {
        
        File arquivo = new File(CAMINHO_ARQUIVO);
        if (arquivo.getParentFile() != null && !arquivo.getParentFile().exists()) {
            arquivo.getParentFile().mkdirs(); 
        }
        
        try(FileWriter escritorArquivo = new FileWriter(arquivo)){
            gson.toJson(cardapio, escritorArquivo);
        }
        catch (IOException e) {
            System.out.print("Erro ao tentar guardar ficheiro: " + e.getMessage());
        }
    }
    
    @Override
    public List<ItemCardapio> carregar() {
        File arquivo = new File(CAMINHO_ARQUIVO);
        
        if (!arquivo.exists()) {
            System.out.println("Ficheiro do cardápio não encontrado em: " + arquivo.getAbsolutePath());
            return new ArrayList<>();
        }
        
        try(FileReader leitorArquivo = new FileReader(arquivo)){
            
            // Lemos diretamente a Lista (Array) de itens
            Type tipoDaLista = new TypeToken<ArrayList<ItemCardapio>>(){}.getType();
            List<ItemCardapio> listaLida = gson.fromJson(leitorArquivo, tipoDaLista);
            
            // Retorna a lista, ou uma lista vazia se o ficheiro estiver em branco
            return listaLida != null ? listaLida : new ArrayList<>();
            
        }
        catch (Exception e) {
            System.out.println("Erro ao tentar ler o arquivo: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}