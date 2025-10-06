package com.gym2.demo.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class RutinaResponse {
    private Long id;
    private String nombre;
    private List<EjercicioResponse> ejercicios;
}
//Las clases tipo RutinaResponse (o UserResponse, LoginResponse, etc.) son DTOs de salida.
//Sirven para separar lo que devuelves en el API de lo que realmente es tu entidad en la base de datos.