package cl.hojaverde.modelo;

import java.time.LocalDate;

public class PedidoPasto extends Pedido implements Instalable{
    private double metrosCuadrados;
    private boolean preparacionTerreno;

    public PedidoPasto(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida, double metrosCuadrados, boolean preparacionTerreno) {

        super(identificador, comuna, direccionEntrega, fechaComprometida);

        if(metrosCuadrados < 1 || metrosCuadrados > 500) {
            throw new IllegalArgumentException("El metro cuadrado debe ser entre 1 y 500 metros.");
        }
        this.metrosCuadrados = metrosCuadrados;
        this.preparacionTerreno = preparacionTerreno;
    }

    @Override
    public double calcularPrecio(){
        double precio = 4200 * metrosCuadrados;
        if(preparacionTerreno) {
            precio = precio + (1800 * metrosCuadrados);
        }
        return precio;

    }
    @Override
    public double horasInstalacion(){
        reutrn metrosCuadrados * 2;
    }

    public double getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public boolean isPreparacionTerreno() {
        return preparacionTerreno;
    }
}
