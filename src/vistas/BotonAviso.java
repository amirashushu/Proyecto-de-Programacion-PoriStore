package vistas;

import entidades.Cliente;
import entidades.Producto;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import logica.GestorSesion;
import logica.SistemaTienda;

//Boton "Avísame cuando llegue" de las tarjetas sin stock, esta aqui para no repetirlo en cada vista
public final class BotonAviso {

    private BotonAviso() {
    }

    //Convierte el boton de una tarjeta sin stock en el boton de aviso
    public static void configurar(JButton boton, Producto p, SistemaTienda st, Component padre) {
        for (ActionListener anterior : boton.getActionListeners()) {
            boton.removeActionListener(anterior);
        }
        boton.setBackground(new Color(51, 51, 51));
        pintar(boton, p);
        boton.addActionListener(e -> suscribir(boton, p, st, padre));
    }

    private static void pintar(JButton boton, Producto p) {
        Cliente cliente = GestorSesion.getClienteActual();
        boolean activo = cliente != null && cliente.estaSuscrito(p.getId());
        boton.setText(activo ? "Aviso activado" : "Avísame cuando llegue");
    }

    //Guarda la suscripcion en el cliente y se la envia al servidor
    private static void suscribir(JButton boton, Producto p, SistemaTienda st, Component padre) {
        Cliente cliente = GestorSesion.getClienteActual();
        if (cliente == null) {
            JOptionPane.showMessageDialog(padre, "Debes iniciar sesión para recibir avisos.", "Inicia sesión", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (cliente.estaSuscrito(p.getId())) {
            JOptionPane.showMessageDialog(padre, "Ya activaste el aviso de " + p.getNombre() + ".");
            return;
        }
        cliente.suscribirReposicion(p.getId());
        st.guardarDatos();
        hostCliente.HostCliente.enviarSuscripcion(p.getId(), cliente.getRut());
        pintar(boton, p);
        JOptionPane.showMessageDialog(padre, "Te avisaremos cuando " + p.getNombre() + " vuelva a tener stock.");
    }
}
