package com.dwes.proyectonexus.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dwes.proyectonexus.Model.Deck;

public interface DeckRepository extends JpaRepository<Deck, Long>
{
    Optional<Deck> findByReferenceCode(String referenceCode);
    List<Deck> findByPredefinedFalseOrderByNameAsc();
    List<Deck> findByPredefinedTrue();
}
