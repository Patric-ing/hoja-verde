package cl.hojaverde.modelo;

import java.util.ArrayList;
import java.util.List;

public class GestorPedidos {

    private List<Cliente> clientes;

    public GestorPedidos() {
        this.clientes = new ArrayList<>();
    }
    public void agregarCliente(Cliente cliente){
        clientes.add(cliente);
    }
    public Cliente buscarClientePorRut(String rut) {
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equals(rut)) {
                return cliente;
            }
        }
        return null;
    }
    public void eliminarCliente(String rut){
        Cliente cliente = buscarClientePorRut(rut);

        if (cliente != null) {
            clientes.remove(cliente);
        }
    }
    public int getCantidadClientes() {
        return clientes.size();
    }
    public int getCantidadPedidosGeneral(){
        int cantidad = 0;

        for (Cliente cliente : clientes) {
            cantidad = cantidad + cliente.getCantidadPedidos();
        }
        return cantidad;
    }
    public boolean agregarPedidoCliente(String rut, Pedido pedido) {
        Cliente cliente = buscarClientePorRut(rut);

        if(cliente != null) {
            cliente.agregarPedido(pedido);
            return true;
        }
        return false;
    }
    public double calcularTotalGeneral() {
        double total = 0;

        for(Cliente cliente : clientes){
            total = total + cliente.calcularTotalPedidos();
        }
        return total;
    }
    public Pedido buscarPedidoPorIdentificador(String identificador){

        for(Cliente cliente : clientes) {
            for (Pedido pedido : cliente.getPedidos()) {

                if (pedido.getIdentificador().equals(identificador)) {
                    return pedido;
                }
            }
        }
        return null;
    }
    public boolean avanzarEstadoPedido(String identificador){

        Pedido pedido = buscarPedidoPorIdentificador(identificador);

        if (pedido != null){
            pedido.avanzarEstado();
            return true;
        }
        return false;
    }
    public List<Cliente> getClientes() {
        return clientes;
    }
    public boolean eliminarPedidoCliente(String rut, String identificador) {

        Cliente cliente = buscarClientePorRut(rut);

        if (cliente != null) {
            Pedido pedido = buscarPedidoPorIdentificador(identificador);

            if (pedido != null && cliente.getPedidos().contains(pedido)) {
                cliente.eliminarPedido(pedido);
                return true;
            }
        }
        return false;
    }
}
