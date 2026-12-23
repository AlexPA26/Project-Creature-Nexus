package com.dwes.proyectonexus.Model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "match_results")
public class MatchResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime finishedAt;

    @Column(nullable = false)
    private String alias;

    @Column(nullable = false)
    private String playerDeckName;

    @Column(nullable = false)
    private String rivalDeckName;

    @Column(nullable = false)
    private int rounds;

    @Column(nullable = false)
    private int playerWins;

    @Column(nullable = false)
    private int rivalWins;

    @Column(nullable = false)
    private int draws;

    @Column(nullable = false)
    private String result;

    public MatchResult() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getFinishedAt() { return finishedAt; }
    public void setFinishedAt(LocalDateTime finishedAt) { this.finishedAt = finishedAt; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public String getPlayerDeckName() { return playerDeckName; }
    public void setPlayerDeckName(String playerDeckName) { this.playerDeckName = playerDeckName; }
    public String getRivalDeckName() { return rivalDeckName; }
    public void setRivalDeckName(String rivalDeckName) { this.rivalDeckName = rivalDeckName; }
    public int getRounds() { return rounds; }
    public void setRounds(int rounds) { this.rounds = rounds; }
    public int getPlayerWins() { return playerWins; }
    public void setPlayerWins(int playerWins) { this.playerWins = playerWins; }
    public int getRivalWins() { return rivalWins; }
    public void setRivalWins(int rivalWins) { this.rivalWins = rivalWins; }
    public int getDraws() { return draws; }
    public void setDraws(int draws) { this.draws = draws; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
}
