package com.example.gestao.service;

import com.example.gestao.domain.Equipe;
import com.example.gestao.domain.Projeto;
import com.example.gestao.domain.StatusProjeto;
import com.example.gestao.domain.Usuario;
import com.example.gestao.dto.CriarProjetoRequest;
import com.example.gestao.dto.VincularEquipeProjetoRequest;
import com.example.gestao.exception.BusinessException;
import com.example.gestao.repository.EquipeRepository;
import com.example.gestao.repository.ProjetoEquipeRepository;
import com.example.gestao.repository.ProjetoRepository;
import com.example.gestao.repository.UsuarioRepository;

import java.time.LocalDate;

public class ProjetoService {
    private final ProjetoRepository projetoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EquipeRepository equipeRepository;
    private final ProjetoEquipeRepository projetoEquipeRepository;

    public ProjetoService(ProjetoRepository projetoRepository,
                          UsuarioRepository usuarioRepository,
                          EquipeRepository equipeRepository,
                          ProjetoEquipeRepository projetoEquipeRepository) {
        this.projetoRepository = projetoRepository;
        this.usuarioRepository = usuarioRepository;
        this.equipeRepository = equipeRepository;
        this.projetoEquipeRepository = projetoEquipeRepository;
    }

    public Projeto criarProjeto(CriarProjetoRequest request, Long usuarioExecutorId) {
        if (request == null) {
            throw new BusinessException("Dados do projeto obrigatórios");
        }
        Usuario executor = usuarioRepository.findById(usuarioExecutorId)
                .orElseThrow(() -> new BusinessException("Usuário executor não encontrado"));
        if (!executor.getPerfil().podeGerenciarProjetos()) {
            throw new BusinessException("Somente ADMINISTRADOR ou GERENTE podem criar projetos");
        }
        if (request.gerenteResponsavelId() == null) {
            throw new BusinessException("Gerente responsável obrigatório");
        }
        Usuario gerente = usuarioRepository.findById(request.gerenteResponsavelId())
                .orElseThrow(() -> new BusinessException("Gerente responsável não encontrado"));
        if (!gerente.getPerfil().podeGerenciarProjetos()) {
            throw new BusinessException("Gerente responsável deve ser GERENTE ou ADMINISTRADOR");
        }
        if (isBlank(request.nome())) {
            throw new BusinessException("Nome do projeto obrigatório");
        }
        if (request.dataInicio() == null || request.dataTerminoPrevista() == null) {
            throw new BusinessException("Datas de início e término previstas são obrigatórias");
        }
        if (request.dataInicio().isAfter(request.dataTerminoPrevista())) {
            throw new BusinessException("Data de início não pode ser posterior ao término previsto");
        }
        projetoRepository.findByNome(request.nome().trim())
                .ifPresent(existing -> { throw new BusinessException("Já existe um projeto com este nome"); });

        StatusProjeto status = request.status() != null ? request.status() : StatusProjeto.PLANEJADO;
        if (status == StatusProjeto.CANCELADO) {
            throw new BusinessException("Projeto não pode iniciar cancelado");
        }
        Projeto projeto = Projeto.novo(
                request.nome().trim(),
                request.descricao(),
                request.dataInicio(),
                request.dataTerminoPrevista(),
                status,
                gerente
        );
        return projetoRepository.save(projeto);
    }

    public void vincularEquipeAoProjeto(VincularEquipeProjetoRequest request) {
        if (request == null) {
            throw new BusinessException("Dados do vínculo obrigatórios");
        }
        Projeto projeto = projetoRepository.findById(request.projetoId())
                .orElseThrow(() -> new BusinessException("Projeto não encontrado"));
        Equipe equipe = equipeRepository.findById(request.equipeId())
                .orElseThrow(() -> new BusinessException("Equipe não encontrada"));
        Usuario executor = usuarioRepository.findById(request.usuarioExecutorId())
                .orElseThrow(() -> new BusinessException("Usuário executor não encontrado"));
        if (!executor.getPerfil().podeGerenciarProjetos()) {
            throw new BusinessException("Somente ADMINISTRADOR ou GERENTE podem vincular equipes");
        }
        if (projetoEquipeRepository.existeVinculo(projeto.getId(), equipe.getId())) {
            throw new BusinessException("Equipe já vinculada ao projeto");
        }
        LocalDate dataInicio = request.dataInicioVinculo() != null ? request.dataInicioVinculo() : LocalDate.now();
        if (dataInicio.isBefore(projeto.getDataInicio())) {
            throw new BusinessException("Data de vínculo não pode ser anterior ao início do projeto");
        }
        projetoEquipeRepository.vincularEquipe(projeto.getId(), equipe.getId(), dataInicio);
    }

    private boolean isBlank(String valor) {
        return valor == null || valor.isBlank();
    }
}
