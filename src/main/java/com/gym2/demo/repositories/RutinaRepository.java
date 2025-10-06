package com.gym2.demo.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gym2.demo.entities.RutinaEntity;
@Repository
public interface RutinaRepository extends JpaRepository<RutinaEntity,Long>{
    List<RutinaEntity> findByOwnerUsername(String username);
    Optional<RutinaEntity> findByIdAndOwnerUsername(Long id, String username);
}
