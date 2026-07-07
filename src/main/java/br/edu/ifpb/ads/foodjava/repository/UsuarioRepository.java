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
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.reflect.TypeToken;

import br.edu.ifpb.ads.foodjava.model.Usuario;
import br.edu.ifpb.ads.foodjava.model.Cliente;
import br.edu.ifpb.ads.foodjava.model.Gerente;

public class UsuarioRepository implements IRepository<Usuario>{
    
    public static final String CAMINHO_ARQUIVO = "dados/usuarios.json";
    
    // --- A INTELIGÊNCIA ARTIFICIAL DO GSON ---
    private Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, (JsonSerializer<LocalDateTime>) (data, tipo, contexto) -> new JsonPrimitive(data.toString()))
            .registerTypeAdapter(LocalDateTime.class, (JsonDeserializer<LocalDateTime>) (json, tipo, contexto) -> LocalDateTime.parse(json.getAsString()))
            
            // ENSINAMOS O GSON A SEPARAR CLIENTES DE GERENTES LENDO O JSON!
            .registerTypeAdapter(Usuario.class, new JsonDeserializer<Usuario>() {
                @Override
                public Usuario deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
                    JsonObject jsonObject = json.getAsJsonObject();
                    
                    // Se o utilizador no JSON tiver a gaveta "endereco", é um Cliente!
                    if (jsonObject.has("endereco")) {
                        return context.deserialize(jsonObject, Cliente.class);
                    } else {
                        // Se não tiver "endereco", só pode ser o nosso Gerente!
                        return context.deserialize(jsonObject, Gerente.class);
                    }
                }
            })
            .setPrettyPrinting()
            .create();
    
    @Override
    public void salvar(List<Usuario> usuarios) {
        
        File arquivo = new File(CAMINHO_ARQUIVO);
        if (arquivo.getParentFile() != null && !arquivo.getParentFile().exists()) {
            arquivo.getParentFile().mkdirs(); 
        }
        
        try (FileWriter escritorArquivo = new FileWriter(arquivo)) {
            gson.toJson(usuarios, escritorArquivo);
        } 
        catch (IOException e) {
            System.out.println("Erro ao tentar guardar o ficheiro: " + e.getMessage());
        }
    }
    
    @Override
    public List<Usuario> carregar() {
        
        File arquivo = new File(CAMINHO_ARQUIVO);
        if (!arquivo.exists()) {
            return new ArrayList<>();
        }
        
        try (FileReader leitor = new FileReader(arquivo)) {
            
            // AGORA SIM! Ele carrega uma Lista da classe PAI (Usuario) em vez de forçar tudo a ser Cliente
            Type tipoDaLista = new TypeToken<ArrayList<Usuario>>(){}.getType();
            List<Usuario> usuariosCarregados = gson.fromJson(leitor, tipoDaLista);
            
            if (usuariosCarregados == null) {
                return new ArrayList<>();
            }
            return new ArrayList<>(usuariosCarregados);
            
        }
        catch (Exception e) { 
            System.out.println("Erro ao tentar ler o arquivo: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}