package cl.hojaverde.repository;

import cl.hojaverde.controller.ClienteDAO;
import cl.hojaverde.controller.IClienteDAO;
import cl.hojaverde.controller.IPedidoDAO;
import cl.hojaverde.controller.PedidoDAO;
import cl.hojaverde.model.Client;
import cl.hojaverde.model.Order;
import cl.hojaverde.model.OrderState;

import java.sql.SQLException;
import java.util.List;

public class Repository {
    private final IClienteDAO clienteDAO = new ClienteDAO();
    private final IPedidoDAO pedidoDAO = new PedidoDAO();

    public void agregarCliente (Client client) throws SQLException{
        clienteDAO.insertar(client);

    }
    public void eliminarCliente (String rut) throws SQLException {
        clienteDAO.eliminar(rut);
    }
    public List<Client> listarClientes() throws SQLException {
        return clienteDAO.listar();
    }
    public void agregarPedido(Order order, String rut) throws SQLException {
        pedidoDAO.insertar(order, rut);
    }
    public void modificarPedido (Order order) throws SQLException{
        pedidoDAO.modificar(order);
    }
    public void eliminarPedido(String identificador) throws SQLException {
        pedidoDAO.eliminar(identificador);
    }
    public void actualizarEstadoPedido(String identificador, OrderState estado) throws SQLException {
        pedidoDAO.actualizarEstado(identificador, estado);
    }
    public List<Order> listaPedidosPorCliente(String rut) throws SQLException {
        return pedidoDAO.listarPorCliente(rut);
    }

}

