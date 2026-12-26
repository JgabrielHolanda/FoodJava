package br.edu.ifpb.ads.foodjava.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Os números usados aqui são exemplos fictícios
public class ValidadorDocumentoTest {

    @Test
    public void aceitaCpfValidoComESemPontuacao() {
        assertTrue(ValidadorDocumento.isCPF("529.982.247-25"));
        assertTrue(ValidadorDocumento.isCPF("52998224725"));
    }

    @Test
    public void recusaCpfInvalido() {
        assertFalse("dígito errado", ValidadorDocumento.isCPF("529.982.247-24"));
        assertFalse("números repetidos", ValidadorDocumento.isCPF("111.111.111-11"));
        assertFalse("curto demais", ValidadorDocumento.isCPF("123"));
    }

    @Test
    public void aceitaCnpjValido() {
        assertTrue(ValidadorDocumento.isCNPJ("11.222.333/0001-81"));
    }

    @Test
    public void recusaCnpjInvalido() {
        assertFalse("dígito errado", ValidadorDocumento.isCNPJ("11.222.333/0001-80"));
        assertFalse("números repetidos", ValidadorDocumento.isCNPJ("00.000.000/0000-00"));
    }
}
