package com.example.gestao.repository;

import com.example.gestao.domain.Equipe;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

public class EquipeRepository {
    private final DataSource dataSource;

    public EquipeRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<Equipe> findById(Long id) {
        String sql = "SELECT * FROM equipe WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapEquipe(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro buscando equipe por id", e);
        }
    }

    public Optional<Equipe> findByNome(String nome) {
        String sql = "SELECT * FROM equipe WHERE LOWER(nome) = LOWER(?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapEquipe(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro buscando equipe por nome", e);
        }
    }

    public Equipe save(Equipe equipe) {
        String sql = "INSERT INTO equipe (nome, descricao, ativo) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipe.getNome());
            ps.setString(2, equipe.getDescricao());
            ps.setBoolean(3, equipe.isAtivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    equipe.setId(keys.getLong(1));
                }
                return equipe;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar equipe", e);
        }
    }

    private Equipe mapEquipe(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome");
        String descricao = rs.getString("descricao");
        boolean ativo = rs.getBoolean("ativo");
        Timestamp criadoEm = rs.getTimestamp("criado_em");
        LocalDateTime criado = criadoEm != null ? criadoEm.toLocalDateTime() : null;
        return new Equipe(id, nome, descricao, ativo, criado);
    }
}
