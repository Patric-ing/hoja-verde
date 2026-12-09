package cl.hojaverde.model;

import java.time.LocalDate;

public class TestOrderManager {
    public static void main(String[] args){
        OrderManager gestor = new OrderManager();

        Client client1 = new Client("13048497-2", "Javier Díaz", "Calle 9418");
        Client client2 = new Client("11111111-1", "Maria Elena", "Calle 1904");

        gestor.agregarCliente(client1);
        gestor.agregarCliente(client2);

        System.out.println("Cantidad de clientes: " + gestor.getCantidadClientes());


    }
}
