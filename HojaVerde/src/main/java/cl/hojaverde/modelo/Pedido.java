package cl.hojaverde.modelo;

import java.time.LocalDate;

public abstract class Pedido {

    private final String identificador;
    private Comuna comuna;
    private String direccionEntrega;
    private LocalDate fechaComprometida;
    private EstadoPedido estado;

    public Pedido(String identificador, Comuna comuna, String direccionEntrega, LocalDate fechaComprometida) {

        if (identificador == null || identificador.isBlank()){
            throw new IllegalArgumentException("El identificador no puede estar vacío.");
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
        this.estado = EstadoPedido.SOLICITADO;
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

    public EstadoPedido getEstado() {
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

        if (estado == EstadoPedido.SOLICITADO) {
            estado = EstadoPedido.PREPARADO;

        }else if (estado == EstadoPedido.PREPARADO) {
            estado = EstadoPedido.DESPACHADO;

        }else if (estado == EstadoPedido.DESPACHADO) {
            estado = EstadoPedido.INSTALADO;
        }
    }
}
