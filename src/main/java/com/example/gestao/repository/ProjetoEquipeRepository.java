package com.example.gestao.repository;

import com.example.gestao.domain.Equipe;
import com.example.gestao.domain.Projeto;
import com.example.gestao.domain.ProjetoEquipe;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjetoEquipeRepository {
    private final DataSource dataSource;
    private final ProjetoRepository projetoRepository;
    private final EquipeRepository equipeRepository;

    public ProjetoEquipeRepository(DataSource dataSource,
                                   ProjetoRepository projetoRepository,
                                   EquipeRepository equipeRepository) {
        this.dataSource = dataSource;
        this.projetoRepository = projetoRepository;
        this.equipeRepository = equipeRepository;
    }

    public boolean existeVinculo(Long projetoId, Long equipeId) {
        String sql = "SELECT 1 FROM projeto_equipe WHERE projeto_id = ? AND equipe_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, projetoId);
            ps.setLong(2, equipeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro verificando vínculo projeto-equipe", e);
        }
    }

    public void vincularEquipe(Long projetoId, Long equipeId, LocalDate dataInicio) {
        String sql = "INSERT INTO projeto_equipe (projeto_id, equipe_id, data_inicio_vinculo) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, projetoId);
            ps.setLong(2, equipeId);
            ps.setDate(3, Date.valueOf(dataInicio));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro vinculando equipe ao projeto", e);
        }
    }

    public List<ProjetoEquipe> listarPorProjeto(Long projetoId) {
        String sql = "SELECT projeto_id, equipe_id, data_inicio_vinculo FROM projeto_equipe WHERE projeto_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, projetoId);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProjetoEquipe> vinculos = new ArrayList<>();
                while (rs.next()) {
                    Long equipeId = rs.getLong("equipe_id");
                    LocalDate dataInicio = rs.getDate("data_inicio_vinculo").toLocalDate();
                    Projeto projeto = projetoRepository.findById(projetoId)
                            .orElseThrow(() -> new IllegalStateException("Projeto não encontrado: " + projetoId));
                    Equipe equipe = equipeRepository.findById(equipeId)
                            .orElseThrow(() -> new IllegalStateException("Equipe não encontrada: " + equipeId));
                    vinculos.add(new ProjetoEquipe(projeto, equipe, dataInicio));
                }
                return vinculos;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro listando equipes do projeto", e);
        }
    }
}
