
package entidades;

import hostCliente.HostCliente;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Carro implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String idSesion;  // ID unico para identificar el carrito 
    private final HashMap<Producto,Integer> carritoProductos;
    private Cliente cliente;  // Cliente dueño del carrito (null si es anónimo)
    private String estado;
    private Cupon cupon;

    // Carrito empieza anónimo por defecto
    public Carro(){
        this.idSesion = UUID.randomUUID().toString();
        this.carritoProductos = new HashMap<>();
        this.cliente = null;  
        this.estado = "Por pagar";
        this.cupon = null;
    }

    //Logica carritoProductos
    public boolean agregarProCarrito(Producto p, int cant){
        int s = p.getStock();
        if (s >= cant){
            if (!carritoProductos.containsKey(p)){
                carritoProductos.put(p, cant);
            }else{
                Integer cAntiguo = carritoProductos.get(p);
                carritoProductos.put(p, cAntiguo+cant);
            }
            HostCliente.notificarPeticion(p.getId(), -cant);
            HostCliente.notificarCarrito(this, null); // el admin ve el carrito actualizado
            return true;
        }
        return false;
    }

    // Eliminar producto del carritoProductos por ID
    public boolean eliminarProductoCarrito(int id) {
        Producto productoAEliminar = null;
        for (Producto p : carritoProductos.keySet()) {
            if (p.getId() == id) {
                productoAEliminar = p;
                break;
            }
        }
        if (productoAEliminar != null) {
            int cantidad = carritoProductos.get(productoAEliminar);
            HostCliente.notificarPeticion(id, cantidad); //  Restaura stock
            carritoProductos.remove(productoAEliminar);  // Elimina del carritoProductos            
            HostCliente.notificarCarrito(this, null); // el admin ve el carrito actualizado
            return true;
        }
        return false;
    }

    public void vaciarCarrito(){
        for (Map.Entry<Producto, Integer> entrada : carritoProductos.entrySet()) {
            Producto p= entrada.getKey();
            int c = entrada.getValue();
            HostCliente.notificarPeticion(p.getId(), c);
        }
        carritoProductos.clear();
        HostCliente.notificarCarrito(this, null); // el admin ve que el carrito quedo vacio
    }

    // Cambia la cantidad de un producto ajustando el stock por la diferencia (0 = eliminar)
    public boolean actualizarCantidad(int id, int nuevaCantidad) {
        for (Producto p : carritoProductos.keySet()) {
            if (p.getId() == id) {
                if (nuevaCantidad <= 0) {
                    return eliminarProductoCarrito(id);
                }
                int diferencia = nuevaCantidad - carritoProductos.get(p);
                if (diferencia > p.getStock()) {
                    return false;
                }
                // le pide al servidor que descuente la diferencia, el servidor avisa el nuevo stock a todos
                HostCliente.notificarPeticion(id, -diferencia);
                carritoProductos.put(p, nuevaCantidad);
                HostCliente.notificarCarrito(this, null); // el admin ve la nueva cantidad
                return true;
            }
        }
        return false;
    }

    //Calculos matemáticos
    private double calcularSubTotal(){
        double total = 0.0;
        for (Map.Entry<Producto, Integer> entry : carritoProductos.entrySet()) {
            Producto producto = entry.getKey();
            int cantidad = entry.getValue();

            total += producto.getPrecio() * cantidad;
        }
        return total;
    }
    private double calcularDscCupon(){
        if (cupon == null){
            return 0.0;
        }
        return calcularSubTotal() * cupon.getPorcentaje();
    }
    
    public double calcularTotal(){
        double total = calcularSubTotal()- calcularDscCupon();
        total = total * 1.19;
        return total;
    }

    public String getIdSesion() {
        return idSesion;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    // Retorna true si es un carrito anon
    public boolean esAnonimo() {
        return cliente == null;
    }

    // Identificador completo del carrito para Admin
    public String getIdentificador() {
        if (cliente != null) {
            return cliente.getNombre() + " (" + cliente.getCorreo() + ")";
        } else {
            return "Cliente Anónimo #" + idSesion.substring(0, 8);
        }
    }

    public String getNombre() {
        return cliente != null ? cliente.getNombre() : "Anónimo";
    }

    public String getRun() {
        return cliente != null ? cliente.getRut() : null;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public HashMap<Producto, Integer> getCarritoProductos() {
        return carritoProductos;
    }

    public double getSubTotal() {
        
        return (int) calcularSubTotal();
    }

    public double getTotal() {
        return (int) calcularTotal();
    }

    public double getIVA() {
        return (int) (calcularSubTotal()-calcularDscCupon()) * 0.19;
    }
    public double getPrecioDsc() {
        return (int) calcularDscCupon();
    }
    public int getDsc(){
        if (cupon==null){
            return 0;
        }
        return (int) (cupon.getPorcentaje()*100);
    }
    
    public int getTotalProductos() {
        int totalProductos = 0;
        for (Integer cantidad : carritoProductos.values()) {
            totalProductos += cantidad;
        }
        return totalProductos;
    }

    public Cupon getCupon() {
       
        return cupon;
    }

    public void setCupon(Cupon cupon) {
        this.cupon = cupon;
    }

    public void congelarPrecios() {
        HashMap<Producto, Integer> productosCongelados = new HashMap<>();
        for (Map.Entry<Producto, Integer> entrada : carritoProductos.entrySet()) {
            Producto original = entrada.getKey();
            Producto copia = new Producto(
                    original.getId(),
                    original.getNombre(),
                    original.getDescripcion(),
                    original.getPrecio(),
                    original.getStock(),
                    original.getCategoria(),
                    original.getRutaImagen());
            productosCongelados.put(copia, entrada.getValue());
        }
        carritoProductos.clear();
        carritoProductos.putAll(productosCongelados);
    }
    
}
