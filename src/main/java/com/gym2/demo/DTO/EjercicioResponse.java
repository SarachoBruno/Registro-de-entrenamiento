package com.gym2.demo.DTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EjercicioResponse {
    private Long id;
    private String ejercicio;
    private int series;
    private int repeticiones;
    private String nota;
}