package br.edu.ifpb.ads.foodjava.controller;

import java.util.List;

import br.edu.ifpb.ads.foodjava.exceptions.RegraNegocioException;
import br.edu.ifpb.ads.foodjava.exceptions.SenhaInvalidaException;
import br.edu.ifpb.ads.foodjava.exceptions.UsuarioDuplicadoException;
import br.edu.ifpb.ads.foodjava.model.Usuario;
import br.edu.ifpb.ads.foodjava.repository.UsuarioRepository;

public class UsuarioController {
    
    private UsuarioRepository repository;
    private List<Usuario> usuarios;
    private Usuario usuarioLogado;
    
    public UsuarioController() {
        this.repository = new UsuarioRepository();
        this.usuarios = repository.carregar();
    }
    
    public void cadastrarUsuario(Usuario novoUsuario) {
        
        if (novoUsuario.getEmail() == null || novoUsuario.getEmail().trim().isEmpty()) {
            throw new RegraNegocioException("Erro: O E-mail é obrigatório!");
        }
        
        // --- A MAGIA AQUI: O GERENTE NÃO É OBRIGADO A TER CPF! ---
        if (novoUsuario instanceof br.edu.ifpb.ads.foodjava.model.Cliente) {
            if (novoUsuario.getCpf() == null || novoUsuario.getCpf().trim().isEmpty()) {
                throw new RegraNegocioException("Erro: O CPF é obrigatório para clientes!");
            }
            if (!br.edu.ifpb.ads.foodjava.util.ValidadorDocumento.isCPF(novoUsuario.getCpf())) {
                throw new br.edu.ifpb.ads.foodjava.exceptions.DocumentoInvalidoException("Erro: O CPF inserido não é válido!");
            }
        }
        
        String senha = novoUsuario.getSenha();
        if (senha == null || senha.length() < 8 || !senha.matches(".*\\d.*")) {
            throw new SenhaInvalidaException("Erro: A senha deve ter no mínimo 8 caracteres e pelo menos 1 número!");
        }
        
        for (Usuario usuario : usuarios) {
            if (novoUsuario.getEmail().equals(usuario.getEmail())) {
                throw new UsuarioDuplicadoException("Erro: Este E-mail já está registado!");
            }
            // Só testa a duplicidade do CPF se ele existir (para não explodir no Gerente)
            if (novoUsuario.getCpf() != null && !novoUsuario.getCpf().isEmpty() && 
                usuario.getCpf() != null && novoUsuario.getCpf().equals(usuario.getCpf())) {
                throw new UsuarioDuplicadoException("Erro: Este CPF já está registado!");
            }
        }
        
        this.usuarios.add(novoUsuario);
        this.repository.salvar(usuarios);
        System.out.println("Usuário cadastrado com sucesso!");
    }
    
    public boolean fazerLogin(String email, String senha) {
        for (Usuario usuario : usuarios) {
            if (email.equals(usuario.getEmail()) && senha.equals(usuario.getSenha())) {
                this.usuarioLogado = usuario;
                return true;
            }
        }
        return false;
    }
    
    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }
}