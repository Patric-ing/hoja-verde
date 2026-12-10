package cl.hojaverde.model;
import java.util.ArrayList;
import java.util.List;


public class OrderManager {

    private List<Client> clients;

    public OrderManager() {
        this.clients = new ArrayList<>();
    }
    public void agregarCliente(Client client){
        clients.add(client);
    }
    public Client buscarClientePorRut(String rut) {
        for (Client client : clients) {
            if (client.getRut().equals(rut)) {
                return client;
            }
        }
        return null;
    }
    public void eliminarCliente(String rut){
        Client client = buscarClientePorRut(rut);

        if (client != null) {
            clients.remove(client);
        }
    }
    public int getCantidadClientes() {
        return clients.size();
    }
    public int getCantidadPedidosGeneral(){
        int cantidad = 0;

        for (Client client : clients) {
            cantidad = cantidad + client.getCantidadPedidos();
        }
        return cantidad;
    }
    public boolean agregarPedidoCliente(String rut, Order order) {
        Client client = buscarClientePorRut(rut);

        if(client != null) {
            client.agregarPedido(order);
            return true;
        }
        return false;
    }
    public double calcularTotalGeneral() {
        double total = 0;

        for(Client client : clients){
            total = total + client.calcularTotalPedidos();
        }
        return total;
    }
    public Order buscarPedidoPorIdentificador(String identificador){

        for(Client client : clients) {
            for (Order order : client.getPedidos()) {

                if (order.getIdentificador().equals(identificador)) {
                    return order;
                }
            }
        }
        return null;
    }
    public boolean avanzarEstadoPedido(String identificador){

        Order order = buscarPedidoPorIdentificador(identificador);

        if (order != null){
            order.avanzarEstado();
            return true;
        }
        return false;
    }
    public List<Client> getClientes() {
        return clients;
    }
    public boolean eliminarPedidoCliente(String rut, String identificador) {

        Client client = buscarClientePorRut(rut);

        if (client != null) {
            Order order = buscarPedidoPorIdentificador(identificador);

            if (order != null && client.getPedidos().contains(order)) {
                client.eliminarPedido(order);
                return true;
            }
        }
        return false;
    }
}
