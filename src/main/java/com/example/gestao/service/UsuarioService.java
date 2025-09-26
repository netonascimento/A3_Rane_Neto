package com.example.gestao.service;

import com.example.gestao.domain.Perfil;
import com.example.gestao.domain.Usuario;
import com.example.gestao.dto.CriarUsuarioRequest;
import com.example.gestao.exception.BusinessException;
import com.example.gestao.repository.UsuarioRepository;
import com.example.gestao.util.CpfValidator;
import com.example.gestao.util.PasswordHasher;

import java.util.Objects;

public class UsuarioService {
    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario criarUsuario(CriarUsuarioRequest request) {
        validarRequest(request);
        validarUnicidade(request);
        String senhaHash = PasswordHasher.hash(request.senhaPura());
        Usuario usuario = Usuario.novo(
                request.nomeCompleto().trim(),
                request.cpf().replaceAll("\\D", ""),
                request.email().trim().toLowerCase(),
                request.cargo().trim(),
                request.perfil(),
                request.login().trim().toLowerCase(),
                senhaHash
        );
        return usuarioRepository.save(usuario);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado: " + id));
    }

    private void validarRequest(CriarUsuarioRequest request) {
        if (request == null) {
            throw new BusinessException("Dados do usuário obrigatórios");
        }
        if (isBlank(request.nomeCompleto())) {
            throw new BusinessException("Nome completo obrigatório");
        }
        if (!CpfValidator.isValid(request.cpf())) {
            throw new BusinessException("CPF inválido");
        }
        if (isBlank(request.email())) {
            throw new BusinessException("E-mail obrigatório");
        }
        if (isBlank(request.cargo())) {
            throw new BusinessException("Cargo obrigatório");
        }
        if (request.perfil() == null) {
            throw new BusinessException("Perfil obrigatório");
        }
        if (isBlank(request.login())) {
            throw new BusinessException("Login obrigatório");
        }
        if (isBlank(request.senhaPura()) || request.senhaPura().length() < 6) {
            throw new BusinessException("Senha deve possuir ao menos 6 caracteres");
        }
    }

    private void validarUnicidade(CriarUsuarioRequest request) {
        String cpf = request.cpf().replaceAll("\\D", "");
        String email = request.email().trim().toLowerCase();
        String login = request.login().trim().toLowerCase();

        usuarioRepository.findByCpf(cpf).ifPresent(u -> {
            throw new BusinessException("CPF já cadastrado");
        });
        usuarioRepository.findByEmail(email).ifPresent(u -> {
            throw new BusinessException("E-mail já cadastrado");
        });
        usuarioRepository.findByLogin(login).ifPresent(u -> {
            throw new BusinessException("Login já cadastrado");
        });
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.isBlank();
    }

    public boolean usuarioPodeGerenciarProjetos(Long usuarioId) {
        Usuario usuario = buscarPorId(usuarioId);
        Perfil perfil = usuario.getPerfil();
        return perfil != null && perfil.podeGerenciarProjetos();
    }
}
