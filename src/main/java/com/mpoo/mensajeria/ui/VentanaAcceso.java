package com.mpoo.mensajeria.ui;

import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

public class VentanaAcceso extends JFrame {

    private final UsuarioContactoService servicio;
    private final Consumer<Usuario> alIngresar;

    private JTextField campoUsuario;
    private JTextField campoNombre;
    private JTextField campoNuevoUsuario;
    private JTextField campoTelefono;

    public VentanaAcceso(
            UsuarioContactoService servicio,
            Consumer<Usuario> alIngresar) {

        this.servicio = servicio;
        this.alIngresar = alIngresar;

        configurarVentana();
        crearInterfaz();
    }

    private void configurarVentana() {
        setTitle("Mensajería | Acceso");
        setSize(440, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void crearInterfaz() {
        JPanel principal = new JPanel(new BorderLayout(10, 15));
        principal.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        principal.setBackground(new Color(245, 247, 250));

        JLabel titulo = new JLabel("MENSAJERÍA", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(new Color(40, 70, 110));

        JLabel subtitulo = new JLabel(
                "Bienvenido. Ingresa o crea tu cuenta.",
                SwingConstants.CENTER
        );

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(subtitulo);

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("Iniciar sesión", crearPanelLogin());
        pestañas.addTab("Registrarse", crearPanelRegistro());

        principal.add(encabezado, BorderLayout.NORTH);
        principal.add(pestañas, BorderLayout.CENTER);

        add(principal);
    }

    private JPanel crearPanelLogin() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));

        panel.add(new JLabel("Nombre de usuario:"));

        campoUsuario = new JTextField();
        panel.add(campoUsuario);

        JButton botonIngresar = new JButton("Ingresar");
        botonIngresar.addActionListener(e -> iniciarSesion());

        panel.add(botonIngresar);
        panel.add(new JLabel("Ingresa con tu nombre de usuario registrado."));

        return panel;
    }

    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new GridLayout(8, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        panel.add(new JLabel("Nombre completo:"));
        campoNombre = new JTextField();
        panel.add(campoNombre);

        panel.add(new JLabel("Nombre de usuario:"));
        campoNuevoUsuario = new JTextField();
        panel.add(campoNuevoUsuario);

        panel.add(new JLabel("Teléfono:"));
        campoTelefono = new JTextField();
        panel.add(campoTelefono);

        JButton botonRegistrar = new JButton("Crear cuenta");
        botonRegistrar.addActionListener(e -> registrarUsuario());
        panel.add(botonRegistrar);

        panel.add(new JLabel("Todos los campos son obligatorios."));

        return panel;
    }

    private void iniciarSesion() {
        try {
            String nombreUsuario = campoUsuario.getText().trim();

            if (nombreUsuario.isEmpty()) {
                mostrarError("Escribe tu nombre de usuario.");
                return;
            }

            Usuario usuario =
                    servicio.buscarUsuarioPorNombreUsuario(nombreUsuario);

            JOptionPane.showMessageDialog(
                    this,
                    "¡Bienvenido, " + usuario.getNombre() + "!",
                    "Acceso correcto",
                    JOptionPane.INFORMATION_MESSAGE
            );

            alIngresar.accept(usuario);
            dispose();

        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void registrarUsuario() {
        try {
            String nombre = campoNombre.getText().trim();
            String nombreUsuario = campoNuevoUsuario.getText().trim();
            String telefono = campoTelefono.getText().trim();

            if (nombre.isEmpty()
                    || nombreUsuario.isEmpty()
                    || telefono.isEmpty()) {
                mostrarError("Completa todos los campos.");
                return;
            }

            Usuario usuario = servicio.registrarUsuario(
                    nombre,
                    nombreUsuario,
                    telefono
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Tu cuenta se creó correctamente.",
                    "Registro exitoso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            alIngresar.accept(usuario);
            dispose();

        } catch (RuntimeException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Aviso",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
