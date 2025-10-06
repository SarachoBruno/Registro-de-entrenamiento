package com.gym2.demo.service;
import com.gym2.demo.DTO.EjercicioDTO;
import com.gym2.demo.DTO.EjercicioResponse;
import com.gym2.demo.DTO.RutinaDTO;
import com.gym2.demo.DTO.RutinaResponse;
import com.gym2.demo.entities.EjercicioEntity;
import com.gym2.demo.entities.RutinaEntity;
import com.gym2.demo.entities.UserEntity;
import com.gym2.demo.repositories.EjercicioRepository;
import com.gym2.demo.repositories.RutinaRepository;
import com.gym2.demo.repositories.UserRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RutinaService {

    private final RutinaRepository rutinaRepository;
    private final EjercicioRepository ejercicioRepository;
    private final UserRepository userRepository;

    public RutinaService(RutinaRepository rutinaRepository, EjercicioRepository ejercicioRepository, UserRepository userRepository) {
        this.rutinaRepository = rutinaRepository;
        this.ejercicioRepository = ejercicioRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public RutinaResponse crearRutina(RutinaDTO dto, String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        RutinaEntity rutina = new RutinaEntity();//crea una nueva rutina a partir del dto recibido
        rutina.setNombre(dto.getNombre());
        rutina.setOwner(user);

        List<EjercicioEntity> ejercicios = buildEjercicios(dto.getEjercicios()); //transforma los datos crudos (nombre, series, reps, etc.) en entidades.
        rutina.setEjercicios(ejercicios);

        // Guardar (cascade PERSIST on ejercicios o guardamos manualmente)
        // Para evitar problemas, guardamos ejercicios nuevos antes:
        ejercicios = ejercicios.stream()
                .map(e -> (e.getId() == null) ? ejercicioRepository.save(e) : e) //si el ejercicio es nuevo y no tiene un id se o guarda en la base de datos de esa forma se pueden reutilizar ejercicios que ya existen y  ahorrar espacio
                .collect(Collectors.toList());
        rutina.setEjercicios(ejercicios);

        RutinaEntity saved = rutinaRepository.save(rutina);
        return toResponse(saved);
    }

    public List<RutinaResponse> listarRutinasUsuario(String username) {
        List<RutinaEntity> list = rutinaRepository.findByOwnerUsername(username); //Esto busca todas las rutinas cuyo owner.username sea igual al usuario logueado asumiendo ya que en tu RutinaRepository tengas findByOwnerUsername
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RutinaResponse getRutinaByIdForUser(Long rutinaId, String username) {
        RutinaEntity r = rutinaRepository.findByIdAndOwnerUsername(rutinaId, username)
                .orElseThrow(() -> new NoSuchElementException("Rutina no encontrada o no pertenece al usuario"));
        return toResponse(r);
    }

    @Transactional //actualizar rutina
    public RutinaResponse updateRutina(Long id, RutinaDTO dto, String username) {
        RutinaEntity r = rutinaRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new NoSuchElementException("Rutina no encontrada o no pertenece al usuario"));

        if (dto.getNombre() != null) r.setNombre(dto.getNombre()); //actualiza el nombre si viene en el dto

        //Si no trae id → lo guarda como nuevo ejercicio.
        //Si trae id → lo busca en la BD, si existe lo reutiliza, sino lo deja tal cual.
        List<EjercicioEntity> nuevos = buildEjercicios(dto.getEjercicios());
        nuevos = nuevos.stream()
                .map(e -> (e.getId() == null) ? ejercicioRepository.save(e) : ejercicioRepository.findById(e.getId()).orElse(e))
                .collect(Collectors.toList());

        r.setEjercicios(nuevos);
        RutinaEntity saved = rutinaRepository.save(r);
        return toResponse(saved);
    }

    @Transactional
    public void deleteRutina(Long id, String username) {
        RutinaEntity r = rutinaRepository.findByIdAndOwnerUsername(id, username)
                .orElseThrow(() -> new NoSuchElementException("Rutina no encontrada o no pertenece al usuario"));
        rutinaRepository.delete(r);
    }


    private List<EjercicioEntity> buildEjercicios(List<EjercicioDTO> dtoList) {
        if (dtoList == null || dtoList.isEmpty()) return new ArrayList<>();
        List<EjercicioEntity> result = new ArrayList<>();
        for (EjercicioDTO d : dtoList) {
            if (d.getId() != null) {
                ejercicioRepository.findById(d.getId()).ifPresent(result::add);
            } else {
                EjercicioEntity e = new EjercicioEntity();
                e.setEjercicio(d.getEjercicio());
                e.setSeries(d.getSeries() == null ? 0 : d.getSeries());
                e.setRepeticiones(d.getRepeticiones() == null ? 0 : d.getRepeticiones());
                e.setNota(d.getNota());
                result.add(e);
            }
        }
        return result;
    }

    private RutinaResponse toResponse(RutinaEntity r) {
        List<EjercicioResponse> ej = r.getEjercicios().stream().map(e ->
                EjercicioResponse.builder()
                        .id(e.getId())
                        .ejercicio(e.getEjercicio())
                        .series(e.getSeries())
                        .repeticiones(e.getRepeticiones())
                        .nota(e.getNota())
                        .build()
        ).collect(Collectors.toList());

        return RutinaResponse.builder()
                .id(r.getId())
                .nombre(r.getNombre())
                .ejercicios(ej)
                .build();
    }
}
