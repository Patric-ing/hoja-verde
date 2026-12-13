package cl.hojaverde.controller;

import cl.hojaverde.conexion.Conexion;
import cl.hojaverde.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public void insertar(Order o, String rutCliente) throws SQLException {
        String sql = "INSERT INTO pedido (identificador, rut_cliente, tipo, comuna, direccion_entrega, "
                + "fecha_comprometida, estado, medida, opcion) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, o.getIdentificador());
            ps.setString(2, rutCliente);
            ps.setString(3, tipoDe(o));
            ps.setString(4, o.getComuna().name());
            ps.setString(5, o.getDireccionEntrega());
            ps.setDate(6, Date.valueOf(o.getFechaComprometida()));
            ps.setString(7, o.getEstado().name());
            ps.setDouble(8, medidaDe(o));
            ps.setBoolean(9, opcionDe(o));
            ps.executeUpdate();
        }
    }
    public void modificar(Order o) throws SQLException{
        String sql = "UPDATE pedido SET comuna = ?," + "direccion_entrega = ?, fecha_comprometida = ?, " + "medida = ?, opcion = ? WHERE identificador = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)){

            ps.setString(1, o.getComuna().name());
            ps.setString(2, o.getDireccionEntrega());
            ps.setDate(3, Date.valueOf(o.getFechaComprometida()));
            ps.setDouble(4, medidaDe(o));
            ps.setBoolean(5, opcionDe(o));
            ps.setString(6, o.getIdentificador());

            ps.executeUpdate();
        }
    }

    public void actualizarEstado(String identificador, OrderState estado) throws SQLException {
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement("UPDATE pedido SET estado = ? WHERE identificador = ?")) {
            ps.setString(1, estado.name());
            ps.setString(2, identificador);
            ps.executeUpdate();
        }
    }

    public void eliminar(String identificador) throws SQLException {
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement("DELETE FROM pedido WHERE identificador = ?")) {
            ps.setString(1, identificador);
            ps.executeUpdate();
        }
    }

    public List<Order> listarPorCliente(String rutCliente) throws SQLException {
        List<Order> lista = new ArrayList<>();
        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM pedido WHERE rut_cliente = ? ORDER BY fecha_comprometida")) {
            ps.setString(1, rutCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(armar(rs));
                }
            }
        }
        return lista;
    }

    private Order armar(ResultSet rs) throws SQLException {
        String id = rs.getString("identificador");
        Comuna comuna = Comuna.valueOf(rs.getString("comuna"));
        String direccion = rs.getString("direccion_entrega");
        LocalDate fecha = rs.getDate("fecha_comprometida").toLocalDate();
        double medida = rs.getDouble("medida");
        boolean opcion = rs.getBoolean("opcion");

        Order o = switch (rs.getString("tipo")) {
            case "PASTO" -> new OrderGrass(id, comuna, direccion, fecha, medida, opcion);
            case "ARBOL" -> new OrderTree(id, comuna, direccion, fecha, medida, opcion);
            default -> new OrderInsidePlant(id, comuna, direccion, fecha, medida, opcion);
        };

        OrderState guardado = OrderState.valueOf(rs.getString("estado"));
        while (o.getEstado() != guardado) {
            o.avanzarEstado();
        }
        return o;
    }

    private String tipoDe(Order o) {
        if (o instanceof OrderGrass) return "PASTO";
        if (o instanceof OrderTree) return "ARBOL";
        return "PLANTA";
    }

    private double medidaDe(Order o) {
        if (o instanceof OrderGrass g) return g.getMetrosCuadrados();
        if (o instanceof OrderTree t) return t.getAltura();
        return ((OrderInsidePlant) o).getDiametroMaceta();
    }

    private boolean opcionDe(Order o) {
        if (o instanceof OrderGrass g) return g.isPreparacionTerreno();
        if (o instanceof OrderTree t) return t.isPlantacionIncluida();
        return ((OrderInsidePlant) o).isMacetaDecorativa();
    }
}