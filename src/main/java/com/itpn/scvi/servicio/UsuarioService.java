package com.itpn.scvi.servicio;

import com.itpn.scvi.dao.UsuarioDAO;
import com.itpn.scvi.modelo.Usuario;

public class UsuarioService {
    private final UsuarioDAO usuarioDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public Usuario autenticar(int idUsuario, String contrasena) {
        if (idUsuario <= 0 || contrasena == null || contrasena.isEmpty()) {
            return null;
        }
        return usuarioDAO.login(idUsuario, contrasena);
    }
}