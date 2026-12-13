package cl.hojaverde.model;

import java.time.LocalDate;

public class OrderGrass extends Order implements Install {
    private double metrosCuadrados;
    private boolean preparacionTerreno;

    public OrderGrass(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida, double metrosCuadrados, boolean preparacionTerreno) {

        super(identificador, comuna, direccionEntrega, fechaComprometida);
        if(!identificador.startsWith("HV3-")){
            throw new IllegalArgumentException("El identificador de pasto debe empezar con HV3.");
        }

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
        return metrosCuadrados * 2;
    }

    public double getMetrosCuadrados() {
        return metrosCuadrados;
    }

    public boolean isPreparacionTerreno() {
        return preparacionTerreno;
    }
    public void setMetrosCuadrados(double metrosCuadrados) {
        if (metrosCuadrados < 1 || metrosCuadrados > 500){
            throw new IllegalArgumentException("Los metros cuadrados deben estar entre 1 y 500.");
        }
        this.metrosCuadrados = metrosCuadrados;
    }
    public void setPreparacionTerreno(boolean preparacionTerreno) {
        this.preparacionTerreno = preparacionTerreno;
    }
}
