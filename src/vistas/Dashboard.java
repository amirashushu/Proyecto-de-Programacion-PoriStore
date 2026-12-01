package vistas;

import entidades.Categorias;
import entidades.Producto;
import java.awt.Color;
import java.awt.Component;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import logica.SistemaTienda;
import server.Server;


public final class Dashboard extends BaseFrame {

    private final DefaultTableModel modeloTabla;
    private String rutaImagenActual = "/fotos/producto.png";
    public Dashboard(SistemaTienda st) {
        super(st);
        initComponents();
        jPanelVistaPrevia.setLayout(new java.awt.BorderLayout()); 
        lblVistaPrevia.setPreferredSize(new java.awt.Dimension(130, 130));
        lblVistaPrevia.setHorizontalAlignment(javax.swing.SwingConstants.CENTER); //centro horizontal
        lblVistaPrevia.setVerticalAlignment(javax.swing.SwingConstants.CENTER);   //centro vertical
        jPanelVistaPrevia.add(lblVistaPrevia, java.awt.BorderLayout.CENTER);
        this.setLocationRelativeTo(null);
        this.modeloTabla = (DefaultTableModel) tblProductos.getModel();
        txtId.setText("Auto");
        txtId.setEditable(false); // ID autogenerado, no editable por el usuario
        cbCategoria.setModel(new javax.swing.DefaultComboBoxModel(Categorias.values()));
        cargarCategoriasEnReportes();
        cbReportCategoria.addActionListener(evt -> actualizarReportes());
        cargarCategoriasEnOrden();
        deshabilitarCategorias();
        actualizarTabla(st.getProductos());
        actualizarReportes();
        configurarTabla();
        configurarBusquedaEnTiempoReal();

        // Configurar renderer de imagenes para la columna 0
        tblProductos.getColumnModel().getColumn(0).setCellRenderer(new ImageRenderer());
        tblProductos.getColumnModel().getColumn(0).setPreferredWidth(70);
        int[] anchos = {70, 30, 100, 100, 62, 40, 62, 130};
        for (int i = 0; i < anchos.length; i++) {
            tblProductos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        configurarMenu();
        server.Server.setDashboard(this);
        server.Server.setSistema(st);
}

    // Vista de carritos activos e inventario reservado
    private PanelCarritosAdmin vistaCarritos;
    private PanelVentasAdmin vistaVentas;
    private PanelPedidosEstado vistaPedidos;
    private VistaOfertas vistaOfertas;
    // Muestra una vista a la vez: "productos" (este Dashboard), "carritos", "ventas" o "pedidos"
    private java.awt.CardLayout vistas;
    private javax.swing.JPanel contenedorVistas;
    // Opciones del menú 
    private final List<JLabel> menuProductos = new java.util.ArrayList<>();
    private final List<JLabel> menuCarritos = new java.util.ArrayList<>();
    private final List<JLabel> menuVentas = new java.util.ArrayList<>();
    private final List<JLabel> menuPedidos = new java.util.ArrayList<>();
    private static final Color GRIS_MENU = new Color(150, 150, 150);
    private static final Color ROJO_MENU = new Color(255, 0, 51);

    // Junta las dos vistas en la misma ventana y muestra una a la vez
    private void configurarMenu() {
        vistaCarritos = new PanelCarritosAdmin(st);
        vistaVentas = new PanelVentasAdmin(st);
        vistaPedidos = new PanelPedidosEstado(st);

        java.awt.Dimension tamañoVista = jPanel3.getSize();
        vistas = new java.awt.CardLayout();
        contenedorVistas = new javax.swing.JPanel(vistas);
        contenedorVistas.setPreferredSize(tamañoVista);
        getContentPane().removeAll();
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(contenedorVistas, java.awt.BorderLayout.CENTER);
        contenedorVistas.add(vistaVentas.getPanelPrincipal(), "ventas");
        contenedorVistas.add(jPanel3, "productos");
        contenedorVistas.add(vistaCarritos.getPanelPrincipal(), "carritos");
        contenedorVistas.add(vistaPedidos.getPanelPrincipal(), "pedidos");
        pack();
        setLocationRelativeTo(null);

        conectarOpcionMenu(lblMenuProductos, "productos");
        conectarOpcionMenu(lblMenuCarritos, "carritos");
        conectarOpcionMenu(lblMenuVentas, "ventas");
        conectarOpcionMenu(vistaCarritos.getMenuProductos(), "productos");
        conectarOpcionMenu(vistaCarritos.getMenuCarritos(), "carritos");
        conectarOpcionMenu(vistaCarritos.getMenuVentas(), "ventas");
        conectarOpcionMenu(vistaVentas.getMenuProductos(), "productos");
        conectarOpcionMenu(vistaVentas.getMenuCarritos(), "carritos");
        conectarOpcionMenu(vistaVentas.getMenuVentas(), "ventas");

        // La opción "Pedidos" de cada menú abre la vista de pedidos
        conectarOpcionMenu(lblMenuPedidos, "pedidos");
        conectarOpcionMenu(vistaCarritos.getMenuPedidos(), "pedidos");
        conectarOpcionMenu(vistaVentas.getMenuPedidos(), "pedidos");
        conectarOpcionMenu(vistaPedidos.getMenuProductos(), "productos");
        conectarOpcionMenu(vistaPedidos.getMenuCarritos(), "carritos");
        conectarOpcionMenu(vistaPedidos.getMenuVentas(), "ventas");
        conectarOpcionMenu(vistaPedidos.getMenuPedidos(), "pedidos");

        // Menu centrado con el logo y con la misma separacion en todos los headers
        alinearHeader(jPanel5, jLabel11, jLabel10, lblMenuProductos, lblMenuCarritos, lblMenuVentas, lblMenuPedidos);
        alinearHeader(vistaCarritos.getHeader(), vistaCarritos.getLogo(), vistaCarritos.getTitulo(), vistaCarritos.getMenuProductos(), vistaCarritos.getMenuCarritos(), vistaCarritos.getMenuVentas(), vistaCarritos.getMenuPedidos());
        alinearHeader(vistaVentas.getHeader(), vistaVentas.getLogo(), vistaVentas.getTitulo(), vistaVentas.getMenuProductos(), vistaVentas.getMenuCarritos(), vistaVentas.getMenuVentas(), vistaVentas.getMenuPedidos());
        alinearHeader(vistaPedidos.getHeader(), vistaPedidos.getLogo(), vistaPedidos.getTitulo(), vistaPedidos.getMenuProductos(), vistaPedidos.getMenuCarritos(), vistaPedidos.getMenuVentas(), vistaPedidos.getMenuPedidos());
        mostrarVista("productos");

        // Al cerrar el Dashboard se detiene la actualización automatica de los carritos y los pedidos
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                vistaCarritos.detener();
                vistaCarritos.dispose();
                vistaPedidos.detener();
                vistaPedidos.dispose();
            }
        });
    }

    // Acomoda un header 
    private void alinearHeader(javax.swing.JPanel header, JLabel logo, JLabel titulo, JLabel opcion1, JLabel opcion2, JLabel opcion3, JLabel opcion4) {
        java.awt.Dimension tamañoHeader = header.getSize();

        // Las tarjetas son los paneles del header
        List<java.awt.Component> tarjetas = new java.util.ArrayList<>();
        for (java.awt.Component c : header.getComponents()) {
            if (c instanceof javax.swing.JPanel) {
                c.setPreferredSize(c.getSize());
                c.setMinimumSize(c.getSize());
                c.setMaximumSize(c.getSize());
                tarjetas.add(c);
            }
        }
        logo.setText("");

        javax.swing.Box izquierda = javax.swing.Box.createHorizontalBox();
        izquierda.add(javax.swing.Box.createHorizontalStrut(45));
        izquierda.add(logo);
        izquierda.add(javax.swing.Box.createHorizontalStrut(8));
        izquierda.add(titulo);
        izquierda.add(javax.swing.Box.createHorizontalStrut(50));
        izquierda.add(opcion1);
        izquierda.add(javax.swing.Box.createHorizontalStrut(30));
        izquierda.add(opcion2);
        
        if (opcion3 != null) {
            izquierda.add(javax.swing.Box.createHorizontalStrut(30));
            izquierda.add(opcion3);
        }
        if (opcion4 != null) {
            izquierda.add(javax.swing.Box.createHorizontalStrut(30));
            izquierda.add(opcion4);
        }

        // Si el header del diseño es más ancho que la ventana, esa parte no se ve
        int parteOculta = Math.max(0, tamañoHeader.width - header.getParent().getWidth());
        javax.swing.Box derecha = javax.swing.Box.createHorizontalBox();
        for (int i = 0; i < tarjetas.size(); i++) {
            derecha.add(tarjetas.get(i));
            derecha.add(javax.swing.Box.createHorizontalStrut(i < tarjetas.size() - 1 ? 30 : 30 + parteOculta));
        }

        header.removeAll();
        header.setLayout(new java.awt.BorderLayout());
        header.add(izquierda, java.awt.BorderLayout.WEST);
        header.add(derecha, java.awt.BorderLayout.EAST);
        header.setPreferredSize(tamañoHeader);
        header.setMinimumSize(new java.awt.Dimension(1, tamañoHeader.height));
        header.revalidate();
    }

    // Hace que un label del menu cambie de vista al hacerle clic 
    private void conectarOpcionMenu(JLabel opcion, String vista) {
        if (vista.equals("productos")) {
            menuProductos.add(opcion);
        } else if (vista.equals("carritos")){
            menuCarritos.add(opcion);
        } else if (vista.equals("ventas")) {
            menuVentas.add(opcion);
        } else if (vista.equals("pedidos")) {
            menuPedidos.add(opcion);
        }
        opcion.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        opcion.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                mostrarVista(vista);
            }
        });
    }

    // Muestra la vista elegida y marca su opción en blanco con línea roja abajo
    private void mostrarVista(String vista) {
        vistas.show(contenedorVistas, vista);
        boolean productos = vista.equals("productos");
        boolean carritos = vista.equals("carritos");
        boolean ventas = vista.equals("ventas");
        for (JLabel opcion : menuProductos) {
            marcarOpcion(opcion, productos);
        }
        for (JLabel opcion : menuCarritos) {
            marcarOpcion(opcion, carritos);
        }
        for (JLabel opcion : menuVentas) {
            marcarOpcion(opcion, ventas);
        }
        for (JLabel opcion : menuPedidos) {
            marcarOpcion(opcion, vista.equals("pedidos"));
        }
        if (productos) {
            actualizarTabla(st.getProductos()); // el stock pudo cambiar mientras se veian los carritos
        }
        if (ventas) {
            vistaVentas.actualizarTablaVentas(); // muestra las ventas que llegaron de los clientes
        }
    }

    private void marcarOpcion(JLabel opcion, boolean activa) {
        opcion.setForeground(activa ? Color.WHITE : GRIS_MENU);
        opcion.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 3, 0, activa ? ROJO_MENU : new Color(0, 0, 0, 0)),
                javax.swing.BorderFactory.createEmptyBorder(4, 2, 4, 2)));
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jFrame1 = new javax.swing.JFrame();
        jPanel3 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        lblMenuProductos = new javax.swing.JLabel();
        lblMenuCarritos = new javax.swing.JLabel();
        lblMenuVentas = new javax.swing.JLabel();
        lblMenuPedidos = new javax.swing.JLabel();
        Formulario = new javax.swing.JPanel();
        txtId = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtDescripcion = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtStock = new javax.swing.JTextField();
        cbCategoria = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        btnGuardar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        jLabel29 = new javax.swing.JLabel();
        btnSeleccionarImg = new javax.swing.JButton();
        jPanelVistaPrevia = new javax.swing.JPanel();
        lblVistaPrevia = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        txtBuscar = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnRestablecer = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblProductos = new javax.swing.JTable();
        btnEliminar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        btnVaciarInventario = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        btnOfertas = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtPrecioMin = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        txtPrecioMax = new javax.swing.JTextField();
        btnFiltrarPrecio = new javax.swing.JButton();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        cbReportCategoria = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel26 = new javax.swing.JLabel();
        cbOrden = new javax.swing.JComboBox<>();
        btnFiltroCat = new javax.swing.JButton();

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 0, 51));
        jLabel7.setText("PoriStore");
        jLabel7.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel8.setIcon(new javax.swing.ImageIcon(getClass().getResource("/fotos/logo.png"))); // NOI18N
        jLabel8.setText("jLabel1");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jFrame1Layout = new javax.swing.GroupLayout(jFrame1.getContentPane());
        jFrame1.getContentPane().setLayout(jFrame1Layout);
        jFrame1Layout.setHorizontalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jFrame1Layout.setVerticalGroup(
            jFrame1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setBackground(java.awt.Color.lightGray);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        jPanel3.setBackground(new java.awt.Color(0, 0, 0));
        jPanel3.setPreferredSize(new java.awt.Dimension(1400, 800));

        jPanel5.setBackground(new java.awt.Color(15, 15, 15));
        jPanel5.setPreferredSize(new java.awt.Dimension(574, 105));

        jLabel10.setBackground(new java.awt.Color(255, 255, 255));
        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(255, 0, 51));
        jLabel10.setText("PoriStore");
        jLabel10.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jLabel11.setBackground(new java.awt.Color(255, 255, 255));
        jLabel11.setIcon(new javax.swing.ImageIcon(getClass().getResource("/fotos/logo.png"))); // NOI18N
        jLabel11.setText("jLabel1");

        jPanel6.setBackground(new java.awt.Color(30, 30, 30));
        jPanel6.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 50, 50)));
        jPanel6.setPreferredSize(new java.awt.Dimension(250, 80));

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 32)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(255, 255, 255));
        jLabel22.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel22.setText(Integer.toString(st.calcularTotalProductos()));

        jLabel23.setForeground(new java.awt.Color(200, 200, 200));
        jLabel23.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel23.setText("Total Productos");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel22, javax.swing.GroupLayout.DEFAULT_SIZE, 236, Short.MAX_VALUE)
                    .addComponent(jLabel23, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel22, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(13, Short.MAX_VALUE))
        );

        jPanel7.setBackground(new java.awt.Color(30, 30, 30));
        jPanel7.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 50, 50)));
        jPanel7.setPreferredSize(new java.awt.Dimension(250, 80));

        jLabel24.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(255, 0, 51));
        jLabel24.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel24.setText(Double.toString(st.calcularValorTotalInventario()));

        jLabel25.setForeground(new java.awt.Color(200, 200, 200));
        jLabel25.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel25.setText("Valor Total Inventario");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel24, javax.swing.GroupLayout.DEFAULT_SIZE, 230, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel25, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(29, 29, 29))))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel25)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel24)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jPanel8.setBackground(new java.awt.Color(30, 30, 30));
        jPanel8.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(50, 50, 50)));
        jPanel8.setPreferredSize(new java.awt.Dimension(250, 80));

        jLabel27.setFont(new java.awt.Font("Segoe UI", 1, 28)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(255, 200, 0));
        jLabel27.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel27.setText("Por hacer");

        jLabel28.setForeground(new java.awt.Color(200, 200, 200));
        jLabel28.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel28.setText("Stock Crítico");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel27, javax.swing.GroupLayout.DEFAULT_SIZE, 236, Short.MAX_VALUE)
                    .addComponent(jLabel28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel28)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel27)
                .addContainerGap(12, Short.MAX_VALUE))
        );

        lblMenuProductos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMenuProductos.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuProductos.setText("Productos");

        lblMenuCarritos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMenuCarritos.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuCarritos.setText("Carritos Activos");

        lblMenuVentas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMenuVentas.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuVentas.setText("Ventas");

        lblMenuPedidos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblMenuPedidos.setForeground(new java.awt.Color(255, 255, 255));
        lblMenuPedidos.setText("Pedidos");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(57, 57, 57)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblMenuProductos)
                .addGap(40, 40, 40)
                .addComponent(lblMenuCarritos)
                .addGap(28, 28, 28)
                .addComponent(lblMenuVentas)
                .addGap(30, 30, 30)
                .addComponent(lblMenuPedidos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(136, 136, 136))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel11)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblMenuProductos)
                            .addComponent(lblMenuCarritos)
                            .addComponent(lblMenuVentas)
                            .addComponent(lblMenuPedidos))
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );

        Formulario.setBackground(new java.awt.Color(0, 0, 0));
        Formulario.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15), javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 0, 51)), "Gestión de Producto", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(255, 0, 51))))); // NOI18N
        Formulario.setToolTipText("");

        txtId.setBackground(new java.awt.Color(30, 30, 30));
        txtId.setForeground(new java.awt.Color(255, 255, 255));
        txtId.setCaretColor(new java.awt.Color(255, 0, 51));
        txtId.setPreferredSize(new java.awt.Dimension(64, 30));

        jLabel2.setBackground(new java.awt.Color(255, 255, 255));
        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Nombre:");

        txtNombre.setBackground(new java.awt.Color(30, 30, 30));
        txtNombre.setForeground(new java.awt.Color(255, 255, 255));
        txtNombre.setCaretColor(new java.awt.Color(255, 0, 51));
        txtNombre.setPreferredSize(new java.awt.Dimension(64, 30));
        txtNombre.addActionListener(this::txtNombreActionPerformed);

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Descripción:");

        txtDescripcion.setBackground(new java.awt.Color(30, 30, 30));
        txtDescripcion.setForeground(new java.awt.Color(255, 255, 255));
        txtDescripcion.setCaretColor(new java.awt.Color(255, 0, 51));
        txtDescripcion.setPreferredSize(new java.awt.Dimension(64, 30));
        txtDescripcion.addActionListener(this::txtDescripcionActionPerformed);

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Precio:");

        txtPrecio.setBackground(new java.awt.Color(30, 30, 30));
        txtPrecio.setForeground(new java.awt.Color(255, 255, 255));
        txtPrecio.setCaretColor(new java.awt.Color(255, 0, 51));
        txtPrecio.setPreferredSize(new java.awt.Dimension(64, 30));

        jLabel4.setBackground(new java.awt.Color(255, 255, 255));
        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Stock:");

        txtStock.setBackground(new java.awt.Color(30, 30, 30));
        txtStock.setForeground(new java.awt.Color(255, 255, 255));
        txtStock.setCaretColor(new java.awt.Color(255, 0, 51));
        txtStock.setPreferredSize(new java.awt.Dimension(64, 30));
        txtStock.addActionListener(this::txtStockActionPerformed);

        cbCategoria.setBackground(new java.awt.Color(30, 30, 30));
        cbCategoria.setForeground(new java.awt.Color(255, 255, 255));
        cbCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "General", "Plantas", "Polvos", "Armas", "Accesorios" }));
        cbCategoria.setPreferredSize(new java.awt.Dimension(91, 30));
        cbCategoria.addActionListener(this::cbCategoriaActionPerformed);

        jLabel9.setBackground(new java.awt.Color(255, 255, 255));
        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("ID:");

        btnGuardar.setBackground(new java.awt.Color(139, 0, 0));
        btnGuardar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.setPreferredSize(new java.awt.Dimension(75, 35));
        btnGuardar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnGuardarMouseClicked(evt);
            }
        });
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);

        btnLimpiar.setBackground(new java.awt.Color(40, 40, 40));
        btnLimpiar.setForeground(new java.awt.Color(200, 200, 200));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setPreferredSize(new java.awt.Dimension(72, 35));
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnActualizar.setBackground(new java.awt.Color(40, 40, 40));
        btnActualizar.setForeground(new java.awt.Color(200, 200, 200));
        btnActualizar.setText("Actualizar");
        btnActualizar.setPreferredSize(new java.awt.Dimension(82, 35));
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        jLabel29.setBackground(new java.awt.Color(255, 255, 255));
        jLabel29.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(255, 255, 255));
        jLabel29.setText("Categoria:");

        btnSeleccionarImg.setBackground(new java.awt.Color(139, 0, 0));
        btnSeleccionarImg.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSeleccionarImg.setForeground(new java.awt.Color(255, 255, 255));
        btnSeleccionarImg.setText("Seleccionar imagen");
        btnSeleccionarImg.setPreferredSize(new java.awt.Dimension(75, 35));
        btnSeleccionarImg.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSeleccionarImgMouseClicked(evt);
            }
        });
        btnSeleccionarImg.addActionListener(this::btnSeleccionarImgActionPerformed);

        lblVistaPrevia.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblVistaPrevia.setText("Vista Previa");

        javax.swing.GroupLayout jPanelVistaPreviaLayout = new javax.swing.GroupLayout(jPanelVistaPrevia);
        jPanelVistaPrevia.setLayout(jPanelVistaPreviaLayout);
        jPanelVistaPreviaLayout.setHorizontalGroup(
            jPanelVistaPreviaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelVistaPreviaLayout.createSequentialGroup()
                .addGap(103, 103, 103)
                .addComponent(lblVistaPrevia)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanelVistaPreviaLayout.setVerticalGroup(
            jPanelVistaPreviaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelVistaPreviaLayout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addComponent(lblVistaPrevia)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout FormularioLayout = new javax.swing.GroupLayout(Formulario);
        Formulario.setLayout(FormularioLayout);
        FormularioLayout.setHorizontalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(FormularioLayout.createSequentialGroup()
                        .addComponent(jLabel29)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, FormularioLayout.createSequentialGroup()
                        .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanelVistaPrevia, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnSeleccionarImg, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtId, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNombre, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtStock, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cbCategoria, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtPrecio, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDescripcion, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, FormularioLayout.createSequentialGroup()
                                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 122, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(FormularioLayout.createSequentialGroup()
                                        .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 1, Short.MAX_VALUE)))
                        .addGap(47, 47, 47))))
        );
        FormularioLayout.setVerticalGroup(
            FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(FormularioLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtStock, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel29)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSeleccionarImg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanelVistaPrevia, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(FormularioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        jPanel2.setBackground(new java.awt.Color(0, 0, 0));
        jPanel2.setBorder(javax.swing.BorderFactory.createCompoundBorder(null, javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15), javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 0, 51)), "Catálogo de Productos", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(255, 0, 51))))); // NOI18N

        txtBuscar.setBackground(new java.awt.Color(30, 30, 30));
        txtBuscar.setForeground(new java.awt.Color(255, 255, 255));
        txtBuscar.setCaretColor(new java.awt.Color(255, 0, 51));
        txtBuscar.setPreferredSize(new java.awt.Dimension(64, 30));
        txtBuscar.addActionListener(this::txtBuscarActionPerformed);

        btnBuscar.setBackground(new java.awt.Color(30, 30, 30));
        btnBuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar.setText("Buscar");
        btnBuscar.setPreferredSize(new java.awt.Dimension(72, 30));
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        btnRestablecer.setBackground(new java.awt.Color(30, 30, 30));
        btnRestablecer.setForeground(new java.awt.Color(255, 255, 255));
        btnRestablecer.setText("Restablecer");
        btnRestablecer.setPreferredSize(new java.awt.Dimension(90, 35));
        btnRestablecer.addActionListener(this::btnRestablecerActionPerformed);

        tblProductos.setBackground(new java.awt.Color(20, 20, 20));
        tblProductos.setForeground(new java.awt.Color(255, 255, 255));
        tblProductos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Imagen", "ID", "Nombre", "Descripción", "Precio", "Stock", "Categoria", "Esperando"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblProductos.setColumnSelectionAllowed(true);
        tblProductos.setGridColor(new java.awt.Color(60, 60, 60));
        tblProductos.setRowHeight(65);
        tblProductos.setSelectionBackground(new java.awt.Color(255, 0, 51));
        tblProductos.setSelectionForeground(new java.awt.Color(255, 255, 255));
        jScrollPane1.setViewportView(tblProductos);
        tblProductos.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        btnEliminar.setBackground(new java.awt.Color(139, 0, 0));
        btnEliminar.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEliminar.setForeground(new java.awt.Color(255, 255, 255));
        btnEliminar.setText("Eliminar Selección");
        btnEliminar.setPreferredSize(new java.awt.Dimension(130, 35));
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Buscar por nombre:");

        btnVaciarInventario.setBackground(new java.awt.Color(139, 0, 0));
        btnVaciarInventario.setForeground(new java.awt.Color(255, 255, 255));
        btnVaciarInventario.setText("Vaciar Inventario");
        btnVaciarInventario.setPreferredSize(new java.awt.Dimension(90, 35));
        btnVaciarInventario.addActionListener(this::btnVaciarInventarioActionPerformed);

        jButton1.setBackground(new java.awt.Color(255, 51, 51));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Crear cupón");
        jButton1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jButton1MouseClicked(evt);
            }
        });
        jButton1.addActionListener(this::jButton1ActionPerformed);

        btnOfertas.setBackground(new java.awt.Color(255, 51, 51));
        btnOfertas.setForeground(new java.awt.Color(255, 255, 255));
        btnOfertas.setText("Ofertas");
        btnOfertas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnOfertasMouseClicked(evt);
            }
        });
        btnOfertas.addActionListener(this::btnOfertasActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 236, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(btnBuscar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                            .addComponent(btnRestablecer, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGap(290, 290, 290)
                            .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 570, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnVaciarInventario, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnOfertas, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(63, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 306, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRestablecer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnVaciarInventario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(90, 90, 90)
                .addComponent(btnOfertas, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(56, 56, 56))
        );

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));
        jPanel4.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15), javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 0, 51)), "Reportes y Filtros", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 18), new java.awt.Color(255, 0, 51)))); // NOI18N

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 0, 51));
        jLabel12.setText("Reporte General:");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("Minimo:");

        txtPrecioMin.setBackground(new java.awt.Color(30, 30, 30));
        txtPrecioMin.setForeground(new java.awt.Color(240, 240, 240));
        txtPrecioMin.setText("Precio min.");
        txtPrecioMin.setCaretColor(new java.awt.Color(220, 20, 60));
        txtPrecioMin.setPreferredSize(new java.awt.Dimension(71, 30));
        txtPrecioMin.addActionListener(this::txtPrecioMinActionPerformed);

        jLabel14.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("Máximo:");

        txtPrecioMax.setBackground(new java.awt.Color(30, 30, 30));
        txtPrecioMax.setForeground(new java.awt.Color(240, 240, 240));
        txtPrecioMax.setText("Precio max.");
        txtPrecioMax.setCaretColor(new java.awt.Color(220, 20, 60));
        txtPrecioMax.setPreferredSize(new java.awt.Dimension(71, 30));
        txtPrecioMax.addActionListener(this::txtPrecioMaxActionPerformed);

        btnFiltrarPrecio.setBackground(new java.awt.Color(139, 0, 0));
        btnFiltrarPrecio.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnFiltrarPrecio.setForeground(new java.awt.Color(255, 255, 255));
        btnFiltrarPrecio.setText("Aplicar Filtro");
        btnFiltrarPrecio.setPreferredSize(new java.awt.Dimension(100, 35));
        btnFiltrarPrecio.addActionListener(this::btnFiltrarPrecioActionPerformed);

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(255, 0, 51));
        jLabel15.setText("Calculos por Categoria:");

        jLabel16.setBackground(new java.awt.Color(220, 20, 60));
        jLabel16.setForeground(new java.awt.Color(200, 200, 200));
        jLabel16.setText("Seleccionar Categoría:");

        cbReportCategoria.setBackground(new java.awt.Color(30, 30, 30));
        cbReportCategoria.setForeground(new java.awt.Color(240, 240, 240));
        cbReportCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbReportCategoria.setPreferredSize(new java.awt.Dimension(72, 30));
        cbReportCategoria.addActionListener(this::cbReportCategoriaActionPerformed);

        jLabel17.setBackground(new java.awt.Color(220, 20, 60));
        jLabel17.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(240, 240, 240));
        jLabel17.setText("Precio Promedio: $ 0.0");

        jLabel18.setBackground(new java.awt.Color(220, 20, 60));
        jLabel18.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(240, 240, 240));
        jLabel18.setText("Menor Stock: -");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(255, 0, 51));
        jLabel19.setText("Filtrar por Precio:");

        jLabel20.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(240, 240, 240));
        jLabel20.setText("Valor Total Inventario: " + Double.toString(st.calcularValorTotalInventario()));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(240, 240, 240));
        jLabel21.setText("Total Productos: " + Integer.toString(st.calcularTotalProductos()));

        jSeparator1.setForeground(new java.awt.Color(50, 50, 50));

        jSeparator2.setForeground(new java.awt.Color(50, 50, 50));

        jLabel26.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(255, 0, 51));
        jLabel26.setText("Filtrar por Categoria");

        cbOrden.setBackground(new java.awt.Color(30, 30, 30));
        cbOrden.setForeground(new java.awt.Color(240, 240, 240));
        cbOrden.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbOrden.addActionListener(this::cbOrdenActionPerformed);

        btnFiltroCat.setBackground(new java.awt.Color(139, 0, 0));
        btnFiltroCat.setFont(new java.awt.Font("Helvetica Neue", 1, 12)); // NOI18N
        btnFiltroCat.setForeground(new java.awt.Color(255, 255, 255));
        btnFiltroCat.setText("Aplicar Filtro");
        btnFiltroCat.addActionListener(this::btnFiltroCatActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jLabel20)
                    .addComponent(jLabel21)
                    .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel26)
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addComponent(btnFiltroCat, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(cbOrden, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel13)
                                .addComponent(txtPrecioMin, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(35, 35, 35)
                            .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel14)
                                .addComponent(txtPrecioMax, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addComponent(btnFiltrarPrecio, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel17, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(cbReportCategoria, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel19, javax.swing.GroupLayout.Alignment.LEADING))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel19)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPrecioMin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecioMax, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnFiltrarPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel26)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cbOrden, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(btnFiltroCat, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cbReportCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel18)
                .addGap(18, 18, 18)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel20)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel21)
                .addContainerGap(77, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, 1696, Short.MAX_VALUE)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(Formulario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(141, 141, 141))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 707, Short.MAX_VALUE)
                    .addComponent(Formulario, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(53, 53, 53))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 1613, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, 858, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
    }//GEN-LAST:event_txtNombreActionPerformed

    private void txtDescripcionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDescripcionActionPerformed
    }//GEN-LAST:event_txtDescripcionActionPerformed

    private void cbCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbCategoriaActionPerformed
    }//GEN-LAST:event_cbCategoriaActionPerformed

    // Evento del botón Guardar: Crea productos nuevos o actualiza existentes según el valor de txtId
    // Si txtId="Auto" -> Crea nuevo producto con ID autogenerado | Si txtId=número -> Actualiza producto existente
    // Valida: campos completos, formato numérico correcto, valores no negativos. Persiste cambios automáticamente
    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        String nombre = txtNombre.getText().trim();
        String desc = txtDescripcion.getText().trim();
        String strPrecio = txtPrecio.getText().trim();
        String strStock = txtStock.getText().trim();
        String rutaImagen = rutaImagenActual.trim();
        Categorias cat = (Categorias) cbCategoria.getSelectedItem();

        if (nombre.isEmpty() || desc.isEmpty() || strPrecio.isEmpty() || strStock.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Si rutaImagen esta vacia, usar imagen por defecto
        if (rutaImagen.isEmpty()) {
            rutaImagen = "/fotos/producto.png";
        }

        try {
            double precio = Double.parseDouble(strPrecio);
            int stock = Integer.parseInt(strStock);

            if (!Double.isFinite(precio) || precio < 0 || stock < 0) {
                javax.swing.JOptionPane.showMessageDialog(this, "El precio debe ser finito y el stock no puede ser negativo.", "Error de Validación", javax.swing.JOptionPane.ERROR_MESSAGE);
                return;
            }
            // No permite dos productos con el mismo nombre (al editar, se ignora el propio producto)
            int idActual = txtId.getText().equals("Auto") ? -1 : Integer.parseInt(txtId.getText());
            if (st.existeNombre(nombre, idActual)) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ya existe un producto llamado \"" + nombre + "\".", "Producto repetido", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (txtId.getText().equals("Auto")){
                st.crearProducto(nombre, desc, precio, stock, cat, rutaImagen);
                st.guardarDatos();
                javax.swing.JOptionPane.showMessageDialog(this, "Producto guardado con éxito.");
                actualizarTabla(st.getProductos());

            }else{
                String strId = txtId.getText();
                int id = Integer.parseInt(strId);
                Producto pActual = st.buscarPorId(id);
                if (pActual != null) {
                    if (pActual.getStock() == 0 && stock > 0) {
                        Server.notificarDeseo(id, stock);
                    }
                    if (precio < pActual.getPrecio()) {
                        Server.notificarBajaPrecio(id, pActual.getPrecio(), precio);
                    }
                }
                int filaSeleccionada = tblProductos.getSelectedRow();
                st.actualizarProducto(nombre, desc, precio, stock, cat, id, rutaImagen);
                st.guardarDatos(); // Guardado automatico
                modeloTabla.setValueAt(nombre, filaSeleccionada, 1);
                modeloTabla.setValueAt(desc, filaSeleccionada, 2);
                modeloTabla.setValueAt(precio, filaSeleccionada, 3);
                modeloTabla.setValueAt(stock, filaSeleccionada, 4);
                modeloTabla.setValueAt(cat, filaSeleccionada, 5);
                javax.swing.JOptionPane.showMessageDialog(this, "Producto actualizado correctamente.");
                actualizarTabla(st.getProductos());
            }
            
            limpiarCampos();
        } catch (NumberFormatException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Precio y Stock deben ser números válidos.", "Error de Formato", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    
    }//GEN-LAST:event_btnGuardarActionPerformed

    // Evento del botón Actualizar: Carga datos del producto seleccionado desde la tabla al formulario
    // NO modifica el producto, solo prepara el formulario para edición. El guardado se hace con btnGuardar
    // Muestra mensaje de advertencia si no hay producto seleccionado en la tabla
    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        
        int filaSeleccionada = tblProductos.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Seleccione un producto de la tabla para actualizar.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = modeloTabla.getValueAt(filaSeleccionada, 1).toString(); // ID ahora en índice 1
        String nombre = modeloTabla.getValueAt(filaSeleccionada, 2).toString();
        String desc = modeloTabla.getValueAt(filaSeleccionada, 3).toString();
        String ConFormatoPrecio = modeloTabla.getValueAt(filaSeleccionada, 4).toString();
        String stock = modeloTabla.getValueAt(filaSeleccionada, 5).toString();
        Categorias cat = (Categorias) modeloTabla.getValueAt(filaSeleccionada, 6);
        String precio = ConFormatoPrecio.replace("$", "").replace(".", "").trim();

        // Obtener producto completo para acceder a rutaImagen
        int idProducto = Integer.parseInt(id);
        Producto productoCompleto = st.buscarPorId(idProducto);
        String rutaImagen = (productoCompleto != null) ? productoCompleto.getRutaImagen() : "/fotos/producto.png";
        
        txtId.setText(id);
        txtNombre.setText(nombre);
        txtDescripcion.setText(desc);
        txtPrecio.setText(precio);
        txtStock.setText(stock);
        rutaImagenActual = rutaImagen;
        cbCategoria.setSelectedItem(cat);

        // Actualizar vista previa de imagen
        actualizarVistaPrevia(rutaImagen);

    }//GEN-LAST:event_btnActualizarActionPerformed

    // Limpia todos los campos del formulario llamando al método limpiarCampos()
    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void txtStockActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStockActionPerformed
    }//GEN-LAST:event_txtStockActionPerformed

    private void txtBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarActionPerformed
    }//GEN-LAST:event_txtBuscarActionPerformed

    // Evento del botón Buscar: Filtra productos por nombre usando coincidencia parcial (case-insensitive)
    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        String criterio = txtBuscar.getText().trim();
        if (criterio.isEmpty()) {
            actualizarTabla(st.getProductos());
        } else {
            actualizarTabla(st.buscarPorNombre(criterio));
        }
    }//GEN-LAST:event_btnBuscarActionPerformed

    // Evento del botón Restablecer: Quita todos los filtros y muestra el catálogo completo
    // Limpia el campo de búsqueda y recarga todos los productos del inventario en la tabla
    private void btnRestablecerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestablecerActionPerformed
        txtBuscar.setText("");
        actualizarTabla(st.getProductos());
    }//GEN-LAST:event_btnRestablecerActionPerformed

    // Evento del botón Eliminar: Elimina permanentemente el producto seleccionado
    // Solicita confirmación antes de eliminar. Persiste cambios, actualiza tabla y limpia formulario
    // Si no hay producto seleccionado, muestra mensaje de advertencia
    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // Puede haber varias filas seleccionada
        int[] filas = tblProductos.getSelectedRows();
        if (filas.length == 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Seleccione uno o más productos de la tabla para eliminar.", "Aviso", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        //Se guardan los IDs antes de borrar, porque al eliminar cambian las filas de la tabla
        List<Integer> ids = new java.util.ArrayList<>();
        for (int fila : filas) {
            ids.add((int) tblProductos.getValueAt(fila, 1)); //id en indice 1
        }
        String mensaje = filas.length == 1
                ? "¿Seguro de eliminar el producto \"" + tblProductos.getValueAt(filas[0], 2) + "\"?"
                : "¿Seguro de eliminar los " + filas.length + " productos seleccionados?";

        int confirmacion = javax.swing.JOptionPane.showConfirmDialog(this, mensaje, "Confirmar Eliminación", javax.swing.JOptionPane.YES_NO_OPTION);
        if (confirmacion == javax.swing.JOptionPane.YES_OPTION) {
            for (int id : ids) {
                st.eliminarProducto(id); //avisa a los clientes por socket
            }
            st.guardarDatos(); //Guardado automatico
            actualizarTabla(st.getProductos());
            limpiarCampos();
        }
    
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnGuardarMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnGuardarMouseClicked
    }//GEN-LAST:event_btnGuardarMouseClicked

    private void txtPrecioMinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioMinActionPerformed
    }//GEN-LAST:event_txtPrecioMinActionPerformed

    private void txtPrecioMaxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPrecioMaxActionPerformed
    }//GEN-LAST:event_txtPrecioMaxActionPerformed

    // Evento del botón Filtrar Precio: Muestra productos dentro del rango especificado [min, max]
    // Campos vacíos se interpretan como 0 (sin límite). Valida formato numérico antes de filtrar
    private void btnFiltrarPrecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarPrecioActionPerformed
        // Obtener los valores de precio min y max
        String textoMin = txtPrecioMin.getText().trim();
        String textoMax = txtPrecioMax.getText().trim();

        double precioMin = 0;
        double precioMax = 0;

        // Convertir a numeros (si estan vacios quedan en 0)
        try {
            if (!textoMin.isEmpty()) {
                precioMin = Double.parseDouble(textoMin);
            }
            if (!textoMax.isEmpty()) {
                precioMax = Double.parseDouble(textoMax);
            }

            // Filtrar productos por precio
            List<Producto> productosFiltrados = st.filtrarPorPrecio(precioMin, precioMax);
            actualizarTabla(productosFiltrados);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Por favor ingrese precios válidos",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnFiltrarPrecioActionPerformed

    private void cbReportCategoriaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbReportCategoriaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbReportCategoriaActionPerformed

    private void cbOrdenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbOrdenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbOrdenActionPerformed

    // Evento del botón Filtrar Categoría: Muestra solo productos de la categoría seleccionada
    // Obtiene la categoría del ComboBox cbOrden y actualiza la tabla con los resultados filtrados
    private void btnFiltroCatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltroCatActionPerformed
        List<Producto> productosFiltrados = st.filtrarPorCategoria(cbOrden.getSelectedItem().toString());
        actualizarTabla(productosFiltrados);
    }//GEN-LAST:event_btnFiltroCatActionPerformed

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        st.guardarDatos();
        System.exit(0);
    }//GEN-LAST:event_formWindowClosing

    // Evento del botón Seleccionar Imagen: Abre explorador para elegir imagen
    private void btnSeleccionarImgActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSeleccionarImgActionPerformed
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Seleccionar imagen del producto");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG, GIF)", "png", "jpg", "jpeg", "gif"));
        // Abrir directamente en la carpeta fotos del proyecto si existe
        File carpetaFotos = new File("src/fotos");
        if (carpetaFotos.exists()) {

            fileChooser.setCurrentDirectory(carpetaFotos);

        }
        int resultado = fileChooser.showOpenDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File archivoSeleccionado = fileChooser.getSelectedFile();
            // Usar la ruta relativa estándar del proyecto
            String rutaRelativa = "/fotos/" + archivoSeleccionado.getName();
            // Guardar ruta relativa
            rutaImagenActual = rutaRelativa;
            // Actualizar vista previa con ruta relativa
            actualizarVistaPrevia(rutaRelativa);
        }
    }//GEN-LAST:event_btnSeleccionarImgActionPerformed

    private void btnSeleccionarImgMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSeleccionarImgMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSeleccionarImgMouseClicked

    private void btnVaciarInventarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVaciarInventarioActionPerformed
        //elimina TODOS los productos despues de confirmar
        int cantidad = st.getProductos().size();
        if (cantidad == 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "El inventario ya está vacío.", "Vaciar Inventario", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirmacion = javax.swing.JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres eliminar TODOS los productos (" + cantidad + ")?\nEsta acción no se puede deshacer.",
                "Vaciar Inventario", javax.swing.JOptionPane.YES_NO_OPTION, javax.swing.JOptionPane.WARNING_MESSAGE);
        if (confirmacion == javax.swing.JOptionPane.YES_OPTION) {
            int eliminados = st.vaciarInventario(); //avisa a los clientes por socket
            st.guardarDatos(); 
            actualizarTabla(st.getProductos());
            limpiarCampos();
            javax.swing.JOptionPane.showMessageDialog(this, "Se eliminaron " + eliminados + " productos.", "Vaciar Inventario", javax.swing.JOptionPane.INFORMATION_MESSAGE);
        }
    }//GEN-LAST:event_btnVaciarInventarioActionPerformed

    private void jButton1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jButton1MouseClicked
        
        
        setEnabled(false);
        CreacionCupones cupones = new CreacionCupones(st);
        cupones.setDefaultCloseOperation(
        javax.swing.WindowConstants.DISPOSE_ON_CLOSE
        );
        cupones.setAlwaysOnTop(true);
        cupones.addWindowListener(new java.awt.event.WindowAdapter() {
        @Override
        public void windowClosed(java.awt.event.WindowEvent e) {
            Dashboard.this.setEnabled(true);
            Dashboard.this.toFront();
        }
        });
        
        cupones.setLocationRelativeTo(this);
        cupones.setVisible(true);
        
    }//GEN-LAST:event_jButton1MouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed
    private void btnOfertasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnOfertasMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_btnOfertasMouseClicked

    private void btnOfertasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOfertasActionPerformed
        if (vistaOfertas == null || !vistaOfertas.isDisplayable()) {
            vistaOfertas = new VistaOfertas(st);
        }
        vistaOfertas.setVisible(true);
        vistaOfertas.toFront();
    }//GEN-LAST:event_btnOfertasActionPerformed

    // Copia imagen a carpeta /fotos/ y retorna ruta relativa
    private String copiarImagenAProyecto(File archivoOriginal) {
        try {
            // Crear carpeta /fotos/ si no existe
            File carpetaFotos = new File("src/fotos");
            if (!carpetaFotos.exists()) {
                carpetaFotos.mkdirs();
            }

            // Generar nombre unico basado en timestamp
            String extension = obtenerExtension(archivoOriginal.getName());
            String nombreDestino = "prod_" + System.currentTimeMillis() + extension;

            // Ruta de destino
            Path destino = Paths.get("src/fotos/" + nombreDestino);

            // Copiar archivo
            Files.copy(archivoOriginal.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);

            // Retornar ruta RELATIVA (funciona en cualquier PC)
            return "/fotos/" + nombreDestino;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Obtiene extensioon de archivo (.png, .jpg, etc.)
    private String obtenerExtension(String nombreArchivo) {
        int puntoIndex = nombreArchivo.lastIndexOf('.');
        if (puntoIndex > 0) {
            return nombreArchivo.substring(puntoIndex);
        }
        return ".png"; // Default
    }

    // Actualiza la vista previa con la imagen seleccionada
    private void actualizarVistaPrevia(String rutaImagen) {
        try {
            // Convertir ruta relativa a absoluta
            String rutaCompleta = "src" + rutaImagen;
            File archivoImagen = new File(rutaCompleta);

            if (archivoImagen.exists()) {
                // Cargar imagen
                ImageIcon iconoOriginal = new ImageIcon(archivoImagen.getAbsolutePath());

                // Escalar imagen para que quepa en lblVistaPrevia 
                Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(
                    130, 130, Image.SCALE_SMOOTH
                );

                // Mostrar en vista previa
                lblVistaPrevia.setIcon(new ImageIcon(imagenEscalada));
                lblVistaPrevia.setText(""); // Quitar texto "Vista previa"
            } else {
                lblVistaPrevia.setIcon(null);
                lblVistaPrevia.setText("Imagen no encontrada");
            }

        } catch (Exception e) {
            lblVistaPrevia.setIcon(null);
            lblVistaPrevia.setText("Error al cargar");
        }
    }

    // Metodo helper para cargar imagen y escalarla
    private ImageIcon cargarImagenMiniatura(String rutaImagen, int ancho, int alto) {
        try {
            // Convertir ruta relativa a absoluta
            String rutaCompleta = "src" + rutaImagen;
            File archivoImagen = new File(rutaCompleta);

            if (archivoImagen.exists()) {
                ImageIcon iconoOriginal = new ImageIcon(archivoImagen.getAbsolutePath());
                Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(
                    ancho, alto, Image.SCALE_SMOOTH
                );
                return new ImageIcon(imagenEscalada);
            } else {
                // Si no existe, intentar con imagen por defecto
                File imagenDefault = new File("src/fotos/producto.png");
                if (imagenDefault.exists()) {
                    ImageIcon iconoDefault = new ImageIcon(imagenDefault.getAbsolutePath());
                    Image imagenEscalada = iconoDefault.getImage().getScaledInstance(
                        ancho, alto, Image.SCALE_SMOOTH
                    );
                    return new ImageIcon(imagenEscalada);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Renderer personalizado para mostrar imagenes en las tablas
    class ImageRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            JLabel label = new JLabel();
            label.setHorizontalAlignment(JLabel.CENTER);

            if (value instanceof ImageIcon) {
                label.setIcon((ImageIcon) value);
            }

            if (isSelected) {
                label.setBackground(table.getSelectionBackground());
                label.setOpaque(true);
            }

            return label;
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Formulario;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnFiltrarPrecio;
    private javax.swing.JButton btnFiltroCat;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnOfertas;
    private javax.swing.JButton btnRestablecer;
    private javax.swing.JButton btnSeleccionarImg;
    private javax.swing.JButton btnVaciarInventario;
    private javax.swing.JComboBox<String> cbCategoria;
    private javax.swing.JComboBox<String> cbOrden;
    private javax.swing.JComboBox<String> cbReportCategoria;
    private javax.swing.JButton jButton1;
    private javax.swing.JFrame jFrame1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanelVistaPrevia;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lblMenuCarritos;
    private javax.swing.JLabel lblMenuPedidos;
    private javax.swing.JLabel lblMenuProductos;
    private javax.swing.JLabel lblMenuVentas;
    private javax.swing.JLabel lblVistaPrevia;
    private javax.swing.JTable tblProductos;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtDescripcion;
    private javax.swing.JTextField txtId;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtPrecioMax;
    private javax.swing.JTextField txtPrecioMin;
    private javax.swing.JTextField txtStock;
    // End of variables declaration//GEN-END:variables

// Métodos auxiliares

    // Carga todas las categorías disponibles en el ComboBox del panel de reportes
    // Agrega "Todas" como primera opción para mostrar el inventario completo
    private void cargarCategoriasEnReportes() {
        Categorias[] todasLasCategorias = Categorias.values();
        int cantidadCategorias = todasLasCategorias.length;
        String[] opcionesReporte = new String[cantidadCategorias + 1];
        opcionesReporte[0] = "Todas";
        for (int i = 0; i < cantidadCategorias; i++) {
            String nombreCategoria = todasLasCategorias[i].toString();
            opcionesReporte[i + 1] = nombreCategoria;
        }
        cbReportCategoria.setModel(new javax.swing.DefaultComboBoxModel<>(opcionesReporte));
    }

    // Carga todas las categorías disponibles en el ComboBox de filtrado por categoría
    // Similar a cargarCategoriasEnReportes(), incluye "Todas" como primera opción
    private void cargarCategoriasEnOrden() {
        Categorias[] todasLasCategorias = Categorias.values();
        int cantidadCategorias = todasLasCategorias.length;
        String[] opcionesReporte = new String[cantidadCategorias + 1];
        opcionesReporte[0] = "Todas";
        for (int i = 0; i < cantidadCategorias; i++) {
            String nombreCategoria = todasLasCategorias[i].toString();
            opcionesReporte[i + 1] = nombreCategoria;
        }
        cbOrden.setModel(new javax.swing.DefaultComboBoxModel<>(opcionesReporte));
    }
    // Resetea el formulario a su estado inicial para permitir crear un nuevo producto
    // Vacía campos de texto, resetea txtId="Auto", deselecciona categoría y limpia selección de tabla
    private void limpiarCampos() {
        txtId.setText("Auto");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        rutaImagenActual = "/fotos/producto.png";
        cbCategoria.setSelectedIndex(0);
        tblProductos.clearSelection();
        lblVistaPrevia.setIcon(null);
        lblVistaPrevia.setText("Vista previa");
    }

    // Actualiza panel de reportes laterales con estadísticas calculadas de la categoría seleccionada
    // Calcula y muestra: precio promedio, producto con menor stock y valor total del inventario (formato CLP)
    // Utiliza los métodos de cálculo matemático de SistemaTienda 
    private void actualizarReportes() {
        String categoriaSeleccionada = (String) cbReportCategoria.getSelectedItem();

        if (categoriaSeleccionada == null) {
            return;
        }

        // Formateador de moneda chilena (CLP)
        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

        // Precio promedio
        double precioPromedio = st.calcularPrecioPromedio(categoriaSeleccionada);
        jLabel17.setText("Precio Promedio: " + formatoCLP.format(precioPromedio));

        // Encontrar producto con menor stock
        Producto productoMenorStock = st.obtenerProductoMenorStock(categoriaSeleccionada);

        if (productoMenorStock != null) {
            String nombreProducto = productoMenorStock.getNombre();
            int cantidadStock = productoMenorStock.getStock();
            jLabel18.setText("Menor Stock: " + nombreProducto + " (" + cantidadStock + " unidades)");
        } else {
            jLabel18.setText("Menor Stock: -");
        }

        // Calculo total de productos
        jLabel22.setText(Integer.toString(st.calcularTotalProductos()));
        jLabel21.setText("Total Productos: " + Integer.toString(st.calcularTotalProductos()));
        // calculo total de inventario
        jLabel24.setText("$"+Double.toString(st.calcularValorTotalInventario()));
        jLabel20.setText("Valor Total Inventario: $" + Double.toString(st.calcularValorTotalInventario()));           
        // Calcular total de inventario
        double valorTotal = st.calcularValorTotalInventario();
        jLabel20.setText("Valor Total Inventario: " + formatoCLP.format(valorTotal));

        // Contar total de productos
        int totalProductos = st.getProductos().size();
        jLabel21.setText("Total Productos: " + totalProductos);
    }
    
    // Actualiza los 3 paneles KPIs del header con estadísticas dinámicas del inventario completo
    // Panel 1: Total productos | Panel 2: Valor total CLP | Panel 3: Stock crítico (<10 unidades)
    // Característica extra: KPIs en tiempo real que se actualizan con cada cambio en el inventario
    private void actualizarPanelesSuperiores() {
        // Panel 1 Total de productos
        int totalProductos = st.getProductos().size();
        jLabel22.setText(String.valueOf(totalProductos));

        // Panel 2 Valor total del inventario
        String valorTotal = st.obtenerValorTotalFormateado();
        jLabel24.setText(valorTotal);

        // Panel 3 Productos con stock critico (menos de 10 unidades)
        int stockCritico = 0;
        for (Producto p : st.getProductos()) {
            if (p.getStock() < 10) {
                stockCritico++;
            }
        }
        jLabel27.setText(String.valueOf(stockCritico));
    }

    // Método central de visualización: Actualiza la tabla con la lista de productos recibida
    // Proceso: Limpia filas -> Agrega productos con precios en formato CLP ->  Refresca reportes y paneles
    // Invocado automáticamente tras: crear, actualizar, eliminar, buscar o filtrar productos
    public void actualizarTabla(List<Producto> lista) {
        modeloTabla.setRowCount(0);
        NumberFormat formatoCLP = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

        for (Producto p : lista) {
            // Cargar imagen en miniatura (60x60)
            ImageIcon imagenProducto = cargarImagenMiniatura(p.getRutaImagen(), 60, 60);

            modeloTabla.addRow(new Object[]{
                imagenProducto,  // Imagen
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                formatoCLP.format(p.getPrecioBase()),
                p.getStock(),
                p.getCategoria(),
                st.textoEsperando(p.getId())
            });
        }
        actualizarReportes();
        actualizarPanelesSuperiores();

    }
    // Verifica si una categoría tiene al menos un producto con stock disponible (stock > 0)
    // Retorna true si "Todas" o si encuentra algún producto con stock. Retorna false si todos tienen stock=0
    private boolean revisarStock(String nombreCategoria){
        if (nombreCategoria.equals("Todos")){
            return true;
        }
        List<Producto> productos = st.filtrarPorCategoria(nombreCategoria);
        for (Producto p: productos){
            if (p.getStock()!= 0){
                return true;
            }
        }
        return false;
    }
    // Configura el ComboBox de categorías para indicar visualmente cuáles no tienen stock disponible
    // Categorías sin stock: se muestran en gris con texto "(Sin stock)" y no se pueden seleccionar
    // Al intentar seleccionar una categoría vacía, muestra advertencia y vuelve a "Todas"
    private void deshabilitarCategorias(){
        cbOrden.setRenderer(new DefaultListCellRenderer(){
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus){
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    String nombreCategoria = value.toString();
                    if (!"Todas".equals(nombreCategoria) && !revisarStock(nombreCategoria) ){
                        c.setForeground(Color.LIGHT_GRAY);
                        c.setBackground(Color.DARK_GRAY);
                        ((JLabel) c).setText(nombreCategoria + " (Sin stock)");
                    }else{
                        c.setForeground(isSelected ? list.getSelectionForeground() : list.getForeground());
                        c.setBackground(isSelected ? list.getSelectionBackground() : list.getBackground());
                        ((JLabel) c).setText(nombreCategoria);
                    }
                } 
                return c;      
            }
        });
        cbOrden.addActionListener(e -> {
            Object item = cbOrden.getSelectedItem();
            if (item == null) return;
            String nombreCategoria= item.toString();

            if (!"Todas".equals(nombreCategoria) && !revisarStock(nombreCategoria) ){
                cbOrden.setSelectedIndex(0);
                javax.swing.JOptionPane.showMessageDialog(
                this,
                "La categoría '" + nombreCategoria + "' no tiene stock disponible.",
                "Categoría sin stock",
                javax.swing.JOptionPane.WARNING_MESSAGE
                );
            }

        });
    }
    public void actualizarColumnaEsperando() {
        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
            Object id = modeloTabla.getValueAt(fila, 1);
            if (id instanceof Integer) { 
                modeloTabla.setValueAt(st.textoEsperando((Integer) id), fila, 7);
            }
        }
    }

    private void configurarTabla() {
        // Habilitar ordenamiento por columnas
        tblProductos.setAutoCreateRowSorter(true);
        //Seleccionar filas completas y varias a la vez para eliminar varios productos
        tblProductos.setColumnSelectionAllowed(false);
        tblProductos.setRowSelectionAllowed(true);
        tblProductos.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    }

    // Implementa búsqueda dinámica: filtra productos instantáneamente mientras el usuario escribe
    private void configurarBusquedaEnTiempoReal() {
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrarEnTiempoReal();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrarEnTiempoReal();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrarEnTiempoReal();
            }

            private void filtrarEnTiempoReal() {
                String criterio = txtBuscar.getText().trim();
                if (criterio.isEmpty()) {
                    actualizarTabla(st.getProductos());
                } else {
                    actualizarTabla(st.buscarPorNombre(criterio));
                }
            }
        });
    }
}
