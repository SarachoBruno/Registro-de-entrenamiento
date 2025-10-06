package com.gym2.demo.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gym2.demo.entities.EjercicioEntity;
@Repository
public interface EjercicioRepository extends JpaRepository<EjercicioEntity,Long>{
    
}
