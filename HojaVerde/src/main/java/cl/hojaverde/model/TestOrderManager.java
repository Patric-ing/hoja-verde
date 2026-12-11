package cl.hojaverde.model;

import java.time.LocalDate;

public class TestOrderManager {
    public static void main(String[] args) {
        OrderManager gestor = new OrderManager();

        Client client1 = new Client("13048497-2", "Javier Díaz", "Calle 9418");
        Client client2 = new Client("11111111-1", "Maria Elena", "Calle 1904");

        gestor.agregarCliente(client1);
        gestor.agregarCliente(client2);

        System.out.println("Cantidad de clientes: " + gestor.getCantidadClientes());

        OrderInsidePlant order1 = new OrderInsidePlant("HV2-00001", Comuna.MACUL, "Calle 9418", LocalDate.now().plusDays(1), 44, true);
        OrderInsidePlant order2 = new OrderInsidePlant("HV2-00002", Comuna.MACUL, "Calle 9418", LocalDate.now().plusDays(1), 44, true);
        OrderInsidePlant order3 = new OrderInsidePlant("HV2-00003", Comuna.MACUL, "Calle 9418", LocalDate.now().plusDays(1), 44, true);
        OrderInsidePlant order4 = new OrderInsidePlant("HV2-00004", Comuna.MACUL, "Calle 9418", LocalDate.now().plusDays(1), 44, true);
        OrderInsidePlant order5 = new OrderInsidePlant("HV2-00005", Comuna.MACUL, "Calle 9418", LocalDate.now().plusDays(1), 44, true);

        gestor.agregarPedidoCliente(client1.getRut(), order1);
        gestor.agregarPedidoCliente(client1.getRut(), order2);
        gestor.agregarPedidoCliente(client1.getRut(), order3);

        gestor.agregarPedidoCliente(client2.getRut(), order4);
        gestor.agregarPedidoCliente(client2.getRut(), order5);

        System.out.println("Cantidad total de pedidos: " + gestor.getCantidadPedidosGeneral());
        System.out.println("Precio total general: " + gestor.calcularTotalGeneral());

        gestor.eliminarPedidoCliente(client1.getRut(), order3.getIdentificador());

        System.out.println("Pedidos despues de eliminar: " + gestor.getCantidadPedidosGeneral());
        System.out.println("Total despues de eliminar: " + gestor.calcularTotalGeneral());

        System.out.println("Cliente encontrado: " + gestor.buscarClientePorRut(client1.getRut()).getNombreCompleto());
        System.out.println("Pedido encontrado: " + gestor.buscarPedidoPorIdentificador("HV2-00001").getIdentificador());

        System.out.println("Estado inicial: " + order1.getEstado());

        gestor.avanzarEstadoPedido(order1.getIdentificador());
        System.out.println("Nuevo estado: " + order1.getEstado());

        gestor.avanzarEstadoPedido(order1.getIdentificador());
        System.out.println("Nuevo estado: " + order1.getEstado());

        gestor.avanzarEstadoPedido(order1.getIdentificador());
        System.out.println("Nuevo estado: " + order1.getEstado());

        gestor.avanzarEstadoPedido(order1.getIdentificador());
        System.out.println("Nuevo estado: " + order1.getEstado());

        gestor.eliminarCliente(client2.getRut());

        System.out.println("Clientes restantes: " + gestor.getCantidadClientes());
        System.out.println("Pedidos restantes: " + gestor.getCantidadPedidosGeneral());
        System.out.println("Total restante: " + gestor.calcularTotalGeneral());

        try {
            gestor.agregarCliente(client1);
        }catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            gestor.agregarCliente(null);
        }catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

        try {
            gestor.agregarPedidoCliente(client1.getRut(), order1);
        }catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            gestor.agregarPedidoCliente(client1.getRut(), null);
        }catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        gestor.getClientes().clear();

        System.out.println("Clientes registrados: " + gestor.getCantidadClientes());

        System.out.println("Puede avanzar el estado del pedido: " + gestor.avanzarEstadoPedido(order1.getIdentificador()));



    }
}
