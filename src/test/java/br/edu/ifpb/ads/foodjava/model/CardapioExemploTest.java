package br.edu.ifpb.ads.foodjava.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.Test;

import com.google.gson.Gson;

public class CardapioExemploTest {

    @Test
    public void todosOsItensTemPrecoValidoEFotoNoProjeto() throws Exception {
        ItemCardapio[] itens;
        try (Reader leitor = Files.newBufferedReader(
                Path.of("exemplos-json/cardapio_exemplo.json"), StandardCharsets.UTF_8)) {
            itens = new Gson().fromJson(leitor, ItemCardapio[].class);
        }

        assertEquals(13, itens.length);
        for (ItemCardapio item : itens) {
            String foto = item.getImagemPath();
            assertTrue("Preço inválido: " + item.getNome(), item.getPreco() > 0);
            assertTrue("Caminho deve ser relativo: " + foto, foto.startsWith("exemplos-json/imagens/"));
            assertTrue("Foto não encontrada: " + foto, Files.isRegularFile(Path.of(foto)));
        }
    }
}
