package com.mycompany.pizzaexpresstycoon.vistas;

import com.mycompany.pizzaexpresstycoon.modelos.Usuario;
import javax.swing.*;
import java.awt.*;
import com.mycompany.pizzaexpresstycoon.basedatos.Conexion;
import com.mycompany.pizzaexpresstycoon.dao.ProductoDAO;
import com.mycompany.pizzaexpresstycoon.modelos.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private Usuario usuario;
    private JPanel contentPanel;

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
        contentPanel = new JPanel(new BorderLayout());
        setContentPane(contentPanel);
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
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(45, 45, 45));
        JLabel lbl = new JLabel("🎮 Panel de Juego - " + usuario.getNombre());
        lbl.setForeground(Color.ORANGE);
        lbl.setFont(new Font("Arial", Font.BOLD, 20));
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(lbl, BorderLayout.NORTH);
        JButton btnIniciar = new JButton("▶ Iniciar Partida");
        btnIniciar.setBackground(Color.ORANGE);
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 16));
        btnIniciar.setPreferredSize(new Dimension(200, 50));
        JPanel center = new JPanel();
        center.setBackground(new Color(45, 45, 45));
        center.add(btnIniciar);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private JPanel createStoreDashboardPanel(Usuario usuario) {
    JPanel mainPanel = new JPanel(new BorderLayout());
    mainPanel.setBackground(new Color(35, 35, 35));

    // Menú lateral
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

    // Panel de contenido
    JPanel contentArea = new JPanel(new BorderLayout());
    contentArea.setBackground(new Color(45, 45, 45));

    JLabel lblBienvenido = new JLabel("Selecciona una opcion del menu", SwingConstants.CENTER);
    lblBienvenido.setForeground(Color.WHITE);
    lblBienvenido.setFont(new Font("Arial", Font.PLAIN, 16));
    contentArea.add(lblBienvenido, BorderLayout.CENTER);

    // Acciones de botones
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
        ProductoDAO dao = new ProductoDAO();
        dao.actualizarEstado(idProducto, !activo);
        JOptionPane.showMessageDialog(panel, "Estado actualizado.");
    });

    botones.add(btnAgregar);
    botones.add(btnDesactivar);
    panel.add(botones, BorderLayout.SOUTH);
    return panel;
}

private Object[][] cargarProductos(int idSucursal) {
    ProductoDAO dao = new ProductoDAO();
    List<Producto> lista = dao.obtenerTodosPorSucursal(idSucursal);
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
            ProductoDAO dao = new ProductoDAO();
            dao.insertar(p);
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
    Object[][] datos = cargarRanking();
    JTable tabla = new JTable(datos, columnas);
    tabla.setBackground(new Color(55, 55, 55));
    tabla.setForeground(Color.WHITE);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
    return panel;
}

private Object[][] cargarRanking() {
    List<Object[]> lista = new ArrayList<>();
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement("SELECT username, partidas_jugadas, puntaje_promedio, puntaje_total FROM vw_ranking_jugadores");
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
            Object[][] datos = cargarRanking();
            for (Object[] fila : datos) {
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

    // Menu lateral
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
    lblBienvenido.setFont(new Font("Arial", Font.PLAIN, 16));
    contentArea.add(lblBienvenido, BorderLayout.CENTER);

    btnSucursales.addActionListener(e -> {
        contentArea.removeAll();
        contentArea.add(crearPanelSucursales(), BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    });

    btnUsuarios.addActionListener(e -> registrarUsuario());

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
    Object[][] datos = cargarSucursales();
    JTable tabla = new JTable(datos, columnas);
    tabla.setBackground(new Color(55, 55, 55));
    tabla.setForeground(Color.WHITE);
    tabla.setGridColor(Color.GRAY);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);

    JPanel botones = new JPanel();
    botones.setBackground(new Color(45, 45, 45));
    JButton btnAgregar = new JButton("Nueva Sucursal");
    btnAgregar.setBackground(Color.ORANGE);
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
    botones.add(btnAgregar);
    panel.add(botones, BorderLayout.SOUTH);
    return panel;
}

private Object[][] cargarSucursales() {
    List<Object[]> lista = new ArrayList<>();
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement("SELECT id_sucursal, nombre_sucursal, direccion FROM sucursales");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            lista.add(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)});
        }
    } catch (SQLException e) {
        System.out.println("Error cargando sucursales: " + e.getMessage());
    }
    return lista.toArray(new Object[0][]);
}

private void registrarUsuario() {
    JTextField txtNombre = new JTextField();
    JTextField txtUsername = new JTextField();
    JPasswordField txtPassword = new JPasswordField();
    String[] roles = {"jugador", "admin_tienda", "superadmin"};
    JComboBox<String> cmbRol = new JComboBox<>(roles);

    Object[] fields = {"Nombre:", txtNombre, "Username:", txtUsername, "Password:", txtPassword, "Rol:", cmbRol};
    int op = JOptionPane.showConfirmDialog(null, fields, "Registrar Usuario", JOptionPane.OK_CANCEL_OPTION);
    if (op == JOptionPane.OK_OPTION) {
        try (Connection conn = Conexion.getConexion();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO usuarios (nombre, username, password, id_rol, id_sucursal) " +
                 "VALUES (?, ?, ?, (SELECT id_rol FROM roles WHERE nombre_rol = ?), 1)")) {
            ps.setString(1, txtNombre.getText().trim());
            ps.setString(2, txtUsername.getText().trim());
            ps.setString(3, new String(txtPassword.getPassword()).trim());
            ps.setString(4, (String) cmbRol.getSelectedItem());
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

    String[] columnas = {"Sucursal", "Total Pedidos", "Total Ventas"};
    List<Object[]> lista = new ArrayList<>();
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement("SELECT nombre_sucursal, total_pedidos, total_ventas FROM vw_ventas_por_sucursal");
         ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            lista.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3)});
        }
    } catch (SQLException e) {
        System.out.println("Error estadisticas globales: " + e.getMessage());
    }

    JTable tabla = new JTable(lista.toArray(new Object[0][]), columnas);
    tabla.setBackground(new Color(55, 55, 55));
    tabla.setForeground(Color.WHITE);
    tabla.setGridColor(Color.GRAY);
    panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
    return panel;
}

private void configurarTiempos() {
    try (Connection conn = Conexion.getConexion();
         PreparedStatement ps = conn.prepareStatement("SELECT id_nivel, descripcion, tiempo_base FROM niveles ORDER BY id_nivel");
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
}