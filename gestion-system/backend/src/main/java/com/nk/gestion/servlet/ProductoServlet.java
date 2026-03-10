package com.nk.gestion.servlet;

import com.google.gson.Gson;
import com.nk.gestion.dao.ProductoDAO;
import com.nk.gestion.model.Producto;
import com.nk.gestion.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/productos/*")
public class ProductoServlet extends HttpServlet {

    private final ProductoDAO dao = new ProductoDAO();
    private final Gson gson = JsonUtil.getGson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
            if (path == null || path.equals("/")) {
                String tipo = req.getParameter("tipo");
                if ("bajo_stock".equals(tipo))
                    JsonUtil.send(res, dao.findStockBajo());
                else
                    JsonUtil.send(res, dao.findAll());
            } else {
                int id = Integer.parseInt(path.substring(1));
                Producto p = dao.findById(id);
                if (p == null) JsonUtil.error(res, 404, "Producto no encontrado");
                else JsonUtil.send(res, p);
            }
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error DB: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Producto p = gson.fromJson(req.getReader(), Producto.class);
            int id = dao.save(p);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true); r.put("id", id); r.put("message", "Producto creado");
            JsonUtil.send(res, r);
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al crear producto: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Producto p = gson.fromJson(req.getReader(), Producto.class);
            boolean ok = dao.update(p);
            if (ok) JsonUtil.ok(res, "Producto actualizado");
            else JsonUtil.error(res, 404, "Producto no encontrado");
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al actualizar: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
            int id = Integer.parseInt(path.substring(1));
            boolean ok = dao.delete(id);
            if (ok) JsonUtil.ok(res, "Producto eliminado");
            else JsonUtil.error(res, 404, "Producto no encontrado");
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al eliminar: " + e.getMessage());
        }
    }
}
