package cl.hojaverde.controller;

import cl.hojaverde.conexion.Conexion;
import cl.hojaverde.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements IPedidoDAO {

    public void insertar(Order o, String rutCliente) throws SQLException {

        String sql = "INSERT INTO pedido "
                + "(identificador, rut_cliente, tipo, id_comuna, "
                + "direccion_entrega, fecha_comprometida, id_estado) "
                + "VALUES (?, ?, ?, "
                + "(SELECT id_comuna FROM comuna WHERE codigo = ?), "
                + "?, ?, "
                + "(SELECT id_estado FROM estado_pedido WHERE codigo = ?))";

        try (Connection con = Conexion.conectar()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, o.getIdentificador());
                    ps.setString(2, rutCliente);
                    ps.setString(3, tipoDe(o));
                    ps.setString(4, o.getComuna().name());
                    ps.setString(5, o.getDireccionEntrega());
                    ps.setDate(6, Date.valueOf(o.getFechaComprometida()));
                    ps.setString(7, o.getEstado().name());
                    ps.executeUpdate();
                }

                String detalle;

                if (o instanceof OrderGrass) {
                    detalle = "INSERT INTO pedido_pasto "
                            + "(identificador, metros_cuadrados, preparacion_terreno) "
                            + "VALUES (?, ?, ?)";
                } else if (o instanceof OrderTree) {
                    detalle = "INSERT INTO pedido_arbol "
                            + "(identificador, altura, plantacion_incluida) "
                            + "VALUES (?, ?, ?)";
                } else {
                    detalle = "INSERT INTO pedido_planta_interior "
                            + "(identificador, diametro_maceta, maceta_decorativa) "
                            + "VALUES (?, ?, ?)";
                }

                try (PreparedStatement ps = con.prepareStatement(detalle)) {
                    ps.setString(1, o.getIdentificador());
                    ps.setDouble(2, medidaDe(o));
                    ps.setBoolean(3, opcionDe(o));
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void modificar(Order o) throws SQLException {

        String sql = "UPDATE pedido SET "
                + "id_comuna = (SELECT id_comuna FROM comuna WHERE codigo = ?), "
                + "direccion_entrega = ?, fecha_comprometida = ? "
                + "WHERE identificador = ?";

        try (Connection con = Conexion.conectar()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setString(1, o.getComuna().name());
                    ps.setString(2, o.getDireccionEntrega());
                    ps.setDate(3, Date.valueOf(o.getFechaComprometida()));
                    ps.setString(4, o.getIdentificador());
                    ps.executeUpdate();
                }

                String detalle;

                if (o instanceof OrderGrass) {
                    detalle = "UPDATE pedido_pasto SET "
                            + "metros_cuadrados = ?, preparacion_terreno = ? "
                            + "WHERE identificador = ?";
                } else if (o instanceof OrderTree) {
                    detalle = "UPDATE pedido_arbol SET "
                            + "altura = ?, plantacion_incluida = ? "
                            + "WHERE identificador = ?";
                } else {
                    detalle = "UPDATE pedido_planta_interior SET "
                            + "diametro_maceta = ?, maceta_decorativa = ? "
                            + "WHERE identificador = ?";
                }

                try (PreparedStatement ps = con.prepareStatement(detalle)) {
                    ps.setDouble(1, medidaDe(o));
                    ps.setBoolean(2, opcionDe(o));
                    ps.setString(3, o.getIdentificador());
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void actualizarEstado(String identificador, OrderState estado)
            throws SQLException {

        String sql = "UPDATE pedido SET id_estado = "
                + "(SELECT id_estado FROM estado_pedido WHERE codigo = ?) "
                + "WHERE identificador = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado.name());
            ps.setString(2, identificador);
            ps.executeUpdate();
        }
    }

    public void eliminar(String identificador) throws SQLException {

        String sql = "DELETE FROM pedido WHERE identificador = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, identificador);
            ps.executeUpdate();
        }
    }

    public List<Order> listarPorCliente(String rutCliente)
            throws SQLException {

        List<Order> lista = new ArrayList<>();

        String sql = "SELECT p.identificador, p.tipo, "
                + "c.codigo AS comuna, p.direccion_entrega, "
                + "p.fecha_comprometida, e.codigo AS estado, "
                + "COALESCE(pa.metros_cuadrados, ar.altura, "
                + "pl.diametro_maceta) AS medida, "
                + "COALESCE(pa.preparacion_terreno, ar.plantacion_incluida, "
                + "pl.maceta_decorativa) AS opcion "
                + "FROM pedido p "
                + "JOIN comuna c ON p.id_comuna = c.id_comuna "
                + "JOIN estado_pedido e ON p.id_estado = e.id_estado "
                + "LEFT JOIN pedido_pasto pa ON p.identificador = pa.identificador "
                + "LEFT JOIN pedido_arbol ar ON p.identificador = ar.identificador "
                + "LEFT JOIN pedido_planta_interior pl "
                + "ON p.identificador = pl.identificador "
                + "WHERE p.rut_cliente = ? "
                + "ORDER BY p.fecha_comprometida";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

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
            case "PASTO" ->
                    new OrderGrass(id, comuna, direccion, fecha, medida, opcion);
            case "ARBOL" ->
                    new OrderTree(id, comuna, direccion, fecha, medida, opcion);
            case "PLANTA_INTERIOR" ->
                    new OrderInsidePlant(id, comuna, direccion, fecha, medida, opcion);
            default -> throw new SQLException("Tipo de pedido desconocido.");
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
        return "PLANTA_INTERIOR";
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