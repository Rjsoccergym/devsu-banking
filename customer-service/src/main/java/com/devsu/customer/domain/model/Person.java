package com.devsu.customer.domain.model;

import lombok.Getter;

@Getter
public class Person {

    private final Long id;

    private String nombre;
    private String genero;
    private Integer edad;
    private String identificacion;
    private String direccion;
    private String telefono;

    public Person(
            Long id,
            String nombre,
            String genero,
            Integer edad,
            String identificacion,
            String direccion,
            String telefono
    ) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la persona es obligatorio"
            );
        }

        if (edad != null && edad < 0) {
            throw new IllegalArgumentException(
                    "La edad no puede ser negativa"
            );
        }

        this.id = id;
        this.nombre = nombre.trim();
        this.genero = normalize(genero);
        this.edad = edad;
        this.identificacion = normalize(identificacion);
        this.direccion = normalize(direccion);
        this.telefono = normalize(telefono);
    }

    public void actualizarDatosPersonales(
            String nombre,
            String genero,
            Integer edad,
            String identificacion,
            String direccion,
            String telefono
    ) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de la persona es obligatorio"
            );
        }

        if (edad != null && edad < 0) {
            throw new IllegalArgumentException(
                    "La edad no puede ser negativa"
            );
        }

        this.nombre = nombre.trim();
        this.genero = normalize(genero);
        this.edad = edad;
        this.identificacion = normalize(identificacion);
        this.direccion = normalize(direccion);
        this.telefono = normalize(telefono);
    }

    private String normalize(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

}