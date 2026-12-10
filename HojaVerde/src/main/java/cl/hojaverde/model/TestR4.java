package cl.hojaverde.model;

import java.time.LocalDate;

public class TestR4 {
    public static void main(String[] args){

        Client client = new Client("21821057-0", "Tomas Nuñez", "Calle 6767");

        OrderInsidePlant pedido1 = new OrderInsidePlant("HV2-00067", Comuna.NUNOA, "Calle 6767", LocalDate.now().plusDays(1), 44, true);

        OrderInsidePlant pedido2 = new OrderInsidePlant("HV2-00069", Comuna.NUNOA, "Calle 6767", LocalDate.now().plusDays(1), 44, true);

        OrderInsidePlant pedido3 = new OrderInsidePlant("HV2-00008", Comuna.NUNOA, "Calle 6767", LocalDate.now().plusDays(1), 44, true);

        client.agregarPedido(pedido1);
        System.out.println(client.calcularTotalPedidos());
        client.agregarPedido(pedido2);
        System.out.println(client.calcularTotalPedidos());
        client.agregarPedido(pedido3);
        System.out.println(client.calcularTotalPedidos());
        client.eliminarPedido(pedido3);
        System.out.println(client.calcularTotalPedidos());



    }
}
