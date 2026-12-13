package cl.hojaverde.model;

import java.time.LocalDate;

public class OrderInsidePlant extends Order {

    private double diametroMaceta;
    private boolean macetaDecorativa;

    public OrderInsidePlant(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida, double diametroMaceta, boolean macetaDecorativa) {

        super(identificador, comuna, direccionEntrega, fechaComprometida);
        if(!identificador.startsWith("HV2-")) {
            throw new IllegalArgumentException("El identificador de la planta de interior debe empezar con HV2.");
        }
        if(diametroMaceta < 10 || diametroMaceta > 60) {
            throw new IllegalArgumentException("El diámetro debe estar entre 10 y 60 centímetros");
        }

        this.diametroMaceta = diametroMaceta;
        this.macetaDecorativa = macetaDecorativa;
    }

    @Override
    public double calcularPrecio(){
        double precio  = 250 * diametroMaceta;
        if (macetaDecorativa) {
            precio = precio + 9000;
        }
        return precio;
    }

    public double getDiametroMaceta() {
        return diametroMaceta;
    }

    public boolean isMacetaDecorativa() {
        return macetaDecorativa;
    }
    public void setDiametroMaceta(double diametroMaceta) {
        if (diametroMaceta < 10 || diametroMaceta > 60 ) {
            throw new IllegalArgumentException("El diámetro debe estar entre 10 y 60 centímetros.");
        }
        this.diametroMaceta = diametroMaceta;
    }
    public void setMacetaDecorativa(boolean macetaDecorativa) {
        this.macetaDecorativa = macetaDecorativa;
    }
}
