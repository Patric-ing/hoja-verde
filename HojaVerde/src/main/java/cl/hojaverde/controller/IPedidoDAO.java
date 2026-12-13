package cl.hojaverde.controller;

import cl.hojaverde.model.Order;
import cl.hojaverde.model.OrderState;
import java.sql.SQLException;
import java.util.List;

public interface IPedidoDAO {

    void insertar(Order o, String rutCliente) throws SQLException;
    void modificar(Order o) throws SQLException;
    void actualizarEstado(String identificador, OrderState estado) throws SQLException;
    void eliminar(String identificador) throws SQLException;
    List<Order> listarPorCliente(String rutCliente) throws SQLException;
}
