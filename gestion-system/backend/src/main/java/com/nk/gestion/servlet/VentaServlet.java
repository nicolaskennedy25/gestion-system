package com.nk.gestion.servlet;

import com.google.gson.Gson;
import com.nk.gestion.dao.VentaDAO;
import com.nk.gestion.model.Venta;
import com.nk.gestion.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/ventas/*")
public class VentaServlet extends HttpServlet {

    private final VentaDAO dao = new VentaDAO();
    private final Gson gson = JsonUtil.getGson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
            if (path == null || path.equals("/")) {
                JsonUtil.send(res, dao.findAll());
            } else {
                int id = Integer.parseInt(path.substring(1));
                Venta v = dao.findById(id);
                if (v == null) JsonUtil.error(res, 404, "Venta no encontrada");
                else JsonUtil.send(res, v);
            }
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error DB: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Venta v = gson.fromJson(req.getReader(), Venta.class);
            int id = dao.save(v);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true); r.put("id", id); r.put("message", "Venta registrada");
            JsonUtil.send(res, r);
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al registrar venta: " + e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
            int id = Integer.parseInt(path.substring(1));
            boolean ok = dao.anular(id);
            if (ok) JsonUtil.ok(res, "Venta anulada");
            else JsonUtil.error(res, 404, "Venta no encontrada");
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al anular: " + e.getMessage());
        }
    }
}
