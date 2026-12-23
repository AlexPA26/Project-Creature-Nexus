package com.dwes.proyectonexus.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dwes.proyectonexus.Model.MatchResult;

public interface MatchResultRepository extends JpaRepository<MatchResult, Long>
{
    List<MatchResult> findAllByOrderByFinishedAtDesc();
    List<MatchResult> findByRoundsOrderByFinishedAtDesc(int rounds);
}
