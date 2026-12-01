
package entidades;
import java.io.Serializable;
import java.time.LocalDate;

public class Cupon implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private final String codigo;
    private final double porcentaje;
    private int usos;
    private final LocalDate creacion;
    private final int dias;
    

    public Cupon(String codigo, double porcentaje, int usos, int dias, LocalDate creacion) {
        this.codigo = codigo;
        this.porcentaje = porcentaje;
        this.usos = usos;
        this.creacion = creacion;
        this.dias = dias;
    }

    public String getCodigo() {
        return codigo;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public int getUsos() {
        return usos;
    }

    public LocalDate getCreacion() {
        return creacion;
    }

    public int getDias() {
        return dias;
    }

    public void setUsos(int usos) {
        this.usos = usos;
    }
    public LocalDate getVencimiento(){
        return creacion.plusDays(dias);
    }
    public boolean validarCupon(String c){
        return c != null && this.codigo.trim().equalsIgnoreCase(c.trim());
    }
    
    
}
