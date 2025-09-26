package com.example.gestao.repository;

import com.example.gestao.domain.Equipe;
import com.example.gestao.domain.Usuario;
import com.example.gestao.domain.UsuarioEquipe;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UsuarioEquipeRepository {
    private final DataSource dataSource;
    private final UsuarioRepository usuarioRepository;
    private final EquipeRepository equipeRepository;

    public UsuarioEquipeRepository(DataSource dataSource,
                                   UsuarioRepository usuarioRepository,
                                   EquipeRepository equipeRepository) {
        this.dataSource = dataSource;
        this.usuarioRepository = usuarioRepository;
        this.equipeRepository = equipeRepository;
    }

    public boolean existeVinculoAtivo(Long equipeId, Long usuarioId) {
        String sql = "SELECT 1 FROM usuario_equipe WHERE equipe_id = ? AND usuario_id = ? AND ativo = TRUE";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            ps.setLong(2, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro verificando vínculo usuário-equipe", e);
        }
    }

    public void vincularUsuario(Long equipeId, Long usuarioId, Long adicionadoPorId) {
        String sql = "INSERT INTO usuario_equipe (usuario_id, equipe_id, adicionado_por, ativo) VALUES (?, ?, ?, TRUE)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, usuarioId);
            ps.setLong(2, equipeId);
            ps.setLong(3, adicionadoPorId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro vinculando usuário à equipe", e);
        }
    }

    public List<UsuarioEquipe> listarPorEquipe(Long equipeId) {
        String sql = "SELECT usuario_id, equipe_id, data_adicao, adicionado_por, ativo FROM usuario_equipe WHERE equipe_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            try (ResultSet rs = ps.executeQuery()) {
                List<UsuarioEquipe> membros = new ArrayList<>();
                while (rs.next()) {
                    Long usuarioId = rs.getLong("usuario_id");
                    Long adicionadoPorId = rs.getLong("adicionado_por");
                    Timestamp dataAdicaoTs = rs.getTimestamp("data_adicao");
                    LocalDateTime dataAdicao = dataAdicaoTs != null ? dataAdicaoTs.toLocalDateTime() : null;
                    boolean ativo = rs.getBoolean("ativo");

                    Usuario usuario = usuarioRepository.findById(usuarioId)
                            .orElseThrow(() -> new IllegalStateException("Usuário não encontrado: " + usuarioId));
                    Equipe equipe = equipeRepository.findById(equipeId)
                            .orElseThrow(() -> new IllegalStateException("Equipe não encontrada: " + equipeId));
                    Usuario adicionadoPor = usuarioRepository.findById(adicionadoPorId)
                            .orElseThrow(() -> new IllegalStateException("Responsável pelo vínculo não encontrado: " + adicionadoPorId));

                    membros.add(new UsuarioEquipe(usuario, equipe, dataAdicao, adicionadoPor, ativo));
                }
                return membros;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro listando membros da equipe", e);
        }
    }
}
