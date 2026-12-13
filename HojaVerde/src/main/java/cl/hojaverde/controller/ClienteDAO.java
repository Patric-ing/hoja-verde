package cl.hojaverde.controller;

import cl.hojaverde.conexion.Conexion;
import cl.hojaverde.model.Client;
import cl.hojaverde.model.Order;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    private final PedidoDAO pedidoDAO = new PedidoDAO();

    public void insertar(cl.hojaverde.controller.ClienteDAO c) throws SQLException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, direccion) VALUES (?,?,?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombreCompleto());
            ps.setString(3, c.getDireccion());
            ps.executeUpdate();
        }
    }

    private String getDireccion() {
        return "";
    }

    private String getNombreCompleto() {
        return "";
    }

    String getRut() {
        return "";
    }

    /** Borra el cliente y, por la relación, también sus pedidos. */
    public void eliminar(String rut) throws SQLException {
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE rut = ?")) {
            ps.setString(1, rut);
            ps.executeUpdate();
        }
    }

    /** Devuelve todos los clientes con sus pedidos ya cargados. */
    public List<Client> listar() throws SQLException {
        List<Client> lista = new ArrayList<>();
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM cliente ORDER BY nombre_completo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client c = new Client(rs.getString("rut"), rs.getString("nombre_completo"), rs.getString("direccion"));
                for (Order o : pedidoDAO.listarPorCliente(c.getRut())) {
                    c.agregarPedido(o);
                }
                lista.add(c);
            }
        }
        return lista;
    }
}
