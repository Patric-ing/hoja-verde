package cl.hojaverde.model;



import java.time.LocalDate;

public class OrderTree extends Order implements Install {
    private double altura;
    private boolean plantacionIncluida;

    public OrderTree(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida, double altura, boolean plantacionIncluida) {

        super(identificador, comuna, direccionEntrega, fechaComprometida);
        if (!identificador.startsWith("HV1-")){
            throw new IllegalArgumentException("El identificador del árbol debe empezar con HV1.");
        }

        if (altura <0.5 || altura > 6){
            throw new IllegalArgumentException("La altura debe ser entre 0.5 y 6 metros");
        }
        this.altura = altura;
        this.plantacionIncluida = plantacionIncluida;
    }
    @Override
    public double calcularPrecio(){
        double precio = 15000 + (8000 * altura);
        if (plantacionIncluida) {
            precio = precio + 12000;
        }
        return precio;
    }
    @Override
    public double horasInstalacion(){
        return altura * 2;
    }

    public double getAltura() {
        return altura;
    }

    public boolean isPlantacionIncluida() {
        return plantacionIncluida;
    }
    public void setAltura(double altura) {
        if(altura < 0.5 || altura > 6) {
            throw new IllegalArgumentException("La altura debe ser entre 0.5 y 6 metros.");
        }
        this.altura = altura;
    }
    public void setPlantacionIncluida(boolean plantacionIncluida) {
        this.plantacionIncluida = plantacionIncluida;
    }
}
