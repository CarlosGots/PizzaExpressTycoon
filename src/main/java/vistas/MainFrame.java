package com.mycompany.pizzaexpresstycoon.vistas;

import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import com.mycompany.pizzaexpresstycoon.dao.PartidaDAO;
import com.mycompany.pizzaexpresstycoon.dao.PedidoDAO;
import com.mycompany.pizzaexpresstycoon.dao.ProductoDAO;
import com.mycompany.pizzaexpresstycoon.modelos.Partida;
import com.mycompany.pizzaexpresstycoon.modelos.Producto;
import com.mycompany.pizzaexpresstycoon.modelos.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;

public class MainFrame extends JFrame {

    private Usuario usuario;
    private JPanel contentPanel;
    private ScheduledExecutorService scheduler;
    private int tiempoRestante = 180;
    private int nivelActual = 1;
    private int pedidosCompletados = 0;
    private int puntajeActual = 0;
    private AtomicInteger pedidosActivos = new AtomicInteger(0);
    private JLabel lblTiempo, lblNivel, lblPuntaje, lblPedidosActivos;
    private JPanel panelPedidos;
    private int idPartidaActual = -1;

    private static final int PARTIDA_DURACION_SEG = 180;
    private static final int MAX_PEDIDOS_ACTIVOS = 5;
    private static final int GENERACION_BASE_SEG = 15;

    public MainFrame(Usuario usuario) {
        this.usuario = usuario;
        initUI();
        showMainForRole(usuario);
    }

   private void initUI() {
    setTitle("Pizza Express Tycoon");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setSize(1000, 700);
    setLocationRelativeTo(null);

    JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
    topBar.setBackground(new Color(15, 15, 15));
    topBar.add(crearBotonCerrarSesion());

    contentPanel = new JPanel(new BorderLayout());

    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.add(topBar, BorderLayout.NORTH);
    wrapper.add(contentPanel, BorderLayout.CENTER);
    setContentPane(wrapper);
}

    public void showMainForRole(Usuario usuario) {
        String rol = usuario.getNombreRol();
        contentPanel.removeAll();
        switch (rol) {
            case "jugador":
                contentPanel.add(createGamePanel(usuario), BorderLayout.CENTER);
                break;
            case "admin_tienda":
                contentPanel.add(createStoreDashboardPanel(usuario), BorderLayout.CENTER);
                break;
            case "superadmin":
                contentPanel.add(createGlobalAdminPanel(usuario), BorderLayout.CENTER);
                break;
            default:
                contentPanel.add(createDefaultPanel(), BorderLayout.CENTER);
                break;
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

   private JPanel createGamePanel(Usuario usuario) {
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(new Color(35, 35, 35));

    JPanel header = new JPanel(new GridLayout(1, 4));
    header.setBackground(new Color(25, 25, 25));
    header.setPreferredSize(new Dimension(0, 60));

    lblTiempo = new JLabel("Tiempo: 3:00", SwingConstants.CENTER);
    lblNivel = new JLabel("Nivel: 1", SwingConstants.CENTER);
    lblPuntaje = new JLabel("Puntaje: 0", SwingConstants.CENTER);
    lblPedidosActivos = new JLabel("Pedidos: 0/5", SwingConstants.CENTER);

    for (JLabel lbl : new JLabel[]{lblTiempo, lblNivel, lblPuntaje, lblPedidosActivos}) {
        lbl.setForeground(Color.ORANGE);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        header.add(lbl);
    }

    panelPedidos = new JPanel();
    panelPedidos.setLayout(new BoxLayout(panelPedidos, BoxLayout.Y_AXIS));
    panelPedidos.setBackground(new Color(45, 45, 45));
    JScrollPane scroll = new JScrollPane(panelPedidos);

    JPanel footer = new JPanel();
    footer.setBackground(new Color(25, 25, 25));
    JButton btnIniciar = new JButton("INICIAR PARTIDA");
    btnIniciar.setBackground(Color.ORANGE);
    btnIniciar.setForeground(Color.BLACK);
    btnIniciar.setFont(new Font("Arial", Font.BOLD, 16));
    btnIniciar.setPreferredSize(new Dimension(200, 45));

    btnIniciar.addActionListener(e -> {
        int idSucursalElegida = elegirSucursal();
        btnIniciar.setEnabled(false);
        Usuario usuarioConSucursal = new Usuario();
        usuarioConSucursal.setIdUsuario(usuario.getIdUsuario());
        usuarioConSucursal.setNombre(usuario.getNombre());
        usuarioConSucursal.setUsername(usuario.getUsername());
        usuarioConSucursal.setNombreRol(usuario.getNombreRol());
        usuarioConSucursal.setIdSucursal(idSucursalElegida);
        iniciarPartida(usuarioConSucursal);
    });

    footer.add(btnIniciar);
    JButton btnRanking = new JButton("Ver Ranking");
btnRanking.setBackground(new Color(60, 60, 60));
btnRanking.setForeground(Color.WHITE);
btnRanking.setFont(new Font("Arial", Font.BOLD, 14));
btnRanking.setPreferredSize(new Dimension(150, 45));
btnRanking.addActionListener(e -> {
    JDialog dialog = new JDialog();
    dialog.setTitle("Ranking de Jugadores");
    dialog.setSize(500, 400);
    dialog.setLocationRelativeTo(null);
    dialog.add(crearPanelRanking());
    dialog.setVisible(true);
});

footer.add(btnRanking);
    mainPanel.add(header, BorderLayout.NORTH);
    mainPanel.add(scroll, BorderLayout.CENTER);
    mainPanel.add(footer, BorderLayout.SOUTH);
    return mainPanel;
    
    
}

    private void iniciarPartida(Usuario usuario) {
        Partida partida = new Partida();
        partida.setIdUsuario(usuario.getIdUsuario());
        partida.setIdSucursal(usuario.getIdSucursal());
        partida.setNivelAlcanzado(1);
        PartidaDAO partidaDAO = new PartidaDAO();
        idPartidaActual = partidaDAO.insertar(partida);

        tiempoRestante = PARTIDA_DURACION_SEG;
        nivelActual = 1;
        pedidosCompletados = 0;
        puntajeActual = 0;
        pedidosActivos.set(0);

        scheduler = Executors.newScheduledThreadPool(4);

        scheduler.scheduleAtFixedRate(() -> {
            tiempoRestante--;
            int min = tiempoRestante / 60;
            int seg = tiempoRestante % 60;
            SwingUtilities.invokeLater(() ->
                lblTiempo.setText(String.format("Tiempo: %d:%02d", min, seg)));
            if (tiempoRestante <= 0) {
                SwingUtilities.invokeLater(() -> finalizarPartida(usuario));
            }
        }, 1, 1, TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(() -> {
            if (pedidosActivos.get() < MAX_PEDIDOS_ACTIVOS && tiempoRestante > 0) {
                SwingUtilities.invokeLater(() -> generarPedido(usuario));
            }
        }, 3, GENERACION_BASE_SEG, TimeUnit.SECONDS);
    }

    private void generarPedido(Usuario usuario) {
        ProductoDAO productoDAO = new ProductoDAO();
        List<Producto> productos = productoDAO.obtenerActivosPorSucursal(usuario.getIdSucursal());
        if (productos.isEmpty()) return;

        Producto productoAleatorio = productos.get(new Random().nextInt(productos.size()));
        int tiempoLimite = obtenerTiempoNivel();

        PedidoDAO pedidoDAO = new PedidoDAO();
        int idPedido;
        try {
            idPedido = pedidoDAO.crearPedido(idPartidaActual, usuario.getIdUsuario(), "RECIBIDA", tiempoLimite);
            pedidoDAO.agregarDetalle(idPedido, productoAleatorio.getIdProducto(), 1, productoAleatorio.getPrecio());
        } catch (SQLException e) {
            System.out.println("Error creando pedido: " + e.getMessage());
            return;
        }

        pedidosActivos.incrementAndGet();
        agregarTarjetaPedido(idPedido, productoAleatorio.getNombreProducto(), tiempoLimite, usuario);
        actualizarContadorPedidos();
    }

    private int obtenerTiempoNivel() {
        switch (nivelActual) {
            case 2: return 50;
            case 3: return 40;
            default: return 60;
        }
    }

  private void agregarTarjetaPedido(int idPedido, String nombreProducto, int tiempoLimite, Usuario usuario) {
    JPanel tarjeta = new JPanel(new BorderLayout());
    tarjeta.setBackground(new Color(60, 60, 60));
    tarjeta.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

    JLabel lblInfo = new JLabel("Pedido #" + idPedido + " - " + nombreProducto);
    lblInfo.setForeground(Color.WHITE);
    lblInfo.setFont(new Font("Arial", Font.BOLD, 14));

    JLabel lblEstado = new JLabel("Estado: RECIBIDA");
    lblEstado.setForeground(Color.CYAN);

    JLabel lblTimer = new JLabel("Tiempo: " + tiempoLimite + "s");
    lblTimer.setForeground(Color.GREEN);

    JLabel lblCooldown = new JLabel("");
    lblCooldown.setForeground(Color.YELLOW);
    lblCooldown.setFont(new Font("Arial", Font.BOLD, 12));

    JPanel infoPanel = new JPanel(new GridLayout(4, 1));
    infoPanel.setBackground(new Color(60, 60, 60));
    infoPanel.add(lblInfo);
    infoPanel.add(lblEstado);
    infoPanel.add(lblTimer);
    infoPanel.add(lblCooldown);

    JPanel botonesPanel = new JPanel();
    botonesPanel.setBackground(new Color(60, 60, 60));

    JButton btnAvanzar = new JButton("Avanzar");
    JButton btnCancelar = new JButton("Cancelar");
    btnAvanzar.setBackground(Color.ORANGE);
    btnCancelar.setBackground(new Color(180, 50, 50));
    btnCancelar.setForeground(Color.WHITE);

    String[] estados = {"RECIBIDA", "PREPARANDO", "EN_HORNO", "ENTREGADA"};
    AtomicInteger estadoIdx = new AtomicInteger(0);
    long[] tiempoInicio = {System.currentTimeMillis()};

    // Cooldowns segun nivel
    int cooldownPreparando = nivelActual == 3 ? 8 : nivelActual == 2 ? 12 : 15;
    int cooldownHorno = nivelActual == 3 ? 6 : nivelActual == 2 ? 8 : 10;

    // Temporizador del pedido
    Timer timerPedido = new Timer(1000, null);
    int[] segundosRestantes = {tiempoLimite};
    timerPedido.addActionListener(e -> {
        segundosRestantes[0]--;
        lblTimer.setText("Tiempo: " + segundosRestantes[0] + "s");
        if (segundosRestantes[0] <= 10) lblTimer.setForeground(Color.RED);
        if (segundosRestantes[0] <= 0) {
            timerPedido.stop();
            try {
                new PedidoDAO().actualizarEstadoConHistorial(idPedido, "NO_ENTREGADO");
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            puntajeActual -= 50;
            pedidosActivos.decrementAndGet();
            actualizarContadorPedidos();
            actualizarPuntaje();
            // Mostrar NO_ENTREGADO antes de desaparecer
            tarjeta.setBackground(new Color(150, 0, 0));
            lblEstado.setForeground(Color.WHITE);
            lblEstado.setText("Estado: NO_ENTREGADO");
            btnAvanzar.setEnabled(false);
            btnCancelar.setEnabled(false);
            Timer remover = new Timer(2000, ev -> {
                panelPedidos.remove(tarjeta);
                panelPedidos.revalidate();
                panelPedidos.repaint();
            });
            remover.setRepeats(false);
            remover.start();
        }
    });
    timerPedido.start();

    btnAvanzar.addActionListener(e -> {
        int idx = estadoIdx.get();
        if (idx >= estados.length - 1) return;

        // RECIBIDA -> PREPARANDO: inmediato
        if (idx == 0) {
            estadoIdx.set(1);
            try {
                new PedidoDAO().actualizarEstadoConHistorial(idPedido, "PREPARANDO");
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            lblEstado.setText("Estado: PREPARANDO");
            // Iniciar cooldown para ir a EN_HORNO
            btnAvanzar.setEnabled(false);
            int[] cd = {cooldownPreparando};
            lblCooldown.setText("Listo en: " + cd[0] + "s");
            Timer cdTimer = new Timer(1000, null);
            cdTimer.addActionListener(ce -> {
                cd[0]--;
                if (cd[0] <= 0) {
                    cdTimer.stop();
                    lblCooldown.setText("");
                    btnAvanzar.setEnabled(true);
                } else {
                    lblCooldown.setText("Listo en: " + cd[0] + "s");
                }
            });
            cdTimer.start();
            return;
        }

        // PREPARANDO -> EN_HORNO
        if (idx == 1) {
            estadoIdx.set(2);
            try {
                new PedidoDAO().actualizarEstadoConHistorial(idPedido, "EN_HORNO");
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            lblEstado.setText("Estado: EN_HORNO");
            // Iniciar cooldown para ir a ENTREGADA
            btnAvanzar.setEnabled(false);
            int[] cd = {cooldownHorno};
            lblCooldown.setText("Listo en: " + cd[0] + "s");
            Timer cdTimer = new Timer(1000, null);
            cdTimer.addActionListener(ce -> {
                cd[0]--;
                if (cd[0] <= 0) {
                    cdTimer.stop();
                    lblCooldown.setText("");
                    btnAvanzar.setEnabled(true);
                } else {
                    lblCooldown.setText("Listo en: " + cd[0] + "s");
                }
            });
            cdTimer.start();
            return;
        }

        // EN_HORNO -> ENTREGADA: inmediato
        if (idx == 2) {
            estadoIdx.set(3);
            try {
                new PedidoDAO().actualizarEstadoConHistorial(idPedido, "ENTREGADA");
            } catch (SQLException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            lblEstado.setText("Estado: ENTREGADA");
            timerPedido.stop();
            btnAvanzar.setEnabled(false);
            btnCancelar.setEnabled(false);
            puntajeActual += 100;
            long tiempoUsado = (System.currentTimeMillis() - tiempoInicio[0]) / 1000;
            if (tiempoUsado <= tiempoLimite / 2) puntajeActual += 50;
            pedidosCompletados++;
            verificarSubidaNivel();
            pedidosActivos.decrementAndGet();
            actualizarContadorPedidos();
            actualizarPuntaje();
            tarjeta.setBackground(new Color(30, 100, 30));
            Timer remover = new Timer(2000, ev -> {
                panelPedidos.remove(tarjeta);
                panelPedidos.revalidate();
                panelPedidos.repaint();
            });
            remover.setRepeats(false);
            remover.start();
        }
    });

    btnCancelar.addActionListener(e -> {
        int idx = estadoIdx.get();
        if (idx >= 2) {
            JOptionPane.showMessageDialog(null, "Solo puedes cancelar en RECIBIDA o PREPARANDO.");
            return;
        }
        timerPedido.stop();
        try {
            new PedidoDAO().actualizarEstadoConHistorial(idPedido, "CANCELADA");
        } catch (SQLException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
        puntajeActual -= 30;
        pedidosActivos.decrementAndGet();
        actualizarContadorPedidos();
        actualizarPuntaje();
        tarjeta.setBackground(new Color(100, 50, 0));
        lblEstado.setText("Estado: CANCELADA");
        btnAvanzar.setEnabled(false);
        btnCancelar.setEnabled(false);
        Timer remover = new Timer(2000, ev -> {
            panelPedidos.remove(tarjeta);
            panelPedidos.revalidate();
            panelPedidos.repaint();
        });
        remover.setRepeats(false);
        remover.start();
    });

    botonesPanel.add(btnAvanzar);
    botonesPanel.add(btnCancelar);
    tarjeta.add(infoPanel, BorderLayout.CENTER);
    tarjeta.add(botonesPanel, BorderLayout.EAST);
    panelPedidos.add(tarjeta);
    panelPedidos.add(Box.createVerticalStrut(5));
    panelPedidos.revalidate();
    panelPedidos.repaint();
}

    private void verificarSubidaNivel() {
        if (pedidosCompletados >= 10 && nivelActual < 3) {
            nivelActual = 3;
        } else if (pedidosCompletados >= 5 && nivelActual < 2) {
            nivelActual = 2;
        }
        lblNivel.setText("Nivel: " + nivelActual);
    }

    private void actualizarContadorPedidos() {
        SwingUtilities.invokeLater(() ->
            lblPedidosActivos.setText("Pedidos: " + pedidosActivos.get() + "/5"));
    }

    private void actualizarPuntaje() {
        SwingUtilities.invokeLater(() ->
            lblPuntaje.setText("Puntaje: " + puntajeActual));
    }

    private void finalizarPartida(Usuario usuario) {
    if (scheduler != null) scheduler.shutdownNow();

    // Marcar pedidos activos restantes como NO_ENTREGADO
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(
             "UPDATE pedidos SET estado = 'NO_ENTREGADO' WHERE id_partida = ? " +
             "AND estado IN ('RECIBIDA', 'PREPARANDO', 'EN_HORNO')")) {
        ps.setInt(1, idPartidaActual);
        ps.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Error cerrando pedidos: " + e.getMessage());
    }

    PartidaDAO partidaDAO = new PartidaDAO();
    partidaDAO.finalizar(idPartidaActual, nivelActual);

    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(
             "INSERT INTO puntajes (id_partida, puntaje_total) VALUES (?, ?)")) {
        ps.setInt(1, idPartidaActual);
        ps.setInt(2, puntajeActual);
        ps.executeUpdate();
    } catch (SQLException e) {
        System.out.println("Error guardando puntaje: " + e.getMessage());
    }

    JOptionPane.showMessageDialog(null,
        "Partida finalizada!\nPuntaje: " + puntajeActual +
        "\nNivel alcanzado: " + nivelActual +
        "\nPedidos completados: " + pedidosCompletados,
        "Fin de Partida", JOptionPane.INFORMATION_MESSAGE);

    panelPedidos.removeAll();
    panelPedidos.revalidate();
    panelPedidos.repaint();
}

    private JPanel createStoreDashboardPanel(Usuario usuario) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(35, 35, 35));

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(25, 25, 25));
        menuPanel.setPreferredSize(new Dimension(200, 0));

        JLabel lblMenu = new JLabel("  MENU ADMIN");
        lblMenu.setForeground(Color.ORANGE);
        lblMenu.setFont(new Font("Arial", Font.BOLD, 14));
        lblMenu.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        menuPanel.add(lblMenu);

        JButton btnProductos = crearBotonMenu("Gestion Productos");
        JButton btnEstadisticas = crearBotonMenu("Estadisticas");
        JButton btnRanking = crearBotonMenu("Ranking");
        JButton btnExportar = crearBotonMenu("Exportar CSV");

        menuPanel.add(btnProductos);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnEstadisticas);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnRanking);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnExportar);

        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(new Color(45, 45, 45));
        JLabel lblBienvenido = new JLabel("Selecciona una opcion del menu", SwingConstants.CENTER);
        lblBienvenido.setForeground(Color.WHITE);
        contentArea.add(lblBienvenido, BorderLayout.CENTER);

        btnProductos.addActionListener(e -> {
            contentArea.removeAll();
            contentArea.add(crearPanelProductos(usuario), BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
        });
        btnEstadisticas.addActionListener(e -> {
            contentArea.removeAll();
            contentArea.add(crearPanelEstadisticas(usuario), BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
        });
        btnRanking.addActionListener(e -> {
            contentArea.removeAll();
            contentArea.add(crearPanelRanking(), BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
        });
        btnExportar.addActionListener(e -> exportarCSV(usuario));

        mainPanel.add(menuPanel, BorderLayout.WEST);
        mainPanel.add(contentArea, BorderLayout.CENTER);
        return mainPanel;
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(new Color(60, 60, 60));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(180, 40));
        return btn;
    }
    
    private JButton crearBotonCerrarSesion() {
    JButton btnCerrar = new JButton("Cerrar Sesion");
    btnCerrar.setBackground(new Color(180, 50, 50));
    btnCerrar.setForeground(Color.WHITE);
    btnCerrar.setFont(new Font("Arial", Font.BOLD, 12));
    btnCerrar.setFocusPainted(false);
    btnCerrar.addActionListener(e -> {
        if (scheduler != null) scheduler.shutdownNow();
        dispose();
        new LoginFrame().setVisible(true);
    });
    return btnCerrar;
}

    private JPanel crearPanelProductos(Usuario usuario) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(45, 45, 45));

        JLabel lbl = new JLabel("Gestion de Productos", SwingConstants.CENTER);
        lbl.setForeground(Color.ORANGE);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lbl, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre", "Precio", "Activo"};
        Object[][] datos = cargarProductos(usuario.getIdSucursal());
        JTable tabla = new JTable(datos, columnas);
        tabla.setBackground(new Color(55, 55, 55));
        tabla.setForeground(Color.WHITE);
        tabla.setGridColor(Color.GRAY);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel();
        botones.setBackground(new Color(45, 45, 45));
        JButton btnAgregar = new JButton("Agregar Producto");
        JButton btnDesactivar = new JButton("Activar/Desactivar");
        btnAgregar.setBackground(Color.ORANGE);
        btnDesactivar.setBackground(new Color(200, 100, 0));

        btnAgregar.addActionListener(e -> agregarProducto(usuario, tabla, datos, columnas));
        btnDesactivar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila == -1) {
                JOptionPane.showMessageDialog(panel, "Selecciona un producto primero.");
                return;
            }
            int idProducto = (int) tabla.getValueAt(fila, 0);
            boolean activo = tabla.getValueAt(fila, 3).equals("Si");
            new ProductoDAO().actualizarEstado(idProducto, !activo);
            JOptionPane.showMessageDialog(panel, "Estado actualizado.");
        });

        botones.add(btnAgregar);
        botones.add(btnDesactivar);
        panel.add(botones, BorderLayout.SOUTH);
        return panel;
    }

    private Object[][] cargarProductos(int idSucursal) {
        List<Producto> lista = new ProductoDAO().obtenerTodosPorSucursal(idSucursal);
        Object[][] datos = new Object[lista.size()][4];
        for (int i = 0; i < lista.size(); i++) {
            Producto p = lista.get(i);
            datos[i][0] = p.getIdProducto();
            datos[i][1] = p.getNombreProducto();
            datos[i][2] = p.getPrecio();
            datos[i][3] = p.isActivo() ? "Si" : "No";
        }
        return datos;
    }

    private void agregarProducto(Usuario usuario, JTable tabla, Object[][] datos, String[] columnas) {
        JTextField txtNombre = new JTextField();
        JTextField txtPrecio = new JTextField();
        Object[] fields = {"Nombre:", txtNombre, "Precio:", txtPrecio};
        int op = JOptionPane.showConfirmDialog(null, fields, "Nuevo Producto", JOptionPane.OK_CANCEL_OPTION);
        if (op == JOptionPane.OK_OPTION) {
            try {
                Producto p = new Producto();
                p.setNombreProducto(txtNombre.getText().trim());
                p.setPrecio(Double.parseDouble(txtPrecio.getText().trim()));
                p.setActivo(true);
                p.setIdSucursal(usuario.getIdSucursal());
                new ProductoDAO().insertar(p);
                JOptionPane.showMessageDialog(null, "Producto agregado.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Precio invalido.");
            }
        }
    }

    private JPanel crearPanelEstadisticas(Usuario usuario) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(45, 45, 45));

        JLabel lbl = new JLabel("Estadisticas de Sucursal", SwingConstants.CENTER);
        lbl.setForeground(Color.ORANGE);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lbl, BorderLayout.NORTH);

        String[] columnas = {"Sucursal", "Total Pedidos", "Total Ventas"};
        Object[][] datos = cargarEstadisticas(usuario.getIdSucursal());
        JTable tabla = new JTable(datos, columnas);
        tabla.setBackground(new Color(55, 55, 55));
        tabla.setForeground(Color.WHITE);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private Object[][] cargarEstadisticas(int idSucursal) {
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT nombre_sucursal, total_pedidos, total_ventas FROM vw_ventas_por_sucursal WHERE id_sucursal = ?")) {
            ps.setInt(1, idSucursal);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Object[][]{{rs.getString(1), rs.getInt(2), rs.getDouble(3)}};
            }
        } catch (SQLException e) {
            System.out.println("Error estadisticas: " + e.getMessage());
        }
        return new Object[][]{{"Sin datos", 0, 0}};
    }

    private JPanel crearPanelRanking() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(45, 45, 45));

        JLabel lbl = new JLabel("Ranking de Jugadores", SwingConstants.CENTER);
        lbl.setForeground(Color.ORANGE);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lbl, BorderLayout.NORTH);

        String[] columnas = {"Usuario", "Partidas", "Puntaje Promedio", "Puntaje Total"};
        JTable tabla = new JTable(cargarRanking(), columnas);
        tabla.setBackground(new Color(55, 55, 55));
        tabla.setForeground(Color.WHITE);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private Object[][] cargarRanking() {
        List<Object[]> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT username, partidas_jugadas, puntaje_promedio, puntaje_total FROM vw_ranking_jugadores");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3), rs.getInt(4)});
            }
        } catch (SQLException e) {
            System.out.println("Error ranking: " + e.getMessage());
        }
        return lista.toArray(new Object[0][]);
    }

    private void exportarCSV(Usuario usuario) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File("ranking.csv"));
        if (fc.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
            try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile())) {
                pw.println("Usuario,Partidas,Puntaje Promedio,Puntaje Total");
                for (Object[] fila : cargarRanking()) {
                    pw.println(fila[0] + "," + fila[1] + "," + fila[2] + "," + fila[3]);
                }
                JOptionPane.showMessageDialog(null, "CSV exportado correctamente.");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error exportando: " + e.getMessage());
            }
        }
    }

    private JPanel createGlobalAdminPanel(Usuario usuario) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(35, 35, 35));

        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(25, 25, 25));
        menuPanel.setPreferredSize(new Dimension(200, 0));

        JLabel lblMenu = new JLabel("  MENU SUPERADMIN");
        lblMenu.setForeground(Color.ORANGE);
        lblMenu.setFont(new Font("Arial", Font.BOLD, 14));
        lblMenu.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        menuPanel.add(lblMenu);

        JButton btnSucursales = crearBotonMenu("Sucursales");
        JButton btnUsuarios = crearBotonMenu("Registrar Usuario");
        JButton btnEstadisticas = crearBotonMenu("Estadisticas Globales");
        JButton btnRanking = crearBotonMenu("Ranking General");
        JButton btnTiempos = crearBotonMenu("Configurar Tiempos");

        menuPanel.add(btnSucursales);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnUsuarios);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnEstadisticas);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnRanking);
        menuPanel.add(Box.createVerticalStrut(10));
        menuPanel.add(btnTiempos);

        JPanel contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(new Color(45, 45, 45));
        JLabel lblBienvenido = new JLabel("Selecciona una opcion del menu", SwingConstants.CENTER);
        lblBienvenido.setForeground(Color.WHITE);
        contentArea.add(lblBienvenido, BorderLayout.CENTER);

        btnSucursales.addActionListener(e -> {
            contentArea.removeAll();
            contentArea.add(crearPanelSucursales(), BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
        });
      btnUsuarios.addActionListener(e -> {
    contentArea.removeAll();
    contentArea.add(crearPanelUsuarios(), BorderLayout.CENTER);
    contentArea.revalidate();
    contentArea.repaint();
});
        btnEstadisticas.addActionListener(e -> {
            contentArea.removeAll();
            contentArea.add(crearPanelEstadisticasGlobales(), BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
        });
        btnRanking.addActionListener(e -> {
            contentArea.removeAll();
            contentArea.add(crearPanelRanking(), BorderLayout.CENTER);
            contentArea.revalidate();
            contentArea.repaint();
        });
        btnTiempos.addActionListener(e -> configurarTiempos());

        mainPanel.add(menuPanel, BorderLayout.WEST);
        mainPanel.add(contentArea, BorderLayout.CENTER);
        return mainPanel;
        
        
    }

    private JPanel crearPanelSucursales() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(45, 45, 45));

    JLabel lbl = new JLabel("Gestion de Sucursales", SwingConstants.CENTER);
    lbl.setForeground(Color.ORANGE);
    lbl.setFont(new Font("Arial", Font.BOLD, 16));
    panel.add(lbl, BorderLayout.NORTH);

    String[] columnas = {"ID", "Nombre", "Direccion"};
    JTable tabla = new JTable(cargarSucursales(), columnas);
    tabla.setBackground(new Color(55, 55, 55));
    tabla.setForeground(Color.WHITE);
    tabla.setGridColor(Color.GRAY);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

    JPanel botones = new JPanel();
    botones.setBackground(new Color(45, 45, 45));

    JButton btnAgregar = new JButton("Nueva Sucursal");
    JButton btnEditar = new JButton("Editar");
    JButton btnEliminar = new JButton("Eliminar");
    btnAgregar.setBackground(Color.ORANGE);
    btnEditar.setBackground(new Color(60, 120, 200));
    btnEditar.setForeground(Color.WHITE);
    btnEliminar.setBackground(new Color(180, 50, 50));
    btnEliminar.setForeground(Color.WHITE);

    btnAgregar.addActionListener(e -> {
        JTextField txtNombre = new JTextField();
        JTextField txtDireccion = new JTextField();
        Object[] fields = {"Nombre:", txtNombre, "Direccion:", txtDireccion};
        int op = JOptionPane.showConfirmDialog(null, fields, "Nueva Sucursal", JOptionPane.OK_CANCEL_OPTION);
        if (op == JOptionPane.OK_OPTION) {
            try (Connection conn = Conexion.getConexion();
                 PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO sucursales (nombre_sucursal, direccion) VALUES (?, ?)")) {
                ps.setString(1, txtNombre.getText().trim());
                ps.setString(2, txtDireccion.getText().trim());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(null, "Sucursal creada.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        }
    });

    btnEditar.addActionListener(e -> {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(null, "Selecciona una sucursal primero.");
            return;
        }
        int idSucursal = (int) tabla.getValueAt(fila, 0);
        JTextField txtNombre = new JTextField((String) tabla.getValueAt(fila, 1));
        JTextField txtDireccion = new JTextField((String) tabla.getValueAt(fila, 2));
        Object[] fields = {"Nombre:", txtNombre, "Direccion:", txtDireccion};
        int op = JOptionPane.showConfirmDialog(null, fields, "Editar Sucursal", JOptionPane.OK_CANCEL_OPTION);
        if (op == JOptionPane.OK_OPTION) {
            try (Connection conn = Conexion.getConexion();
                 PreparedStatement ps = conn.prepareStatement(
                     "UPDATE sucursales SET nombre_sucursal = ?, direccion = ? WHERE id_sucursal = ?")) {
                ps.setString(1, txtNombre.getText().trim());
                ps.setString(2, txtDireccion.getText().trim());
                ps.setInt(3, idSucursal);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(null, "Sucursal actualizada.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        }
    });

    btnEliminar.addActionListener(e -> {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(null, "Selecciona una sucursal primero.");
            return;
        }
        int idSucursal = (int) tabla.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(null,
            "Esta seguro que desea eliminar esta sucursal?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Conexion.getConexion();
                 PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM sucursales WHERE id_sucursal = ?")) {
                ps.setInt(1, idSucursal);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(null, "Sucursal eliminada.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "No se puede eliminar, tiene usuarios o partidas asociadas.");
            }
        }
    });

    botones.add(btnAgregar);
    botones.add(btnEditar);
    botones.add(btnEliminar);
    panel.add(botones, BorderLayout.SOUTH);
    return panel;
}

    private Object[][] cargarSucursales() {
        List<Object[]> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id_sucursal, nombre_sucursal, direccion FROM sucursales");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)});
            }
        } catch (SQLException e) {
            System.out.println("Error sucursales: " + e.getMessage());
        }
        return lista.toArray(new Object[0][]);
    }

    private void registrarUsuario() {
    JTextField txtNombre = new JTextField();
    JTextField txtUsername = new JTextField();
    JPasswordField txtPassword = new JPasswordField();
    String[] roles = {"jugador", "admin_tienda"};
    JComboBox<String> cmbRol = new JComboBox<>(roles);

    // Cargar sucursales
    List<Object[]> sucursales = new ArrayList<>();
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement("SELECT id_sucursal, nombre_sucursal FROM sucursales");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            sucursales.add(new Object[]{rs.getInt(1), rs.getString(2)});
        }
    } catch (SQLException e) {
        System.out.println("Error cargando sucursales: " + e.getMessage());
    }

    String[] nombresSucursales = sucursales.stream()
        .map(s -> (String) s[1])
        .toArray(String[]::new);
    JComboBox<String> cmbSucursal = new JComboBox<>(nombresSucursales);

    Object[] fields = {
        "Nombre:", txtNombre,
        "Username:", txtUsername,
        "Password:", txtPassword,
        "Rol:", cmbRol,
        "Sucursal:", cmbSucursal
    };

    int op = JOptionPane.showConfirmDialog(null, fields, "Registrar Usuario", JOptionPane.OK_CANCEL_OPTION);
    if (op == JOptionPane.OK_OPTION) {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(null, "El username no puede estar vacio.");
            return;
        }

        // Validar username duplicado
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT COUNT(*) FROM usuarios WHERE username = ?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(null, "Ese username ya existe, elegí otro.");
                return;
            }
        } catch (SQLException e) {
            System.out.println("Error validando username: " + e.getMessage());
        }

        int idSucursalSeleccionada = (int) sucursales.get(cmbSucursal.getSelectedIndex())[0];

        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO usuarios (nombre, username, password, id_rol, id_sucursal) " +
                 "VALUES (?, ?, ?, (SELECT id_rol FROM roles WHERE nombre_rol = ?), ?)")) {
            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, username);
            ps.setString(3, new String(txtPassword.getPassword()).trim());
            ps.setString(4, (String) cmbRol.getSelectedItem());
            ps.setInt(5, idSucursalSeleccionada);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "Usuario registrado correctamente.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }
}

    private JPanel crearPanelEstadisticasGlobales() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(45, 45, 45));

        JLabel lbl = new JLabel("Estadisticas Globales", SwingConstants.CENTER);
        lbl.setForeground(Color.ORANGE);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lbl, BorderLayout.NORTH);

        List<Object[]> lista = new ArrayList<>();
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT nombre_sucursal, total_pedidos, total_ventas FROM vw_ventas_por_sucursal");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3)});
            }
        } catch (SQLException e) {
            System.out.println("Error estadisticas globales: " + e.getMessage());
        }

        String[] columnas = {"Sucursal", "Total Pedidos", "Total Ventas"};
        JTable tabla = new JTable(lista.toArray(new Object[0][]), columnas);
        tabla.setBackground(new Color(55, 55, 55));
        tabla.setForeground(Color.WHITE);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    private void configurarTiempos() {
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id_nivel, descripcion, tiempo_base FROM niveles ORDER BY id_nivel");
             ResultSet rs = ps.executeQuery()) {

            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            List<JTextField> campos = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();

            while (rs.next()) {
                panel.add(new JLabel(rs.getString("descripcion") + " (seg):"));
                JTextField txt = new JTextField(String.valueOf(rs.getInt("tiempo_base")));
                campos.add(txt);
                ids.add(rs.getInt("id_nivel"));
                panel.add(txt);
            }

            int op = JOptionPane.showConfirmDialog(null, panel, "Configurar Tiempos Base", JOptionPane.OK_CANCEL_OPTION);
            if (op == JOptionPane.OK_OPTION) {
                for (int i = 0; i < ids.size(); i++) {
                    try (PreparedStatement psUpd = conn.prepareStatement(
                            "UPDATE niveles SET tiempo_base = ? WHERE id_nivel = ?")) {
                        psUpd.setInt(1, Integer.parseInt(campos.get(i).getText().trim()));
                        psUpd.setInt(2, ids.get(i));
                        psUpd.executeUpdate();
                    }
                }
                JOptionPane.showMessageDialog(null, "Tiempos actualizados correctamente.");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    private JPanel createDefaultPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel lbl = new JLabel("Rol no reconocido. Contacte al administrador.");
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(lbl, BorderLayout.CENTER);
        return p;
    }
    
    private int elegirSucursal() {
    List<Object[]> sucursales = new ArrayList<>();
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement("SELECT id_sucursal, nombre_sucursal FROM sucursales");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            sucursales.add(new Object[]{rs.getInt(1), rs.getString(2)});
        }
    } catch (SQLException e) {
        System.out.println("Error cargando sucursales: " + e.getMessage());
    }

    if (sucursales.isEmpty()) return 1;

    String[] nombres = sucursales.stream()
        .map(s -> (String) s[1])
        .toArray(String[]::new);

    String elegida = (String) JOptionPane.showInputDialog(
        null,
        "Selecciona la sucursal donde quieres trabajar:",
        "Elegir Sucursal",
        JOptionPane.QUESTION_MESSAGE,
        null,
        nombres,
        nombres[0]
    );

    if (elegida == null) return (int) sucursales.get(0)[0];

    for (Object[] s : sucursales) {
        if (s[1].equals(elegida)) return (int) s[0];
    }
    return (int) sucursales.get(0)[0];
}
    
    private JPanel crearPanelUsuarios() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(new Color(45, 45, 45));

    JLabel lbl = new JLabel("Gestion de Usuarios", SwingConstants.CENTER);
    lbl.setForeground(Color.ORANGE);
    lbl.setFont(new Font("Arial", Font.BOLD, 16));
    panel.add(lbl, BorderLayout.NORTH);

    String[] columnas = {"ID", "Nombre", "Username", "Rol", "Sucursal"};
    List<Object[]> lista = new ArrayList<>();
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement(
             "SELECT u.id_usuario, u.nombre, u.username, r.nombre_rol, s.nombre_sucursal " +
             "FROM usuarios u " +
             "JOIN roles r ON u.id_rol = r.id_rol " +
             "JOIN sucursales s ON u.id_sucursal = s.id_sucursal");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            lista.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5)});
        }
    } catch (SQLException e) {
        System.out.println("Error cargando usuarios: " + e.getMessage());
    }

    JTable tabla = new JTable(lista.toArray(new Object[0][]), columnas);
    tabla.setBackground(new Color(55, 55, 55));
    tabla.setForeground(Color.WHITE);
    tabla.setGridColor(Color.GRAY);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

    JPanel botones = new JPanel();
    botones.setBackground(new Color(45, 45, 45));

    JButton btnNuevo = new JButton("Nuevo Usuario");
    JButton btnEliminar = new JButton("Eliminar Usuario");
    btnNuevo.setBackground(Color.ORANGE);
    btnEliminar.setBackground(new Color(180, 50, 50));
    btnEliminar.setForeground(Color.WHITE);

    btnNuevo.addActionListener(e -> registrarUsuario());

    btnEliminar.addActionListener(e -> {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(null, "Selecciona un usuario primero.");
            return;
        }
        String username = (String) tabla.getValueAt(fila, 2);
        if (username.equals("superadmin") || username.equals("admin")) {
            JOptionPane.showMessageDialog(null, "No se puede eliminar este usuario.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(null,
            "Eliminar usuario " + username + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Conexion.getConexion();
                 PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM usuarios WHERE id_usuario = ?")) {
                ps.setInt(1, (int) tabla.getValueAt(fila, 0));
                ps.executeUpdate();
                JOptionPane.showMessageDialog(null, "Usuario eliminado.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
            }
        }
    });

    botones.add(btnNuevo);
    botones.add(btnEliminar);
    panel.add(botones, BorderLayout.SOUTH);
    return panel;
}
}