package com.dwes.proyectonexus.Model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "decks")
public class Deck
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String referenceCode;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean predefined;

    @Column(nullable = true, updatable = false)
    private LocalDateTime date;

    @ManyToMany
    @JoinTable(
        name = "deck_creatures",
        joinColumns = @JoinColumn(name = "deck_id"),
        inverseJoinColumns = @JoinColumn(name = "creature_id")
    )
    private Set<Creature> cards = new HashSet<>();

    public Deck() {}

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public int getCost()
    {
        int total = 0;
        for (Creature card : cards)
        {
            total += card.getCost();
        }
        return total;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isPredefined() { return predefined; }
    public void setPredefined(boolean predefined) { this.predefined = predefined; }
    public Set<Creature> getCards() { return cards; }
    public void setCards(Set<Creature> cards) { this.cards = cards; }
}
