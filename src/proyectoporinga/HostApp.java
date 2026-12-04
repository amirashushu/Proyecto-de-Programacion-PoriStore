package proyectoporinga;

import hostCliente.HostCliente;
import java.util.Scanner;
import javax.swing.UIManager;
import logica.SistemaTienda;
import vistas.VistaPrincipal;

/** Inicia la aplicación de tienda en modo cliente (host). */
public final class HostApp {
    private HostApp() { }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ingrese IP del servidor (Enter para 127.0.0.1): ");
        String ip = scanner.nextLine().trim();
        if (ip.isEmpty()) {
            ip = "127.0.0.1";
        }

        System.setProperty("poristore.server.host", ip);
        System.setProperty("poristore.data", "datosPoriStore-host.dat");
        configurarInterfaz();
        SistemaTienda sistema = SistemaTienda.cargarDatos();

        Thread hiloCliente = new Thread(() -> new HostCliente().initHost(sistema), "poristore-host");
        hiloCliente.setDaemon(true);
        hiloCliente.start();

        java.awt.EventQueue.invokeLater(() -> {
            VistaPrincipal vista = new VistaPrincipal(sistema);
            HostCliente.setVistaPrincipal(vista);
            vista.setLocationRelativeTo(null);
            vista.setVisible(true);
        });
    }

    static void configurarInterfaz() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}