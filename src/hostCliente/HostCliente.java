package hostCliente;
import entidades.Categorias;
import entidades.Inventario;
import entidades.Producto;
import java.io.*;
import java.net.*;
import java.util.regex.*;
import javax.swing.JOptionPane;
import logica.GestorSesion;
import logica.SistemaTienda;

public class HostCliente {
    private static String getHost() {
        return System.getProperty("poristore.server.host", "127.0.0.1");
    }
    private static final int PORT = 65432;
    private static PrintWriter serverOut;
    private static vistas.VistaPrincipal vistaPrincipalActiva;
    private static vistas.Chat chatActivo;
    
    public static void setChatActivo(vistas.Chat chat) {
        chatActivo = chat;
    }
    public static void setVistaPrincipal(vistas.VistaPrincipal vista) {
        vistaPrincipalActiva = vista;
    }
    
    public void initHost(SistemaTienda st){
        while (true) {
            String host = getHost();
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(host, PORT));
                System.out.println("[+] Conectado exitosamente al servidor.");
                handleConnection(socket, st);
            } catch (ConnectException e) {
                System.err.println("[!] Servidor no disponible en " + host + ":" + PORT + ". Reintentando en 3 segundos...");
            } catch (IOException e) {
                System.err.println("Error en el cliente: " + e.getMessage() + ". Reintentando en 3 segundos...");
            }
            try {
                Thread.sleep(3000);
            } catch (InterruptedException ie) {
                break;
            }
        }
    }
    
    
    private static void handleConnection(Socket socket, SistemaTienda st) {
        Inventario invent = st.getInventario();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {
            serverOut = out;
            enviarSuscripciones(); 
            // Hilo para recibir mensajes
            Thread receiveThread = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        if (line.trim().isEmpty()) continue;

                        String type = extractJsonField(line, "type");
                        
                        if ("data_exchange".equals(type)) {
                            String cantidadStr = extractJsonField(line, "numero");
                            String idStr = extractJsonField(line, "texto");
                            
                            int cantidad = Integer.parseInt(cantidadStr.trim());
                            int id = Integer.parseInt(idStr.trim());
                            Producto p = invent.buscarPorId(id);
                            if (p != null) {
                                p.setStock(cantidad);
                                System.out.println("[Cliente] Stock actualizado para producto ID " + id + ": " + cantidad);
                            }
                        } else if ("cupon_sync".equals(type)) {
                            try {
                                String codigo = extractJsonField(line, "codigo");
                                double porcentaje = Double.parseDouble(extractJsonField(line, "porcentaje"));
                                int usos = Integer.parseInt(extractJsonField(line, "usos"));
                                int dias = Integer.parseInt(extractJsonField(line, "dias"));
                                java.time.LocalDate creacion = java.time.LocalDate.parse(extractJsonField(line, "creacion"));
                                st.sincronizarCupon(new entidades.Cupon(codigo, porcentaje, usos, dias, creacion));
                            } catch (RuntimeException e) {
                                System.err.println("Error sincronizando cupón: " + e.getMessage());
                            }
                            
                        } else if ("message".equals(type)) {
                            String content = extractJsonField(line, "content");
                            System.out.println("\n[Servidor]: " + content);
                            
                            if (chatActivo != null){
                                java.awt.EventQueue.invokeLater(() -> {
                                chatActivo.agregarMensaje("PorIA", content, false);
                            });
                            }
                            
                        }else if ("get_producto".equals(type)){
                            String idStr = extractJsonField(line, "id");
                            String nombre = extractJsonField(line, "nombre");
                            String descripcion = extractJsonField(line, "descripcion");
                            String precioStr = extractJsonField(line, "precio");
                            String categoria = extractJsonField(line, "categoria");
                            String stockStr = extractJsonField(line, "stock");
                            String rutaImagen = extractJsonField(line, "rutaImagen");
                            
                            int id = Integer.parseInt(idStr.trim());
                            double precio = Double.parseDouble(precioStr.trim());
                            int stock =  Integer.parseInt(stockStr.trim());
                            boolean existia=false;
                            for (Producto p : invent.getProductos()){
                                if (p.getId() == id){
                                    existia = true;
                                    break;
                                }
                            }
                            if (existia){
                                invent.actualizarProductoCliente(nombre, descripcion, precio, stock, Categorias.valueOf(categoria), id, rutaImagen);
                                System.out.println("[Cliente] Producto actualizado: " + nombre + " (ID " + id + ")");
                            }else{
                                invent.reCrearProducto(id, nombre, descripcion, precio, stock, Categorias.valueOf(categoria), rutaImagen);
                                System.out.println("[Cliente] Producto agregado al inventario: " + nombre + " (ID " + id + ")");
                            }   
                            Producto conOferta = invent.buscarPorId(id);
                            String ofertaStr = extractJsonField(line, "oferta");
                            String ofertaHasta = extractJsonField(line, "oferta_hasta");
                            if (conOferta != null) {
                                if (ofertaStr != null && !ofertaStr.isEmpty() && ofertaHasta != null && !ofertaHasta.isEmpty()) {
                                    conOferta.setOferta(Double.parseDouble(ofertaStr), java.time.LocalDate.parse(ofertaHasta));
                                } else {
                                    conOferta.quitarOferta();
                                }
                            }
                        }else if ("eliminar".equals(type)){
                            String idStr = extractJsonField(line, "id");
                            int id = Integer.parseInt(idStr.trim());
                            invent.eliminarProducto(id);
                            System.out.println("[Cliente] Producto eliminado (ID " + id + ")");

                        }else if ("agregar_carro".equals(type)) {
                            int id = Integer.parseInt(extractJsonField(line, "id"));
                            int cantidad = Integer.parseInt(extractJsonField(line, "cantidad"));

                            java.awt.EventQueue.invokeLater(() -> {
                                Producto p = invent.buscarPorId(id);
                                if (p != null && chatActivo != null) {
                                    chatActivo.setAlwaysOnTop(false);
                                    
                                    int confirmar = JOptionPane.showConfirmDialog(
                                        chatActivo, 
                                        "¿Desea agregar " + cantidad + " unidad(es) de " + p.getNombre() + " al carrito?",
                                        "Agregar al Carrito", 
                                        JOptionPane.YES_NO_OPTION, 
                                        JOptionPane.QUESTION_MESSAGE
                                    );
                                    if (confirmar == JOptionPane.YES_OPTION) {
                                        boolean exito = st.obtenerCarritoActual().agregarProCarrito(p, cantidad);
                                        if (exito) {
                                            st.guardarDatos();
                                            JOptionPane.showMessageDialog(chatActivo, "¡" + p.getNombre() + " agregado al carrito!", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                                        } else {
                                            JOptionPane.showMessageDialog(chatActivo, "No hay stock suficiente disponible.", "Sin stock", JOptionPane.WARNING_MESSAGE);
                                        }
                                    }
                                    
                                    // Reactivar alwaysOnTop después de cerrar el diálogo
                                    chatActivo.setAlwaysOnTop(true);
                                }
                            });

                         }else if ("pedido".equals(type)){
                            String numero = extractJsonField(line, "numero");
                            String estado = extractJsonField(line, "estado");
                            String texto = "Pendiente".equals(estado)
                                    ? "¡Compra confirmada! Tu pedido N° " + numero + " quedó Pendiente."
                                    : "Tu pedido N° " + numero + " ahora está: " + estado;
                            java.awt.EventQueue.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(
                                    null, texto, "Estado de tu pedido", javax.swing.JOptionPane.INFORMATION_MESSAGE));
                        
                         }else if ("cupones".equals(type)) {
                            String lista = extractJsonField(line, "lista");
                            java.util.List<entidades.Cupon> delAdmin = new java.util.ArrayList<>();
                            if (lista != null && !lista.isEmpty()) {
                                for (String texto : lista.split(";")) {
                                    String[] d = texto.split("\\|");
                                    delAdmin.add(new entidades.Cupon(
                                            java.net.URLDecoder.decode(d[0], java.nio.charset.StandardCharsets.UTF_8),
                                            Double.parseDouble(d[1]), Integer.parseInt(d[2]), Integer.parseInt(d[3]),
                                            java.time.LocalDate.parse(d[4])));
                                }
                            }
                            st.reemplazarCupones(delAdmin);
                         }else if ("reposicion".equals(type)) {
                            // Llego stock de un producto en el que se apreto "Avisame cuando llegue"
                            int id = Integer.parseInt(extractJsonField(line, "id"));
                            String run = extractJsonField(line, "run");
                            Producto repuesto = st.buscarPorId(id);
                            entidades.Cliente suscrito = GestorSesion.getClienteActual();
                            if (repuesto != null && suscrito != null && suscrito.getRut().equals(run)) {
                                suscrito.quitarSuscripcion(id);
                                st.guardarDatos();
                                java.awt.EventQueue.invokeLater(() -> avisarReposicion(st, repuesto));
                            }
                         }else if ("deseo".equals(type)) {
                            try {
                                String idStr = extractJsonField(line, "id");
                                String stockStr = extractJsonField(line, "stock");
                                int id = Integer.parseInt(idStr);
                                Producto prod = st.buscarPorId(id);
                                entidades.Cliente cliente = GestorSesion.getClienteActual();

                                if (prod != null && cliente != null) {
                                    String nombre = prod.getNombre();
                                
                                    if ((cliente.tieneEnDeseos(nombre) || cliente.tieneEnDeseos(idStr)) && !cliente.estaSuscrito(id)) {
                                        java.awt.EventQueue.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(
                                            null, "¡Ha vuelto tu producto preferido " + nombre + "! Se han agregado " + stockStr + " unidades.", 
                                            "Lista de deseos", javax.swing.JOptionPane.INFORMATION_MESSAGE));
                                    }
                                }
                            } catch (Exception e) {
                                System.err.println("Error procesando notificación de reposición: " + e.getMessage());
                            }
                         } else if ("baja_precio".equals(type)) {
                            try {
                                String idStr = extractJsonField(line, "id");
                                String anteriorStr = extractJsonField(line, "precioAnterior");
                                String nuevoStr = extractJsonField(line, "precioNuevo");
                                int id = Integer.parseInt(idStr);
                                Producto prod = st.buscarPorId(id);
                                entidades.Cliente cliente = GestorSesion.getClienteActual();

                                if (prod != null && cliente != null) {
                                    String nombre = prod.getNombre();
                                    if (cliente.tieneEnDeseos(nombre) || cliente.tieneEnDeseos(idStr)) {
                                        String aviso = "El producto \"" + nombre + "\" que tienes en tu lista de deseos ha bajado de precio:\n\n"
                                                     + "Precio anterior: $" + anteriorStr + "\n"
                                                     + "Precio nuevo: $" + nuevoStr;
                                        java.awt.EventQueue.invokeLater(() -> javax.swing.JOptionPane.showMessageDialog(
                                            null, aviso, "Rebaja de precio", javax.swing.JOptionPane.INFORMATION_MESSAGE));
                                    }
                                }
                            } catch (Exception e) {
                                System.err.println("Error procesando aviso de baja de precio: " + e.getMessage());
                            }
                         }

                        // Refrescar automáticamente la pantalla del catálogo si la vista está abierta
                        if (vistaPrincipalActiva != null) {
                            java.awt.EventQueue.invokeLater(() -> {
                                vistaPrincipalActiva.cargarCatalogoProductos();
                            });
                        }
                    }
                } catch (IOException e) {
                    System.out.println("\n[-] Desconectado del servidor.");
                }
            });
            receiveThread.setDaemon(true);
            receiveThread.start();
            receiveThread.join();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error en la conexión: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
   
    public static void notificarPeticion (int id, int cant){
        broadcast(createJsonData(cant, String.valueOf(id)));
    }
    public static void notificarChat(String msg){
        if (serverOut==null && chatActivo!=null){
            java.awt.EventQueue.invokeLater(() -> {
                chatActivo.agregarMensaje("Server", "Error de conexión, verifique su conexión con el servidor", false);
            });
        }
        broadcast(createJsonMessage(msg));
    }
    // Envia al servidor el carrito completo para que el admin lo vea en "Carritos activos" y calcule lo reservado
    // Productos van como "idProducto x cantidad" separados por coma, por ejemplo "1x2,3x1"
    public static void notificarCarrito(entidades.Carro carro, entidades.EntregaPedido entrega) {
        StringBuilder productos = new StringBuilder();
        for (java.util.Map.Entry<Producto, Integer> entrada : carro.getCarritoProductos().entrySet()) {
            if (productos.length() > 0) {
                productos.append(",");
            }
            productos.append(entrada.getKey().getId()).append("x").append(entrada.getValue());
        }
        String run = carro.getRun() != null ? carro.getRun() : "-";
        
        //extraer los datos de entrega verificando que no sean nulos
        String metodo = (entrega != null && entrega.getMetodoEntrega() != null) ? entrega.getMetodoEntrega() : "";
        String region = (entrega != null && entrega.getRegión() != null) ? entrega.getRegión() : "";
        String ciudad = (entrega != null && entrega.getCiudad() != null) ? entrega.getCiudad() : "";
        String calle = (entrega != null && entrega.getCalle() != null) ? entrega.getCalle() : "";
        String numero = (entrega != null && entrega.getNumero() != null) ? entrega.getNumero() : "";
        String cel = (entrega != null && entrega.getCel() != null) ? entrega.getCel() : "";
        String comentarios = (entrega != null && entrega.getComentarios() != null) ? entrega.getComentarios() : "";
        int costoEnvio = entrega != null ? entrega.getCostoEnvio() : 0;
        String cupon = carro.getCupon() != null ? carro.getCupon().getCodigo() : "";
        String cuponPorcentaje = carro.getCupon() != null ? String.valueOf(carro.getCupon().getPorcentaje()) : "";

        String json = "{\"type\": \"carrito\", \"id\": \"" + escapeJson(carro.getIdSesion()) + "\", "
                + "\"cliente\": \"" + escapeJson(carro.getNombre()) + "\", "
                + "\"run\": \"" + escapeJson(run) + "\", "
                + "\"estado\": \"" + escapeJson(carro.getEstado()) + "\", "
                + "\"productos\": \"" + productos + "\", "
                + "\"metodo_entrega\": \"" + escapeJson(metodo) + "\", "
                + "\"region\": \"" + escapeJson(region) + "\", "
                + "\"ciudad\": \"" + escapeJson(ciudad) + "\", "
                + "\"calle\": \"" + escapeJson(calle) + "\", "
                + "\"numero\": \"" + escapeJson(numero) + "\", "
                + "\"cel\": \"" + escapeJson(cel) + "\", "
                + "\"comentarios\": \"" + escapeJson(comentarios) + "\", "
                + "\"costo_envio\": " + costoEnvio + ", "
                + "\"cupon\": \"" + escapeJson(cupon) + "\", "
                + "\"cupon_porcentaje\": \"" + cuponPorcentaje + "\"}";
        broadcast(json);
    }
    
    //Le pide al servidor que avise cuando el producto vuelva a tener stock
    public static void enviarSuscripcion(int idProducto, String run) {
        if (serverOut != null) {
            broadcast("{\"type\": \"suscripcion\", \"producto\": \"" + idProducto + "\", \"run\": \"" + escapeJson(run) + "\"}");
        }
    }

    //Envia todas las suscripciones pendientes del cliente 
    public static void enviarSuscripciones() {
        entidades.Cliente cliente = GestorSesion.getClienteActual();
        if (cliente == null) {
            return;
        }
        for (Integer id : new java.util.ArrayList<>(cliente.getSuscripciones())) {
            enviarSuscripcion(id, cliente.getRut());
        }
    }

    //Aviso de reposicion con boton para agregar el producto al carrito
    private static void avisarReposicion(SistemaTienda st, Producto p) {
        Object[] opciones = {"Agregar al carrito", "Cerrar"};
        int elegido = JOptionPane.showOptionDialog(null, "¡" + p.getNombre() + " ya está disponible!", "Producto disponible",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opciones, opciones[0]);
        if (elegido != 0) {
            return;
        }
        if (st.obtenerCarritoActual().agregarProCarrito(p, 1)) {
            st.guardarDatos();
            logica.GestorReserva.iniciar(st.obtenerCarritoActual(), st); //mismo tiempo de reserva que "Agregar"
            JOptionPane.showMessageDialog(null, p.getNombre() + " se agregó a tu carrito.");
        } else {
            JOptionPane.showMessageDialog(null, "No hay stock suficiente de " + p.getNombre() + ".", "Sin stock", JOptionPane.WARNING_MESSAGE);
        }
    }

    private static void broadcast(String mensajeJson) {        
        if (serverOut != null) {
            serverOut.println(mensajeJson); // Envía el mensaje al servidor
            serverOut.flush();
        } else {
            System.err.println("[!] Error: No hay conexión activa con el servidor.");
        }
    }


    // Método para crear JSON de intercambio de datos
    private static String createJsonData(int numero, String texto) {
        return "{\"type\": \"data_exchange\", \"numero\": " + numero + ", \"texto\": \"" + escapeJson(texto) + "\"}";
    }
 

    // Método para escapar caracteres especiales en JSON
    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }

    // Método simple para extraer campos de JSON (sin librerías externas)
    private static String extractJsonField(String json, String fieldName) {
        // Para campos de texto (string)
        Pattern stringPattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher stringMatcher = stringPattern.matcher(json);
        if (stringMatcher.find()) {
            return unescapeJson(stringMatcher.group(1));
        }

        // Para campos numéricos
        Pattern numberPattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*(-?\\d+)");
        Matcher numberMatcher = numberPattern.matcher(json);
        if (numberMatcher.find()) {
            return numberMatcher.group(1);
        }

        return null;
    }
    private static String createJsonMessage(String content) {
        return "{\"type\": \"message\", \"content\": \"" + escapeJson(content) + "\"}";
    }
    // Método para desescapar caracteres JSON
    private static String unescapeJson(String text) {
        return text.replace("\\\"", "\"")
                   .replace("\\\\", "\\")
                   .replace("\\n", "\n")
                   .replace("\\r", "\r")
                   .replace("\\t", "\t");
    }
}
