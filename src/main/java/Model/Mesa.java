/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

/**
 *
 * @author casti
 */
public class Mesa {

    private int idMesa;
    private int numero;
    private Integer idUsuario;
    private int capacidad;
    private String estado;
    private String descripcion;

    public Mesa() {
    }

    public Mesa(int idMesa, int numero,
            int capacidad, String estado) {

        this(idMesa, numero, null,
                capacidad, estado, null);
    }

    public Mesa(int idMesa, int numero,
            Integer idUsuario, int capacidad,
            String estado, String descripcion) {

        this.idMesa = idMesa;
        this.numero = numero;
        this.idUsuario = idUsuario;
        this.capacidad = capacidad;
        this.estado = estado;
        this.descripcion = descripcion;
    }

    public int getIdMesa() {
        return idMesa;
    }

    public void setIdMesa(int idMesa) {
        this.idMesa = idMesa;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public void setCapacidad(int capacidad) {
        this.capacidad = capacidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
