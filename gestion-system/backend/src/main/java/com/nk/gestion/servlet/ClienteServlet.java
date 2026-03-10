package com.nk.gestion.servlet;

import com.google.gson.Gson;
import com.nk.gestion.dao.ClienteDAO;
import com.nk.gestion.model.Cliente;
import com.nk.gestion.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/clientes/*")
public class ClienteServlet extends HttpServlet {

    private final ClienteDAO dao = new ClienteDAO();
    private final Gson gson = JsonUtil.getGson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        try {
            if (path == null || path.equals("/")) {
                JsonUtil.send(res, dao.findAll());
            } else {
                int id = Integer.parseInt(path.substring(1));
                Cliente c = dao.findById(id);
                if (c == null) JsonUtil.error(res, 404, "Cliente no encontrado");
                else JsonUtil.send(res, c);
            }
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error DB: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Cliente c = gson.fromJson(req.getReader(), Cliente.class);
            int id = dao.save(c);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true); r.put("id", id); r.put("message", "Cliente creado");
            JsonUtil.send(res, r);
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al crear cliente: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Cliente c = gson.fromJson(req.getReader(), Cliente.class);
            boolean ok = dao.update(c);
            if (ok) JsonUtil.ok(res, "Cliente actualizado");
            else JsonUtil.error(res, 404, "No encontrado");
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
            if (ok) JsonUtil.ok(res, "Cliente eliminado");
            else JsonUtil.error(res, 404, "No encontrado");
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al eliminar: " + e.getMessage());
        }
    }
}
