package com.app.ms.ordenes.repository;

import com.app.ms.ordenes.entiti.Orden;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


public interface OrdenRepository extends JpaRepository<Orden,Long> {



}
