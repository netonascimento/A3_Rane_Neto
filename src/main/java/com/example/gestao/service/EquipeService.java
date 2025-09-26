package com.example.gestao.service;

import com.example.gestao.domain.Equipe;
import com.example.gestao.domain.Usuario;
import com.example.gestao.domain.UsuarioEquipe;
import com.example.gestao.dto.AdicionarMembroEquipeRequest;
import com.example.gestao.dto.CriarEquipeRequest;
import com.example.gestao.exception.BusinessException;
import com.example.gestao.repository.EquipeRepository;
import com.example.gestao.repository.UsuarioEquipeRepository;
import com.example.gestao.repository.UsuarioRepository;

import java.util.List;

public class EquipeService {
    private final EquipeRepository equipeRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioEquipeRepository usuarioEquipeRepository;

    public EquipeService(EquipeRepository equipeRepository,
                         UsuarioRepository usuarioRepository,
                         UsuarioEquipeRepository usuarioEquipeRepository) {
        this.equipeRepository = equipeRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioEquipeRepository = usuarioEquipeRepository;
    }

    public Equipe criarEquipe(CriarEquipeRequest request) {
        if (request == null) {
            throw new BusinessException("Dados da equipe obrigatórios");
        }
        if (isBlank(request.nome())) {
            throw new BusinessException("Nome da equipe obrigatório");
        }
        equipeRepository.findByNome(request.nome().trim())
                .ifPresent(existing -> { throw new BusinessException("Já existe uma equipe com este nome"); });

        Equipe equipe = Equipe.nova(request.nome().trim(),
                request.descricao() != null ? request.descricao().trim() : null);
        return equipeRepository.save(equipe);
    }

    public void adicionarMembro(AdicionarMembroEquipeRequest request) {
        if (request == null) {
            throw new BusinessException("Dados do vínculo obrigatórios");
        }
        Equipe equipe = equipeRepository.findById(request.equipeId())
                .orElseThrow(() -> new BusinessException("Equipe não encontrada"));
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new BusinessException("Usuário não encontrado"));
        Usuario responsavel = usuarioRepository.findById(request.adicionadoPorId())
                .orElseThrow(() -> new BusinessException("Responsável pelo vínculo não encontrado"));

        if (!responsavel.getPerfil().podeGerenciarProjetos()) {
            throw new BusinessException("Somente ADMINISTRADOR ou GERENTE podem gerenciar membros");
        }
        if (usuarioEquipeRepository.existeVinculoAtivo(equipe.getId(), usuario.getId())) {
            throw new BusinessException("Usuário já está vinculado à equipe");
        }
        usuarioEquipeRepository.vincularUsuario(equipe.getId(), usuario.getId(), responsavel.getId());
    }

    public List<UsuarioEquipe> listarMembros(Long equipeId) {
        if (equipeId == null) {
            throw new BusinessException("Equipe obrigatória");
        }
        equipeRepository.findById(equipeId)
                .orElseThrow(() -> new BusinessException("Equipe não encontrada"));
        return usuarioEquipeRepository.listarPorEquipe(equipeId);
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.isBlank();
    }
}
