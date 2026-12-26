package br.edu.ifpb.ads.foodjava.controller;

import static org.junit.Assert.assertThrows;

import org.junit.Test;

import br.edu.ifpb.ads.foodjava.exceptions.DocumentoInvalidoException;
import br.edu.ifpb.ads.foodjava.exceptions.RegraNegocioException;
import br.edu.ifpb.ads.foodjava.exceptions.SenhaInvalidaException;
import br.edu.ifpb.ads.foodjava.model.Cliente;

// Testa apenas cadastros recusados, que não gravam nada na pasta dados/
public class UsuarioControllerTest {

    private static final String CPF_FICTICIO = "529.982.247-25";

    private final UsuarioController controller = new UsuarioController();

    private Cliente cliente(String email, String cpf, String senha) {
        return new Cliente("Cliente Teste", email, cpf, senha, "Rua de Teste, 1");
    }

    @Test
    public void recusaCadastroSemEmail() {
        assertThrows(RegraNegocioException.class,
                () -> controller.cadastrarUsuario(cliente("", CPF_FICTICIO, "teste1234")));
    }

    @Test
    public void recusaClienteComCpfInvalido() {
        assertThrows(DocumentoInvalidoException.class,
                () -> controller.cadastrarUsuario(cliente("a@teste.com", "123", "teste1234")));
    }

    @Test
    public void recusaSenhaCurtaOuSemNumero() {
        assertThrows(SenhaInvalidaException.class,
                () -> controller.cadastrarUsuario(cliente("a@teste.com", CPF_FICTICIO, "abc123")));
        assertThrows(SenhaInvalidaException.class,
                () -> controller.cadastrarUsuario(cliente("a@teste.com", CPF_FICTICIO, "semnumero")));
    }
}
