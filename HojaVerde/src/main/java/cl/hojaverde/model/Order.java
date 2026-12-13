package cl.hojaverde.model;

import java.time.LocalDate;

public abstract class Order {

    private final String identificador;
    private Comuna comuna;
    private String direccionEntrega;
    private LocalDate fechaComprometida;
    private OrderState estado;

    public Order(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida) {

        if (identificador == null || identificador.isBlank()){
            throw new IllegalArgumentException("El identificador no puede estar vacío.");
        }
        if (!identificador.matches("HV[1-3]-[0-9]{5}")){
            throw new IllegalArgumentException("El identificador debe tener el mismo formato HVX-00000.");
        }
        if (comuna == null) {
            throw new IllegalArgumentException("Debes seleccionar una comuna.");
        }
        if (direccionEntrega == null || direccionEntrega.isBlank()) {
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        if (fechaComprometida == null) {
            throw new IllegalArgumentException("Debe ingresar una fecha comprometida.");
        }
        this.identificador = identificador;
        this.comuna = comuna;
        this.direccionEntrega = direccionEntrega;
        this.fechaComprometida = fechaComprometida;
        this.estado = OrderState.SOLICITADO;
    }
    public abstract double calcularPrecio();

    public String getIdentificador() {
        return identificador;
    }

    public Comuna getComuna() {
        return comuna;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public LocalDate getFechaComprometida() {
        return fechaComprometida;
    }

    public OrderState getEstado() {
        return estado;
    }

    public void setComuna(Comuna comuna) {
        if (comuna == null) {
            throw new IllegalArgumentException("Debes seleccionar una comuna.");
        }
        this.comuna = comuna;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        if (direccionEntrega == null || direccionEntrega.isBlank()){
            throw new IllegalArgumentException("La dirección no puede estar vacía.");
        }
        this.direccionEntrega = direccionEntrega;
    }

    public void setFechaComprometida(LocalDate fechaComprometida) {
        if (fechaComprometida == null) {
            throw new IllegalArgumentException("Debes agregar una fecha comprometida.");
        }
        this.fechaComprometida = fechaComprometida;
    }

    public void avanzarEstado() {

        if (estado == OrderState.SOLICITADO) {
            estado = OrderState.PREPARADO;

        }else if (estado == OrderState.PREPARADO) {
            estado = OrderState.DESPACHADO;

        }else if (estado == OrderState.DESPACHADO) {
            estado = OrderState.INSTALADO;
        }
    }
}
