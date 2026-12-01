package logica;

import entidades.Administrador;
import entidades.ApiGemini;
import entidades.Carro;
import entidades.Categorias;
import entidades.Cliente;
import entidades.EntregaPedido;
import entidades.EstadoPedido;
import entidades.Inventario;
import entidades.Pedido;
import entidades.Producto;
import entidades.Ventas;
import entidades.Cupon;
import hostCliente.HostCliente;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.io.Serializable;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Locale;
import server.Server;


public class SistemaTienda implements Serializable{
    private static final long serialVersionUID = 1L;

    
    private final ArrayList<Carro> carritos;  // Múltiples carritos (compras)
    private Carro carritoAnonimo;
    private final HashMap<String,Administrador> cuentas;
    private final HashMap<String,Cliente> clientes;  // Clientes registrados 
    private final Inventario inventario;
    private ArrayList<Ventas> ventas;
    private ArrayList<Cupon> cupones = new ArrayList<>();
    
    public SistemaTienda() {
        this.carritos = new ArrayList<>();
        this.cuentas = new HashMap<>();
        this.clientes = new HashMap<>();
        this.inventario = new Inventario();
        this.carritoAnonimo = new Carro();
        this.ventas = new ArrayList<>();
        // Crear admin por defecto si no existe
        crearAdminPorDefecto();
    }

    // Crea un administrador por defecto con credenciales admin/admin
    private void crearAdminPorDefecto() {
        String correoAdmin = "admin";
        if (!cuentas.containsKey(correoAdmin)) {
            Administrador adminDefault = new Administrador("Administrador", "admin", correoAdmin);
            cuentas.put(correoAdmin, adminDefault);
        }
    }



    // ========== GESTIÓN DE ADMINISTRADORES ==========

    // Registra un nuevo administrador en el sistema
    public boolean registrarse(String correo, String contraseña, String nombre){
        if (cuentas.containsKey(correo)){
           return false;
        }else{
            Administrador admin = new Administrador(nombre, contraseña, correo);
            cuentas.put(correo, admin);
            return true;
        }
    }

    // Valida las credenciales de un administrador
    public boolean iniciarSesion(String correo, String contraseña){
        if (cuentas.containsKey(correo)){
            if(cuentas.get(correo).validarContraseña(contraseña)){
                if (esAdmin(correo, contraseña)) {
                    return Boolean.getBoolean("poristore.server.mode")
                            && Server.iniciarEnSegundoPlano(this);
                }
                return true;
            }
        }
        return false;
    }

    // Verifica si las credenciales corresponden al admin por defecto
    public boolean esAdmin(String correo, String contraseña) {
        return correo.equals("admin") && contraseña.equals("admin");
    }

    // ========== GESTIÓN DE CLIENTES ==========

    // Registra un nuevo cliente en el sistema
    public boolean registrarCliente(String rut, String nombre, String correo, String contraseña) {
        if (clientes.containsKey(correo)) {
            return false; // Correo ya registrado
        }
        Cliente nuevoCliente = new Cliente(rut, nombre, correo, contraseña);
        clientes.put(correo, nuevoCliente);
        return true;
    }

    // Valida las credenciales de un cliente
    public boolean iniciarSesionCliente(String correo, String contraseña) {
        if (clientes.containsKey(correo)) {
            return clientes.get(correo).validarContraseña(contraseña);
        }
        return false;
    }

    // Obtiene un cliente por su correo
    public Cliente obtenerCliente(String correo) {
        return clientes.get(correo);
    }

    public HashMap<String,Cliente> getClientes() {
        return clientes;
    }
    // ========== METODOS PUENTES DE PRODUCTO ==========
    public void crearProducto(String nombre, String descrip, double precio, int stock, Categorias cat, String rutaImagen){
        inventario.crearProducto(nombre, descrip, precio, stock, cat, rutaImagen);       
    }
    public void crearProducto(String nombre, String descrip, double precio, int stock, Categorias cat){
        inventario.crearProducto(nombre, descrip, precio, stock, cat);       
    }
    public List<Producto> getProductos(){
        return inventario.getProductos();
    }
    public boolean actualizarProducto(String nombre, String descripcion, double precio, int stock, Categorias categoria, int id, String rutaImagen){
        return inventario.actualizarProducto(nombre, descripcion, precio, stock, categoria, id, rutaImagen);
  
    }
    public List<Producto> buscarPorNombre(String patron){
        return inventario.buscarPorNombre(patron);
    }
    public boolean eliminarProducto(int id){
        return inventario.eliminarProducto(id);
    }
    //elimina todos los productos (avisando a los clientes) 
    public int vaciarInventario(){
        List<Integer> ids = new ArrayList<>();
        for (Producto p : inventario.getProductos()) {
            ids.add(p.getId());
        }
        for (int id : ids) {
            inventario.eliminarProducto(id);
        }
        return ids.size();
    }
    public List<Producto> filtrarPorCategoria(String categoria){
        return inventario.filtrarPorCategoria(categoria);
    }
    public List<Producto> filtrarPorPrecio(double precioMin, double precioMax){
        return inventario.filtrarPorPrecio(precioMin, precioMax);
    }
    public double calcularValorTotalInventario() {
        return inventario.calcularValorTotalInventario();
    }
    public int calcularTotalProductos(){
        return inventario.calcularTotalProductos();
    }
    public Producto buscarPorId(int id){
        return inventario.buscarPorId(id);
    }
    // Revisa si el nombre ya lo usa otro producto (idExcluido = producto que se edita, -1 si es nuevo)
    public boolean existeNombre(String nombre, int idExcluido){
        return inventario.existeNombre(nombre, idExcluido);
    }
    // ========== GESTIÓN DE CARRITOS ==========

    public Carro obtenerCarritoActual() { //obtiene el carrito actual
        Cliente clienteActual = GestorSesion.getClienteActual();

        if (clienteActual != null) {
            //para cliente registrado
            
            // Si el cliente acaba de iniciar sesión y había metido cosas al carrito anónimo, le traspasamos ese carrito anónimo a su cuenta.
            if (!carritoAnonimo.getCarritoProductos().isEmpty()) {
                carritoAnonimo.setCliente(clienteActual);
                clienteActual.setCarritoActual(carritoAnonimo);
                carritoAnonimo = new Carro();      //se genera un nuevo carrito anónimo vacío para el sistema
            }  
            
            return clienteActual.getCarritoActual();
        } else {
            return carritoAnonimo;
        }
    }


    // Obtener carritos activos (pendientes de pago)
    public ArrayList<Carro> getCarritosActivos() {
        ArrayList<Carro> activos = new ArrayList<>();
        if (carritoAnonimo != null && carritoAnonimo.getEstado().equals("Por pagar")) {
            activos.add(carritoAnonimo);
        }
        for (Cliente cl : clientes.values()) {
            Carro c = cl.getCarritoActual();
            if (c != null && c.getEstado().equals("Por pagar") && !activos.contains(c)) {
                activos.add(c);
            }
        }
        //Carritos de los clientes conectados por socket (solo los tiene el admin)
        activos.addAll(getCarritosRemotos().values());
        return activos;
    }

    // ========== CARRITOS DE CLIENTES CONECTADOS (los recibe el servidor del admin) ==========

    private transient java.util.concurrent.ConcurrentHashMap<String, Carro> carritosRemotos;

    private java.util.concurrent.ConcurrentHashMap<String, Carro> getCarritosRemotos() {
        if (carritosRemotos == null) {
            carritosRemotos = new java.util.concurrent.ConcurrentHashMap<>();
        }
        return carritosRemotos;
    }

    // Se arma un Carro nuevo cada vez (no se modifica el anterior) para que la vista del admin no choque al leerlo
    public void actualizarCarritoRemoto(String id, String nombreCliente, String run, String estado, String productos, EntregaPedido e,
            String codigoCupon, String porcentajeCupon) {
        if (id == null) {
            return;
        }
        Carro carro = new Carro();
        // Si el cliente uso un cupon, el carrito del admin queda con el mismo descuento
        if (codigoCupon != null && !codigoCupon.isEmpty() && porcentajeCupon != null && !porcentajeCupon.isEmpty()) {
            try {
                carro.setCupon(new Cupon(codigoCupon, Double.parseDouble(porcentajeCupon), 0, 0, LocalDate.now()));
            } catch (NumberFormatException ex) {
            }
        }
        if (nombreCliente != null && !nombreCliente.equals("Anónimo")) {
            carro.setCliente(new Cliente(run == null ? "-" : run, nombreCliente, "-", ""));
        }
        if (productos != null && !productos.isEmpty()) {
            for (String par : productos.split(",")) {
                String[] partes = par.split("x");
                Producto p = inventario.buscarPorId(Integer.parseInt(partes[0].trim()));
                if (p != null) {
                    carro.getCarritoProductos().put(p, Integer.parseInt(partes[1].trim()));
                }
            }
        }

        if ("Pagado".equals(estado)) {
            // Compra confirmada, deja de estar activo y queda registrada como venta en el admin
            getCarritosRemotos().remove(id);
            if (codigoCupon != null && !codigoCupon.isEmpty()) {
                Cupon cuponUsado = buscarCuponXCodigo(codigoCupon);
                if (cuponUsado != null) {
                    cuponUsado.setUsos(cuponUsado.getUsos() - 1);
                    if (cuponUsado.getUsos() <= 0) cupones.remove(cuponUsado);
                    guardarDatos();
                    Server.notificarCupon(cuponUsado);
                }
            }
            carro.setEstado("Pagado");
            carro.congelarPrecios();
            carritos.add(carro);
            Ventas venta = new Ventas(carro, ventas.size() + 1, e, e.getCostoEnvio());
            getVentas().add(venta);
            // Cada venta confirmada genera su pedido en estado Pendiente
            Pedido pedido = new Pedido(siguienteNumeroPedido(), venta, id);
            getPedidos().add(pedido);
            guardarDatos();
            if (codigoCupon != null && !codigoCupon.isEmpty()) {
                usarCupon(codigoCupon); // el admin lleva la cuenta de usos de todos los clientes
            }
            Server.notificarPedido(pedido); 
        } else if (carro.getCarritoProductos().isEmpty()) {
            getCarritosRemotos().remove(id); // carrito vacio
        } else {
            getCarritosRemotos().put(id, carro);
        }
    }

    // Obtener carritos ya pagados (ventas realizadas)
    public ArrayList<Carro> getCarritosPagados() {
        ArrayList<Carro> pagados = new ArrayList<>();
        for (Carro c : carritos) {
            if (c.getEstado().equals("Pagado")) {
                pagados.add(c);
            }
        }
        return pagados;
    }

    // Unidades de un producto apartadas en carritos que aún no se pagan
    public int calcularReservado(Producto p) {
        int reservado = 0;
        for (Carro c : getCarritosActivos()) {
            Integer cantidad = c.getCarritoProductos().get(p);
            if (cantidad != null) {
                reservado += cantidad;
            }
        }
        return reservado;
    }

    // Obtener todos los carritos
    public ArrayList<Carro> getCarritos() {
        return carritos;
    }

    // Confirmar compra de un carrito
    public void confirmarCompra(Carro c, EntregaPedido metodoEntrega){
        int nuevoId = ventas.size() + 1;
        c.setEstado("Pagado");
        Cupon cuponCarro = c.getCupon();
        if (cuponCarro!= null){
            cuponCarro.setUsos(cuponCarro.getUsos()-1);
            this.verificarVencimientoCupon(cuponCarro);
        }
        hostCliente.HostCliente.notificarCarrito(c, metodoEntrega); // el admin la registra como venta y la saca de carritos activos
        c.congelarPrecios();
        Ventas venta = new Ventas(c, nuevoId, metodoEntrega, metodoEntrega.getCostoEnvio());//se guarda en la lista de ventas
        ventas.add(venta);
        Pedido pedido = new Pedido(siguienteNumeroPedido(), venta, c.getIdSesion());
        getPedidos().add(pedido);
        Cliente cliente = c.getCliente();
        if (cliente != null) {
            Carro nuevoCarro = new Carro();
            nuevoCarro.setCliente(cliente);
            cliente.setCarritoActual(nuevoCarro);
        } else {
            //reiniciamos el carrito anónimo
            this.carritoAnonimo = new Carro();
        }
    }

    // Cancelar compra y vaciar carrito
    public void cancelarCompra(Carro c){
        c.vaciarCarrito();
        carritos.remove(c);
        HostCliente.notificarCarrito(c, null);
    }
    

    // ========== CÁLCULOS MATEMÁTICOS ==========

    // Calcula el valor total del inventario formateado
    public String obtenerValorTotalFormateado() {
        double total = inventario.calcularValorTotalInventario();
        NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
        return formatoMoneda.format(total);
    }

    //Formato chileno 
    public static String formatoPesos(double monto) {
        NumberFormat formato = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
        formato.setMaximumFractionDigits(0);
        formato.setRoundingMode(java.math.RoundingMode.HALF_UP);
        return formato.format(monto);
    }

    // Calcula el precio promedio de productos de una categoría
    public double calcularPrecioPromedio(String categoria) {
        List<Producto> productosDeCategoria = inventario.filtrarPorCategoria(categoria);
        if (productosDeCategoria.isEmpty()) {
            return 0.0;
        }
        double sumaPrecios = 0;
        for (Producto producto : productosDeCategoria) {
            sumaPrecios += producto.getPrecio();
        }
        int cantidad = productosDeCategoria.size();
        return sumaPrecios / cantidad;
    }

    // Obtiene el producto con menor stock de una categoría
    public Producto obtenerProductoMenorStock(String categoria) {
        List<Producto> productosDeCategoria = inventario.filtrarPorCategoria(categoria);
        if (productosDeCategoria.isEmpty()) {
            return null;
        }
        Producto productoMenorStock = productosDeCategoria.get(0);

        for (Producto producto : productosDeCategoria) {
            if (producto.getStock() < productoMenorStock.getStock()) {
                productoMenorStock = producto;
            }
        }
        return productoMenorStock;
    }

    // ========== PERSISTENCIA  ==========

    // Guarda todo el sistema en archivo binario
    public void guardarDatos() {
    try {
        ObjectOutputStream salida = new ObjectOutputStream(
                new FileOutputStream(System.getProperty("poristore.data", "datosPoriStore.dat")));

        salida.writeObject(this);
        salida.close();

    } catch (IOException e) {
        e.printStackTrace();
    }
    }

    // Carga el sistema desde el archivo
    public static SistemaTienda cargarDatos() {
    try {
        ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(System.getProperty("poristore.data", "datosPoriStore.dat")));

        SistemaTienda sistema = (SistemaTienda) entrada.readObject();

        entrada.close();
        return sistema;

    } catch (Exception e) {
        return new SistemaTienda();
    }
    }

    public Inventario getInventario() {
        return inventario;
    }

    public Carro getCarritoAnonimo() {
        return carritoAnonimo;
    }

    public void setCarritoAnonimo(Carro carritoAnonimo) {
        this.carritoAnonimo = carritoAnonimo;
    }

    public ArrayList<Ventas> getVentas() {
        return ventas;
    }

    public void setVentas(ArrayList<Ventas> ventas) {
        this.ventas = ventas;
    }

    // ========== PEDIDOS ==========

    private ArrayList<Pedido> pedidos;

    // Si el .dat no trae pedidos, entonces la lista se crea vacia la primera vez
    public ArrayList<Pedido> getPedidos() {
        if (pedidos == null) {
            pedidos = new ArrayList<>();
        }
        return pedidos;
    }

    // Numero del proximo pedido, el mas alto + 1, asi nunca se repite
    private int siguienteNumeroPedido() {
        int mayor = 0;
        for (Pedido p : getPedidos()) {
            mayor = Math.max(mayor, p.getNumero());
        }
        return mayor + 1;
    }

    //Texto del estado para mostrar en pantalla 
    public static String textoEstado(EstadoPedido e) {
        return e == EstadoPedido.Preparado ? "En preparación" : e.toString();
    }

    // Cambia el estado del pedido, solo deja avanzar al siguiente
    //Devuelve el motivo si no se puede
    public String cambiarEstadoPedido(Pedido p, EstadoPedido nuevo) {
        EstadoPedido actual = p.getEstado();
        if (actual == EstadoPedido.Entregado || actual == EstadoPedido.Cancelado) {
            return "El pedido ya está " + textoEstado(actual).toLowerCase() + ", no se puede cambiar.";
        }
        if (nuevo == actual) {
            return "El pedido ya está en ese estado.";
        }
        EstadoPedido siguiente = EstadoPedido.values()[actual.ordinal() + 1];
        if (nuevo != siguiente) {
            return "Solo se puede avanzar al siguiente estado: " + textoEstado(siguiente) + ".";
        }
        p.setEstado(nuevo);
        guardarDatos();
        Server.notificarPedido(p);
        return null;
    }

    //Cancela el pedido si todavia no se despacha y devuelve sus productos al stock
    public String cancelarPedido(Pedido p) {
        EstadoPedido actual = p.getEstado();
        if (actual == EstadoPedido.Cancelado) {
            return "El pedido ya está cancelado.";
        }
        if (actual == EstadoPedido.Despachado || actual == EstadoPedido.Entregado) {
            return "No se puede cancelar un pedido que ya fue despachado.";
        }
        for (java.util.Map.Entry<Producto, Integer> entrada : p.getVenta().getCarroVenta().getCarritoProductos().entrySet()) {
            Producto producto = inventario.buscarPorId(entrada.getKey().getId());
            if (producto != null) { //si el producto se elimino del inventario, no hay stock que devolver
                producto.setStock(producto.getStock() + entrada.getValue());
                Server.notificarCreacion(producto);
            }
        }
        p.setEstado(EstadoPedido.Cancelado);
        guardarDatos();
        Server.notificarPedido(p); 
        return null;
    }
// ========== OFERTAS ==========

    private String validarOferta(double porcentaje, int dias) {
        if (!Double.isFinite(porcentaje) || porcentaje < 1 || porcentaje > 99) {
            return "El descuento debe estar entre 1 y 99 %.";
        }
        if (dias < 1) {
            return "La oferta debe durar al menos 1 día.";
        }
        return null;
    }
    public String aplicarOfertaProducto(Producto p, double porcentaje, int dias) {
        String error = validarOferta(porcentaje, dias);
        if (error != null) {
            return error;
        }
        double precioAnterior = p.getPrecio();
        p.setOferta(porcentaje, LocalDate.now().plusDays(dias));
        guardarDatos();
        Server.notificarCreacion(p); 
        double precioNuevo = p.getPrecio();
        if (precioNuevo < precioAnterior) {
            Server.notificarBajaPrecio(p.getId(), precioAnterior, precioNuevo);
        }
        return null;
    }
    
    public String aplicarOfertaCategoria(Categorias categoria, double porcentaje, int dias) {
        String error = validarOferta(porcentaje, dias);
        if (error != null) {
            return error;
        }
        int cantidad = 0;
        for (Producto p : inventario.getProductos()) {
            if (p.getCategoria() == categoria) {
                double precioAnterior = p.getPrecio();
                p.setOferta(porcentaje, LocalDate.now().plusDays(dias));
                Server.notificarCreacion(p);
                double precioNuevo = p.getPrecio();
                if (precioNuevo < precioAnterior) {
                    Server.notificarBajaPrecio(p.getId(), precioAnterior, precioNuevo);
                }
                cantidad++;
            }
        }
        if (cantidad == 0) {
            return "No hay productos en esa categoría.";
        }
        guardarDatos();
        return null;
    }
    public void quitarOferta(Producto p) {
        p.quitarOferta();
        guardarDatos();
        Server.notificarCreacion(p);
    }
    //Quita la oferta de todos los productos de una categoria, devuelve cuantos tenian oferta
    public int quitarOfertaCategoria(Categorias categoria) {
        int cantidad = 0;
        for (Producto p : inventario.getProductos()) {
            if (p.getCategoria() == categoria && p.tieneOferta()) {
                p.quitarOferta();
                Server.notificarCreacion(p);
                cantidad++;
            }
        }
        if (cantidad > 0) {
            guardarDatos();
        }
        return cantidad;
    }

    public ArrayList<Producto> getProductosConOferta() {
        ArrayList<Producto> conOferta = new ArrayList<>();
        for (Producto p : inventario.getProductos()) {
            if (p.tieneOferta()) {
                conOferta.add(p);
            }
        }
        return conOferta;
    }

    // ========== AVISOS ==========
    private java.util.HashMap<Integer, java.util.HashSet<String>> clientesEsperando;

    private java.util.HashMap<Integer, java.util.HashSet<String>> getClientesEsperando() {
        if (clientesEsperando == null) {
            clientesEsperando = new java.util.HashMap<>();
        }
        return clientesEsperando;
    }

    public synchronized void agregarEsperando(int idProducto, String run) {
        if (getClientesEsperando().computeIfAbsent(idProducto, k -> new java.util.HashSet<>()).add(run)) {
            guardarDatos();
        }
    }

    public synchronized void quitarEsperando(int idProducto, String run) {
        java.util.HashSet<String> runs = getClientesEsperando().get(idProducto);
        if (runs != null && runs.remove(run)) {
            if (runs.isEmpty()) {
                getClientesEsperando().remove(idProducto);
            }
            guardarDatos();
        }
    }

    //Copia de los RUT que esperan ese producto
    public synchronized ArrayList<String> getEsperando(int idProducto) {
        java.util.HashSet<String> runs = getClientesEsperando().get(idProducto);
        return runs == null ? new ArrayList<>() : new ArrayList<>(runs);
    }

    //Texto de la columna "Esperando" del Dashboard
    public synchronized String textoEsperando(int idProducto) {
        int n = getEsperando(idProducto).size();
        if (n == 0) {
            return "-";
        }
        return n == 1 ? "1 cliente esperando" : n + " clientes esperando";
    }

    // --- GESTOR DE CUPONES ---

    // --- AGREGAR CUPON ---
    public boolean agregarCupon(Cupon cupon) {
        for (Cupon c : cupones) {
        if (c.getCodigo().equalsIgnoreCase(cupon.getCodigo())) {
            return false; // Manejo de excepciones
        }
    }
        cupones.add(cupon);
        guardarDatos();
        Server.notificarCupon(cupon);
        return true;
    }

    /** Actualiza en el cliente la copia local de un cupón enviado por el servidor. */
    public void sincronizarCupon(Cupon cupon) {
        if (cupon == null) return;
        Cupon existente = buscarCuponXCodigo(cupon.getCodigo());
        if (existente != null) cupones.remove(existente);
        if (cupon.getUsos() > 0) cupones.add(cupon);
        guardarDatos();
    }

   
    public List<Cupon> getCupones() {
        return cupones;
    }
    public Cupon buscarCuponXCodigo(String codigo){
        for (Cupon c : cupones) {
            if(c.validarCupon(codigo)){
                return c;
            }                     
        }
        return null;
    }
    private boolean verificarVencimientoCupon(Cupon c){
        LocalDate vencimiento=c.getCreacion().plusDays(c.getDias());
            if (vencimiento.isBefore(LocalDate.now()) || c.getUsos() <= 0){
                cupones.remove(c);
                guardarDatos();
                Server.notificarCupones();
                return false;
        }
        return true;
    }
    public boolean verificarCuponesValidos (String codigo){
        if(cupones.isEmpty()){
            return false;
        }
        Cupon cupon = buscarCuponXCodigo(codigo);
        
        if(cupon != null && verificarVencimientoCupon(cupon)){
            return true;
        }
        return false;
    }
    // En el admin, descuenta un uso del cupon, si no le quedan se elimina.
    public synchronized void usarCupon(String codigo) {
        Cupon cupon = buscarCuponXCodigo(codigo);
        if (cupon == null) {
            return;
        }
        cupon.setUsos(Math.max(0, cupon.getUsos() - 1));
        if (cupon.getUsos() == 0) {
            cupones.remove(cupon);
        }
        guardarDatos();
        Server.notificarCupones();
    }

    // En el cliente, guarda la lista de cupones que manda el admin
    public void reemplazarCupones(List<Cupon> delAdmin) {
        cupones = new ArrayList<>(delAdmin);
        guardarDatos();
    }

    public boolean verificarCuponPuesto(String codigo){
        if (this.obtenerCarritoActual().getCupon() == null){
            return false;
        }
        return this.obtenerCarritoActual().getCupon().getCodigo().equals(codigo);
    }
    
}

