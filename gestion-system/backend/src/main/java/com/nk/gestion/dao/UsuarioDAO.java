package com.nk.gestion.dao;

import com.nk.gestion.model.Usuario;
import com.nk.gestion.util.DBConnection;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    private static final String SQL_ALL =
        "SELECT u.*, r.nombre AS rol_nombre FROM usuarios u " +
        "JOIN roles r ON u.rol_id = r.id ORDER BY u.id DESC";

    public List<Usuario> findAll() throws SQLException {
        List<Usuario> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Usuario findByEmail(String email) throws SQLException {
        String sql = "SELECT u.*, r.nombre AS rol_nombre FROM usuarios u JOIN roles r ON u.rol_id=r.id WHERE u.email=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Usuario login(String email, String rawPassword) throws SQLException {
        Usuario u = findByEmail(email);
        if (u != null && BCrypt.checkpw(rawPassword, u.getPassword())) {
            u.setPassword(null); // no devolver hash
            return u;
        }
        return null;
    }

    public int save(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre,email,password,rol_id) VALUES (?,?,?,?)";
        String hash = BCrypt.hashpw(u.getPassword(), BCrypt.gensalt(10));
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setString(3, hash);
            ps.setInt(4, u.getRolId());
            ps.executeUpdate();
            try (ResultSet gk = ps.getGeneratedKeys()) {
                return gk.next() ? gk.getInt(1) : -1;
            }
        }
    }

    public boolean update(Usuario u) throws SQLException {
        String sql = "UPDATE usuarios SET nombre=?,email=?,rol_id=?,activo=? WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, u.getNombre());
            ps.setString(2, u.getEmail());
            ps.setInt(3, u.getRolId());
            ps.setBoolean(4, u.isActivo());
            ps.setInt(5, u.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean changePassword(int id, String newPassword) throws SQLException {
        String sql = "UPDATE usuarios SET password=? WHERE id=?";
        String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt(10));
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "UPDATE usuarios SET activo=0 WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNombre(rs.getString("nombre"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setRolId(rs.getInt("rol_id"));
        u.setRolNombre(rs.getString("rol_nombre"));
        u.setActivo(rs.getBoolean("activo"));
        u.setCreatedAt(rs.getString("created_at"));
        return u;
    }
}
