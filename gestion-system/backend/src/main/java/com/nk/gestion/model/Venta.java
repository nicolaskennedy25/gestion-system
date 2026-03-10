package com.nk.gestion.model;

import java.util.List;

public class Venta {
    private int id;
    private int clienteId;
    private String clienteNombre;
    private int usuarioId;
    private String usuarioNombre;
    private double total;
    private String estado;
    private String observacion;
    private String createdAt;
    private List<VentaDetalle> detalle;

    public Venta() {}
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getUsuarioNombre() { return usuarioNombre; }
    public void setUsuarioNombre(String usuarioNombre) { this.usuarioNombre = usuarioNombre; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public List<VentaDetalle> getDetalle() { return detalle; }
    public void setDetalle(List<VentaDetalle> detalle) { this.detalle = detalle; }

    public static class VentaDetalle {
        private int id;
        private int ventaId;
        private int productoId;
        private String productoNombre;
        private int cantidad;
        private double precioUnit;
        private double subtotal;

        public VentaDetalle() {}
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public int getVentaId() { return ventaId; }
        public void setVentaId(int ventaId) { this.ventaId = ventaId; }
        public int getProductoId() { return productoId; }
        public void setProductoId(int productoId) { this.productoId = productoId; }
        public String getProductoNombre() { return productoNombre; }
        public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
        public double getPrecioUnit() { return precioUnit; }
        public void setPrecioUnit(double precioUnit) { this.precioUnit = precioUnit; }
        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    }
}
