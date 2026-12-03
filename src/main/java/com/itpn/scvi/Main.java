package com.itpn.scvi;

import com.formdev.flatlaf.FlatLightLaf;
import com.itpn.scvi.vista.LoginView;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(new FlatLightLaf());


            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Component.focusColor", new java.awt.Color(0x1B396A));
        } catch (Exception ex) {
            System.err.println("Error al iniciar el tema visual.");
        }


        SwingUtilities.invokeLater(() -> {
            LoginView ventanaLogin = new LoginView();
            vengittanaLogin.setVisible(true);
        });
    }


}