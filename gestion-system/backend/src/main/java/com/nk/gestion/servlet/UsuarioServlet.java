package com.nk.gestion.servlet;

import com.google.gson.Gson;
import com.nk.gestion.dao.UsuarioDAO;
import com.nk.gestion.model.Usuario;
import com.nk.gestion.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/usuarios/*")
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO dao = new UsuarioDAO();
    private final Gson gson = JsonUtil.getGson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            JsonUtil.send(res, dao.findAll());
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error DB: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        String path = req.getPathInfo();
        // POST /api/usuarios/login
        if ("/login".equals(path)) {
            handleLogin(req, res);
            return;
        }
        try {
            Usuario u = gson.fromJson(req.getReader(), Usuario.class);
            int id = dao.save(u);
            Map<String, Object> r = new HashMap<>();
            r.put("success", true); r.put("id", id); r.put("message", "Usuario creado");
            JsonUtil.send(res, r);
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error al crear usuario: " + e.getMessage());
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Usuario u = gson.fromJson(req.getReader(), Usuario.class);
            boolean ok = dao.update(u);
            if (ok) JsonUtil.ok(res, "Usuario actualizado");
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
            if (ok) JsonUtil.ok(res, "Usuario desactivado");
            else JsonUtil.error(res, 404, "No encontrado");
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error: " + e.getMessage());
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try {
            Map<?,?> body = gson.fromJson(req.getReader(), Map.class);
            String email = (String) body.get("email");
            String pass  = (String) body.get("password");
            Usuario u = dao.login(email, pass);
            if (u == null) {
                JsonUtil.error(res, 401, "Credenciales incorrectas");
            } else {
                Map<String, Object> r = new HashMap<>();
                r.put("success", true);
                r.put("usuario", u);
                JsonUtil.send(res, r);
            }
        } catch (SQLException e) {
            JsonUtil.error(res, 500, "Error de autenticación: " + e.getMessage());
        }
    }
}
