package br.edu.ifpb.ads.foodjava.model;

import br.edu.ifpb.ads.foodjava.exceptions.PrecoInvalidoException;

public class ItemCardapio {
    
    private String nome;
    private String descricao;
    private double preco;
    private Categoria categoria;
    private boolean disponivel;
    private String imagemPath;
    
    public ItemCardapio() {}
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) {
        if (preco <= 0) {
            throw new br.edu.ifpb.ads.foodjava.exceptions.PrecoInvalidoException("Erro: O preço do item não pode ser zero ou negativo!");
        }
        this.preco = preco;
    }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public boolean isDisponivel() { return disponivel; }
    public void setDisponivel(boolean disponivel) { this.disponivel = disponivel; }

    public String getImagemPath() { return imagemPath; }
    public void setImagemPath(String imagemPath) { this.imagemPath = imagemPath; }
    
    // CORREÇÃO 1: O "S" de SOBREMESA foi retirado para bater com o JSON do Professor
    public enum Categoria {
        ENTRADA, PRATO_PRINCIPAL, SOBREMESA, BEBIDAS
    }

    // CORREÇÃO 2: O método toString para a lista do JavaFX ficar bonita!
    @Override
    public String toString() {
        return String.format("%s - R$ %.2f", nome, preco);
    }
}