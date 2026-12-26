package br.edu.ifpb.ads.foodjava.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import br.edu.ifpb.ads.foodjava.exceptions.PrecoInvalidoException;

public class ItemCardapioTest {

    @Test
    public void aceitaPrecoPositivo() {
        ItemCardapio item = new ItemCardapio();

        item.setPreco(8.50);

        assertEquals(8.50, item.getPreco(), 0.001);
    }

    @Test
    public void recusaPrecoZeroOuNegativo() {
        ItemCardapio item = new ItemCardapio();

        assertThrows(PrecoInvalidoException.class, () -> item.setPreco(0));
        assertThrows(PrecoInvalidoException.class, () -> item.setPreco(-1));
    }
}
