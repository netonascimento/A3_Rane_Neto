package com.example.gestao.repository;

import com.example.gestao.domain.Projeto;
import com.example.gestao.domain.StatusProjeto;
import com.example.gestao.domain.Usuario;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

public class ProjetoRepository {
    private final DataSource dataSource;
    private final UsuarioRepository usuarioRepository;

    public ProjetoRepository(DataSource dataSource, UsuarioRepository usuarioRepository) {
        this.dataSource = dataSource;
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Projeto> findById(Long id) {
        String sql = "SELECT * FROM projeto WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapProjeto(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro buscando projeto por id", e);
        }
    }

    public Optional<Projeto> findByNome(String nome) {
        String sql = "SELECT * FROM projeto WHERE LOWER(nome) = LOWER(?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapProjeto(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro buscando projeto por nome", e);
        }
    }

    public Projeto save(Projeto projeto) {
        String sql = "INSERT INTO projeto (nome, descricao, data_inicio, data_termino_prevista, status, motivo_cancelamento, gerente_responsavel_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, projeto.getNome());
            ps.setString(2, projeto.getDescricao());
            ps.setDate(3, Date.valueOf(projeto.getDataInicio()));
            ps.setDate(4, Date.valueOf(projeto.getDataTerminoPrevista()));
            ps.setString(5, projeto.getStatus().name());
            ps.setString(6, projeto.getMotivoCancelamento());
            ps.setLong(7, projeto.getGerenteResponsavel().getId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    projeto.setId(keys.getLong(1));
                }
                return projeto;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar projeto", e);
        }
    }

    private Projeto mapProjeto(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome");
        String descricao = rs.getString("descricao");
        LocalDate dataInicio = rs.getDate("data_inicio").toLocalDate();
        LocalDate dataTerminoPrevista = rs.getDate("data_termino_prevista").toLocalDate();
        StatusProjeto status = StatusProjeto.valueOf(rs.getString("status"));
        String motivoCancelamento = rs.getString("motivo_cancelamento");
        Long gerenteId = rs.getLong("gerente_responsavel_id");
        Timestamp criadoEm = rs.getTimestamp("criado_em");
        Timestamp atualizadoEm = rs.getTimestamp("atualizado_em");
        Usuario gerente = usuarioRepository.findById(gerenteId)
                .orElseThrow(() -> new IllegalStateException("Gerente responsável não encontrado: " + gerenteId));
        LocalDateTime criado = criadoEm != null ? criadoEm.toLocalDateTime() : null;
        LocalDateTime atualizado = atualizadoEm != null ? atualizadoEm.toLocalDateTime() : null;
        return new Projeto(id, nome, descricao, dataInicio, dataTerminoPrevista, status, motivoCancelamento, gerente, criado, atualizado);
    }
}
