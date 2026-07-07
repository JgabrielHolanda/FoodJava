package br.edu.ifpb.ads.foodjava.repository;

import java.util.List;

// O <T> significa "Type" (Tipo genérico). Ele vai adaptar-se à classe que o chamar!
public interface IRepository<T> {
    
    void salvar(List<T> itens);
    
    List<T> carregar();
    
}