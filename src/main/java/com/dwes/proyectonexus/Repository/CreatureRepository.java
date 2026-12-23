package com.dwes.proyectonexus.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dwes.proyectonexus.Model.Creature;

public interface CreatureRepository extends JpaRepository<Creature, Long>
{
    Optional<Creature> findByNameIgnoreCase(String name);
    Optional<Creature> findByReferenceCode(String referenceCode);
    List<Creature> findByElementNameOrderByNameAsc(String elementName);
    List<Creature> findAllByOrderByNameAsc();
}
