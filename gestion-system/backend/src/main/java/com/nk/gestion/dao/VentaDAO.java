package com.nk.gestion.dao;

import com.nk.gestion.model.Venta;
import com.nk.gestion.model.Venta.VentaDetalle;
import com.nk.gestion.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    private static final String SQL_ALL =
        "SELECT v.*, c.nombre AS cliente_nombre, u.nombre AS usuario_nombre " +
        "FROM ventas v " +
        "LEFT JOIN clientes c ON v.cliente_id = c.id " +
        "LEFT JOIN usuarios u ON v.usuario_id = u.id " +
        "ORDER BY v.id DESC";

    public List<Venta> findAll() throws SQLException {
        List<Venta> list = new ArrayList<>();
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(SQL_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapVenta(rs));
        }
        return list;
    }

    public Venta findById(int id) throws SQLException {
        String sql = SQL_ALL.replace("ORDER", "WHERE v.id=? ORDER");
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Venta v = mapVenta(rs);
                v.setDetalle(findDetalle(cn, id));
                return v;
            }
        }
    }

    public int save(Venta venta) throws SQLException {
        String sql = "INSERT INTO ventas (cliente_id,usuario_id,total,estado,observacion) VALUES (?,?,?,?,?)";
        try (Connection cn = DBConnection.getConnection()) {
            cn.setAutoCommit(false);
            try {
                int ventaId;
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, venta.getClienteId());
                    ps.setInt(2, venta.getUsuarioId());
                    ps.setDouble(3, venta.getTotal());
                    ps.setString(4, venta.getEstado() == null ? "completada" : venta.getEstado());
                    ps.setString(5, venta.getObservacion());
                    ps.executeUpdate();
                    try (ResultSet gk = ps.getGeneratedKeys()) {
                        if (!gk.next()) throw new SQLException("No se generó ID de venta");
                        ventaId = gk.getInt(1);
                    }
                }
                // Insertar detalle y descontar stock
                if (venta.getDetalle() != null) {
                    String sqlDet = "INSERT INTO venta_detalle (venta_id,producto_id,cantidad,precio_unit,subtotal) VALUES (?,?,?,?,?)";
                    String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id=?";
                    try (PreparedStatement psDet = cn.prepareStatement(sqlDet);
                         PreparedStatement psStock = cn.prepareStatement(sqlStock)) {
                        for (VentaDetalle d : venta.getDetalle()) {
                            psDet.setInt(1, ventaId);
                            psDet.setInt(2, d.getProductoId());
                            psDet.setInt(3, d.getCantidad());
                            psDet.setDouble(4, d.getPrecioUnit());
                            psDet.setDouble(5, d.getSubtotal());
                            psDet.addBatch();
                            psStock.setInt(1, d.getCantidad());
                            psStock.setInt(2, d.getProductoId());
                            psStock.addBatch();
                        }
                        psDet.executeBatch();
                        psStock.executeBatch();
                    }
                }
                cn.commit();
                return ventaId;
            } catch (Exception e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public boolean anular(int id) throws SQLException {
        String sql = "UPDATE ventas SET estado='anulada' WHERE id=?";
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<VentaDetalle> findDetalle(Connection cn, int ventaId) throws SQLException {
        List<VentaDetalle> list = new ArrayList<>();
        String sql = "SELECT vd.*, p.nombre AS producto_nombre FROM venta_detalle vd " +
                     "JOIN productos p ON vd.producto_id = p.id WHERE vd.venta_id=?";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VentaDetalle d = new VentaDetalle();
                    d.setId(rs.getInt("id"));
                    d.setVentaId(ventaId);
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setProductoNombre(rs.getString("producto_nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnit(rs.getDouble("precio_unit"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    private Venta mapVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        v.setClienteId(rs.getInt("cliente_id"));
        v.setClienteNombre(rs.getString("cliente_nombre"));
        v.setUsuarioId(rs.getInt("usuario_id"));
        v.setUsuarioNombre(rs.getString("usuario_nombre"));
        v.setTotal(rs.getDouble("total"));
        v.setEstado(rs.getString("estado"));
        v.setObservacion(rs.getString("observacion"));
        v.setCreatedAt(rs.getString("created_at"));
        return v;
    }
}
