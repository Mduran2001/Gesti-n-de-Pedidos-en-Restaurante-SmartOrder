/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author mario
 */
public class Inventario {

    private int idInventario;
    private String disponibilidad;
    private Integer cantidad;
    private Boolean inventarioLleno;

    public Inventario() {
    }

    public Inventario(int idInventario,
            String disponibilidad, Integer cantidad,
            Boolean inventarioLleno) {

        this.idInventario = idInventario;
        this.disponibilidad = disponibilidad;
        this.cantidad = cantidad;
        this.inventarioLleno = inventarioLleno;
    }

    public int getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(int idInventario) {
        this.idInventario = idInventario;
    }

    public String getDisponibilidad() {
        return disponibilidad;
    }

    public void setDisponibilidad(String disponibilidad) {
        this.disponibilidad = disponibilidad;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Boolean getInventarioLleno() {
        return inventarioLleno;
    }

    public void setInventarioLleno(Boolean inventarioLleno) {
        this.inventarioLleno = inventarioLleno;
    }
}
