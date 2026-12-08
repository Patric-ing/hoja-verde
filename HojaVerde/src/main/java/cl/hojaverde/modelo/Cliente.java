package cl.hojaverde.modelo;

import java.util.ArrayList;
import java.util.List;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String direccion;
    private List<Pedido> pedidos;

    public Cliente(String rut, String nombreCompleto, String direccion) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.direccion = direccion;
        this.pedidos = new ArrayList<>();
    }
}
