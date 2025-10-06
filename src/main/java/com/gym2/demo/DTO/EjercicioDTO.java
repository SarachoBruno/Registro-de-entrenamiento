package com.gym2.demo.DTO;


import lombok.Data;

@Data
public class EjercicioDTO {
    private Long id; // opcional: si viene, vinculamos a ejercicio existente
    private String ejercicio;
    private Integer series;
    private Integer repeticiones;
    private String nota;
}