package cl.hojaverde.modelo;

import java.time.LocalDate;

public class PedidoPlantaInterior extends Pedido{

    private double diametroMaceta;
    private boolean macetaDecorativa;

    public PedidoPlantaInterior(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida, double diametroMaceta, boolean macetaDecorativa) {

        super(identificador, comuna, direccionEntrega, fechaComprometida);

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
}
