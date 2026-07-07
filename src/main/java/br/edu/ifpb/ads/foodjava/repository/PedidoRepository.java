package br.edu.ifpb.ads.foodjava.repository;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import br.edu.ifpb.ads.foodjava.model.Pedido;

public class PedidoRepository implements IRepository<Pedido>{

    public static final String CAMINHO_ARQUIVO = "dados/pedidos.json";
    
    // O TRUQUE DO ADAPTER: Ensinamos o GSON a lidar com a Data do pedido!
    private Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (data, tipo, contexto) -> new JsonPrimitive(data.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, tipo, contexto) -> LocalDateTime.parse(json.getAsString()))
            .setPrettyPrinting()
            .create();
    
    @Override
    public void salvar(List<Pedido> pedidos) {
        
        File arquivo = new File(CAMINHO_ARQUIVO);
        
        // Garante que a pasta "dados" existe
        if (arquivo.getParentFile() != null && !arquivo.getParentFile().exists()) {
            arquivo.getParentFile().mkdirs(); 
        }
        
        try (FileWriter escritorArquivo = new FileWriter(arquivo)) {
            gson.toJson(pedidos, escritorArquivo);
        } 
        catch (IOException e) {
            System.out.println("Erro ao tentar guardar o ficheiro: " + e.getMessage());
        }
    }
    
    @Override
    public List<Pedido> carregar() {
        
        File arquivo = new File(CAMINHO_ARQUIVO);
        
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }
        
        try (FileReader leitor = new FileReader(arquivo)) {
            Type tipoDaLista = new TypeToken<ArrayList<Pedido>>(){}.getType();
            return gson.fromJson(leitor, tipoDaLista);
        }
        catch (Exception e) {
            System.out.println("Erro ao tentar ler o arquivo: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}