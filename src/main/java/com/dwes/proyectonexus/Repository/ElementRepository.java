package com.dwes.proyectonexus.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dwes.proyectonexus.Model.Element;

public interface ElementRepository extends JpaRepository<Element, Long>
{
    Optional<Element> findByName(String name);
}
