package com.mpoo.mensajeria.ui;

import com.mpoo.mensajeria.domain.Contacto;
import com.mpoo.mensajeria.domain.Usuario;
import com.mpoo.mensajeria.service.UsuarioContactoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private final UsuarioContactoService servicio;
    private final Usuario usuarioActual;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenido = new JPanel(cardLayout);

    private JLabel etiquetaBienvenida;
    private JLabel etiquetaNombre;
    private JLabel etiquetaUsuario;
    private JLabel etiquetaTelefono;

    private JTable tablaContactos;
    private DefaultTableModel modeloContactos;

    public VentanaPrincipal(
            UsuarioContactoService servicio,
            Usuario usuarioActual) {

        this.servicio = servicio;
        this.usuarioActual = usuarioActual;

        configurarVentana();
        crearInterfaz();
        actualizarContactos();
    }

    private void configurarVentana() {
        setTitle("Mensajería | " + usuarioActual.getNombreUsuario());
        setSize(950, 600);
        setMinimumSize(new Dimension(800, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    private void crearInterfaz() {
        setLayout(new BorderLayout());

        JPanel barraLateral = new JPanel();
        barraLateral.setBackground(new Color(35, 48, 68));
        barraLateral.setPreferredSize(new Dimension(190, 0));
        barraLateral.setLayout(new BoxLayout(barraLateral, BoxLayout.Y_AXIS));
        barraLateral.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 20, 15)
        );

        JLabel titulo = new JLabel("MENSAJERÍA");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 19));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usuario = new JLabel("@" + usuarioActual.getNombreUsuario());
        usuario.setForeground(new Color(190, 205, 220));
        usuario.setAlignmentX(Component.CENTER_ALIGNMENT);

        barraLateral.add(titulo);
        barraLateral.add(Box.createVerticalStrut(8));
        barraLateral.add(usuario);
        barraLateral.add(Box.createVerticalStrut(35));

        JButton botonInicio = crearBotonLateral("Mi perfil");
        JButton botonContactos = crearBotonLateral("Contactos");

        botonInicio.addActionListener(e -> {
            actualizarPerfil();
            cardLayout.show(contenido, "perfil");
        });

        botonContactos.addActionListener(e -> {
            actualizarContactos();
            cardLayout.show(contenido, "contactos");
        });

        barraLateral.add(botonInicio);
        barraLateral.add(Box.createVerticalStrut(10));
        barraLateral.add(botonContactos);

        barraLateral.add(Box.createVerticalGlue());

        JButton botonSalir = crearBotonLateral("Cerrar sesión");
        botonSalir.addActionListener(e -> cerrarSesion());
        barraLateral.add(botonSalir);

        contenido.add(crearPanelPerfil(), "perfil");
        contenido.add(crearPanelContactos(), "contactos");

        add(barraLateral, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);

        actualizarPerfil();
        cardLayout.show(contenido, "perfil");
    }

    private JButton crearBotonLateral(String texto) {
        JButton boton = new JButton(texto);
        boton.setAlignmentX(Component.CENTER_ALIGNMENT);
        boton.setMaximumSize(new Dimension(160, 42));
        boton.setFocusPainted(false);
        boton.setBackground(new Color(55, 72, 96));
        boton.setForeground(Color.WHITE);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private JPanel crearPanelPerfil() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        panel.setBackground(new Color(245, 247, 250));

        etiquetaBienvenida = new JLabel();
        etiquetaBienvenida.setFont(new Font("Arial", Font.BOLD, 27));

        JLabel descripcion = new JLabel(
                "Información de tu cuenta"
        );
        descripcion.setFont(new Font("Arial", Font.PLAIN, 15));
        descripcion.setForeground(Color.GRAY);

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setOpaque(false);
        encabezado.add(etiquetaBienvenida);
        encabezado.add(descripcion);

        JPanel tarjeta = new JPanel(new GridLayout(3, 1, 12, 12));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 232)
                        ),
                        BorderFactory.createEmptyBorder(25, 25, 25, 25)
                )
        );

        etiquetaNombre = new JLabel();
        etiquetaUsuario = new JLabel();
        etiquetaTelefono = new JLabel();

        tarjeta.add(etiquetaNombre);
        tarjeta.add(etiquetaUsuario);
        tarjeta.add(etiquetaTelefono);

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(tarjeta, BorderLayout.CENTER);

        return panel;
    }

    private void actualizarPerfil() {
        etiquetaBienvenida.setText(
                "Hola, " + usuarioActual.getNombre()
        );

        etiquetaNombre.setText(
                "Nombre: " + usuarioActual.getNombre()
        );

        etiquetaUsuario.setText(
                "Nombre de usuario: @" + usuarioActual.getNombreUsuario()
        );

        etiquetaTelefono.setText(
                "Teléfono: " + usuarioActual.getTelefono()
        );
    }

    private JPanel crearPanelContactos() {
        JPanel panel = new JPanel(new BorderLayout(12, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        panel.setBackground(new Color(245, 247, 250));

        JLabel titulo = new JLabel("Mis contactos");
        titulo.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel descripcion = new JLabel(
                "Administra las personas de tu agenda."
        );

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(descripcion);

        modeloContactos = new DefaultTableModel(
                new Object[]{
                        "ID", "Nombre", "Usuario",
                        "Teléfono", "Fijado", "Grupos"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaContactos = new JTable(modeloContactos);
        tablaContactos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tablaContactos.setRowHeight(27);
        tablaContactos.setAutoCreateRowSorter(true);

        JScrollPane desplazamiento = new JScrollPane(tablaContactos);

        JPanel acciones = new JPanel(
                new GridLayout(2, 3, 8, 8)
        );
        acciones.setOpaque(false);

        JButton agregar = new JButton("Agregar contacto");
        JButton editar = new JButton("Editar nombre");
        JButton eliminar = new JButton("Eliminar");
        JButton fijar = new JButton("Fijar / desfijar");
        JButton agregarGrupo = new JButton("Agregar grupo");
        JButton quitarGrupo = new JButton("Quitar grupo");

        agregar.addActionListener(e -> agregarContacto());
        editar.addActionListener(e -> editarContacto());
        eliminar.addActionListener(e -> eliminarContacto());
        fijar.addActionListener(e -> cambiarFijado());
        agregarGrupo.addActionListener(e -> administrarGrupo(true));
        quitarGrupo.addActionListener(e -> administrarGrupo(false));

        acciones.add(agregar);
        acciones.add(editar);
        acciones.add(eliminar);
        acciones.add(fijar);
        acciones.add(agregarGrupo);
        acciones.add(quitarGrupo);

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(desplazamiento, BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);

        return panel;
    }

    private void actualizarContactos() {
        modeloContactos.setRowCount(0);

        List<Contacto> contactos =
                servicio.obtenerContactos(usuarioActual.getId());

        for (Contacto contacto : contactos) {
            Usuario persona = contacto.getUsuario();

            modeloContactos.addRow(new Object[]{
                    persona.getId(),
                    contacto.getNombrePersonalizado(),
                    persona.getNombreUsuario(),
                    persona.getTelefono(),
                    contacto.isFijado() ? "Sí" : "No",
                    String.join(", ", contacto.getGrupos())
            });
        }
    }

    private Long obtenerIdSeleccionado() {
        int fila = tablaContactos.getSelectedRow();

        if (fila == -1) {
            mostrarAviso("Selecciona un contacto de la tabla.");
            return null;
        }

        int filaModelo = tablaContactos.convertRowIndexToModel(fila);

        return ((Number) modeloContactos.getValueAt(
                filaModelo, 0
        )).longValue();
    }

    private void agregarContacto() {
        String nombreUsuario = JOptionPane.showInputDialog(
                this,
                "Escribe el nombre de usuario de la persona:"
        );

        if (nombreUsuario == null || nombreUsuario.isBlank()) {
            return;
        }

        try {
            Usuario persona =
                    servicio.buscarUsuarioPorNombreUsuario(
                            nombreUsuario.trim()
                    );

            String nombrePersonalizado = JOptionPane.showInputDialog(
                    this,
                    "¿Con qué nombre quieres guardar a esta persona?",
                    persona.getNombre()
            );

            if (nombrePersonalizado == null) {
                return;
            }

            servicio.agregarContacto(
                    usuarioActual.getId(),
                    persona.getId(),
                    nombrePersonalizado
            );

            actualizarContactos();
            mostrarExito("Contacto agregado correctamente.");

        } catch (RuntimeException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void editarContacto() {
        Long id = obtenerIdSeleccionado();

        if (id == null) {
            return;
        }

        try {
            Contacto contacto = servicio.buscarContacto(
                    usuarioActual.getId(), id
            );

            String nuevoNombre = JOptionPane.showInputDialog(
                    this,
                    "Nuevo nombre para el contacto:",
                    contacto.getNombrePersonalizado()
            );

            if (nuevoNombre == null) {
                return;
            }

            servicio.editarContacto(
                    usuarioActual.getId(), id, nuevoNombre
            );

            actualizarContactos();
            mostrarExito("Nombre actualizado.");

        } catch (RuntimeException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void eliminarContacto() {
        Long id = obtenerIdSeleccionado();

        if (id == null) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que quieres eliminar este contacto?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            servicio.eliminarContacto(usuarioActual.getId(), id);
            actualizarContactos();
            mostrarExito("Contacto eliminado.");

        } catch (RuntimeException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void cambiarFijado() {
        Long id = obtenerIdSeleccionado();

        if (id == null) {
            return;
        }

        try {
            Contacto contacto = servicio.buscarContacto(
                    usuarioActual.getId(), id
            );

            if (contacto.isFijado()) {
                servicio.desfijarContacto(usuarioActual.getId(), id);
            } else {
                servicio.fijarContacto(usuarioActual.getId(), id);
            }

            actualizarContactos();

        } catch (RuntimeException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void administrarGrupo(boolean agregar) {
        Long id = obtenerIdSeleccionado();

        if (id == null) {
            return;
        }

        String nombreGrupo = JOptionPane.showInputDialog(
                this,
                agregar
                        ? "Nombre del grupo que quieres agregar:"
                        : "Nombre del grupo que quieres quitar:"
        );

        if (nombreGrupo == null || nombreGrupo.isBlank()) {
            return;
        }

        try {
            if (agregar) {
                servicio.agregarGrupoContacto(
                        usuarioActual.getId(), id, nombreGrupo
                );
                mostrarExito("Grupo agregado.");
            } else {
                servicio.eliminarGrupoContacto(
                        usuarioActual.getId(), id, nombreGrupo
                );
                mostrarExito("Grupo eliminado.");
            }

            actualizarContactos();

        } catch (RuntimeException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void cerrarSesion() {
        int respuesta = JOptionPane.showConfirmDialog(
                this,
                "¿Quieres cerrar sesión?",
                "Cerrar sesión",
                JOptionPane.YES_NO_OPTION
        );

        if (respuesta == JOptionPane.YES_OPTION) {
            dispose();

            VentanaAcceso acceso = new VentanaAcceso(
                    servicio,
                    usuario -> new VentanaPrincipal(
                            servicio, usuario
                    ).setVisible(true)
            );

            acceso.setVisible(true);
        }
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Aviso",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Operación exitosa",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
