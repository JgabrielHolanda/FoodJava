package br.edu.ifpb.ads.foodjava.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente extends Usuario{

	private String endereco;
	private List<Pedido> historicoPedido = new ArrayList<>();
	
	public Cliente() {}
	
    public Cliente(String nome, String email, String cpf, String senha, String endereco) {
        super();
        this.setNome(nome);
        this.setEmail(email);
        this.setCpf(cpf);
        this.setSenha(senha);
        this.setEndereco(endereco);
    }

	public String getEndereco() {
		return endereco;
	}

	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}

	public List<Pedido> getHistoricoPedido() {
		return historicoPedido;
	}

	public void setHistoricoPedido(List<Pedido> historicoPedidos) {
		this.historicoPedido = historicoPedidos;
	}
}
