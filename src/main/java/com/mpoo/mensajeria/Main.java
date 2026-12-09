package com.mpoo.mensajeria;

import com.mpoo.mensajeria.repository.UsuarioRepositoryMemoria;
import com.mpoo.mensajeria.service.UsuarioContactoService;
import com.mpoo.mensajeria.ui.VentanaAcceso;
import com.mpoo.mensajeria.ui.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                System.err.println(
                        "No se pudo aplicar el estilo del sistema."
                );
            }

            UsuarioContactoService servicio =
                    new UsuarioContactoService(
                            new UsuarioRepositoryMemoria()
                    );

            VentanaAcceso acceso = new VentanaAcceso(
                    servicio,
                    usuario -> new VentanaPrincipal(
                            servicio,
                            usuario
                    ).setVisible(true)
            );

            acceso.setVisible(true);
        });
    }
}
