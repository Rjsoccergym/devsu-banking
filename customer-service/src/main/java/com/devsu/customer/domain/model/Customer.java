package com.devsu.customer.domain.model;

public class Customer extends Person {

    private String passwordHash;
    private boolean estado;

    public Customer(
            Long clienteId,
            String nombre,
            String genero,
            Integer edad,
            String identificacion,
            String direccion,
            String telefono,
            String passwordHash,
            boolean estado
    ) {
        super(
                clienteId,
                nombre,
                genero,
                edad,
                identificacion,
                direccion,
                telefono
        );

        cambiarPasswordHash(passwordHash);
        this.estado = estado;

    }


    public void actualizarDatos(
            String nombre,
            String genero,
            Integer edad,
            String identificacion,
            String direccion,
            String telefono
    ) {
        actualizarDatosPersonales(
                nombre,
                genero,
                edad,
                identificacion,
                direccion,
                telefono
        );
    }

    public void cambiarPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña codificada es obligatoria"
            );
        }

        this.passwordHash = passwordHash;
    }

    public void activar() {
        this.estado = true;
    }

    public void desactivar() {
        this.estado = false;
    }

    public Long getClienteId() {
        return getId();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isEstado() {
        return estado;
    }

}
