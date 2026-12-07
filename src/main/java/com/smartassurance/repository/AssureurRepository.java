package com.smartassurance.repository;

import com.smartassurance.entity.Assureur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssureurRepository extends JpaRepository<Assureur, Long> {
}