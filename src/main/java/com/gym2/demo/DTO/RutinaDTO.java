package com.gym2.demo.DTO;
import lombok.Data;
import java.util.List;

@Data
public class RutinaDTO {
    private String nombre;
    private List<EjercicioDTO> ejercicios; // puede venir vacío o null
}