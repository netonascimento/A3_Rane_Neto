package com.example.gestao.repository;

import com.example.gestao.domain.Perfil;
import com.example.gestao.domain.Usuario;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;

public class UsuarioRepository {
    private final DataSource dataSource;

    public UsuarioRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<Usuario> findById(Long id) {
        String sql = "SELECT * FROM usuario WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro buscando usuário por id", e);
        }
    }

    public Optional<Usuario> findByCpf(String cpf) {
        return findByField("cpf", cpf);
    }

    public Optional<Usuario> findByEmail(String email) {
        return findByField("email", email);
    }

    public Optional<Usuario> findByLogin(String login) {
        return findByField("login", login);
    }

    private Optional<Usuario> findByField(String field, String value) {
        String sql = "SELECT * FROM usuario WHERE " + field + " = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUsuario(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro buscando usuário por " + field, e);
        }
    }

    public Usuario save(Usuario usuario) {
        String sql = "INSERT INTO usuario (nome_completo, cpf, email, cargo, perfil, login, senha_hash, ativo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNomeCompleto());
            ps.setString(2, usuario.getCpf());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getCargo());
            ps.setString(5, usuario.getPerfil().name());
            ps.setString(6, usuario.getLogin());
            ps.setString(7, usuario.getSenhaHash());
            ps.setBoolean(8, usuario.isAtivo());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    usuario.setId(keys.getLong(1));
                }
                return usuario;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar usuário", e);
        }
    }

    private Usuario mapUsuario(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nome = rs.getString("nome_completo");
        String cpf = rs.getString("cpf");
        String email = rs.getString("email");
        String cargo = rs.getString("cargo");
        Perfil perfil = Perfil.valueOf(rs.getString("perfil"));
        String login = rs.getString("login");
        String senhaHash = rs.getString("senha_hash");
        boolean ativo = rs.getBoolean("ativo");
        Timestamp criadoEm = rs.getTimestamp("criado_em");
        Timestamp atualizadoEm = rs.getTimestamp("atualizado_em");
        LocalDateTime criado = criadoEm != null ? criadoEm.toLocalDateTime() : null;
        LocalDateTime atualizado = atualizadoEm != null ? atualizadoEm.toLocalDateTime() : null;
        return new Usuario(id, nome, cpf, email, cargo, perfil, login, senhaHash, ativo, criado, atualizado);
    }
}
