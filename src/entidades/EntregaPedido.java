package entidades;

import java.io.Serializable;
import entidades.Carro;

public class EntregaPedido implements Serializable{
    private String metodoEntrega;
    private String región;
    private String ciudad;
    private String calle;
    private String numero;
    private String cel;
    private String comentarios;
    private int costoEnvio;
    public EntregaPedido(String metodoEntrega, String región, String ciudad, String calle, String numero, String cel, String comentarios){
        this.metodoEntrega = metodoEntrega;
        this.región = región;
        this.ciudad = ciudad;
        this.calle = calle;
        this.numero = numero;
        this.cel = cel;
        this.comentarios = comentarios;
        this.costoEnvio = 0; 
    }
    
    public int calcularCostoEnvio(Carro c){
        int costo;
        if (c.getSubTotal() >= 100000){
            costo = 0;
            return costo;
        }
        if("Región del Maule".equals(this.región)){
            costo = 2000;
            return costo;
        } else if ("Región de Ñuble".equals(this.región) || "Región del Biobío".equals(this.región) || "Región del Libertador General Bernardo O'Higgins".equals(this.región) || "Región Metropolitana de Santiago".equals(this.región)){
            costo = 3000;
            return costo;
        } else if ("Región de Atacama".equals(this.región) || "Región de Coquimbo".equals(this.región) || "Región de Valparaíso".equals(this.región) || "Región de La Araucanía".equals(this.región) || "Región de Los Ríos".equals(this.región) || "Región de Los Lagos".equals(this.región)){
            costo = 5000;
            return costo;
        } else if ("Región de Tarapacá".equals(this.región) || "Región de Antofagasta".equals(this.región) || "Región de Aysén del General Carlos Ibáñez del Campo".equals(this.región)){
            costo = 8000;
            return costo;
        } else{
            costo = 10000;
            return costo;
        }   
    }

    public String getMetodoEntrega() {
        return metodoEntrega;
    }

    public void setMetodoEntrega(String metodoEntrega) {
        this.metodoEntrega = metodoEntrega;
    }

    public String getRegión() {
        return región;
    }

    public void setRegión(String región) {
        this.región = región;
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getCalle() {
        return calle;
    }

    public void setCalle(String calle) {
        this.calle = calle;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }

    public String getCel() {
        return cel;
    }

    public void setCel(String cel) {
        this.cel = cel;
    }

    public int getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(int costoEnvio) {
        this.costoEnvio = costoEnvio;
    }
    
    
    
    
    
    
    
    
    
}
