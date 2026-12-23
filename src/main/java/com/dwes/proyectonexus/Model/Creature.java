package com.dwes.proyectonexus.Model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "creatures")
public class Creature
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String referenceCode;

    @Column(nullable = false, unique = true)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "element_id")
    private Element element;

    @Column(nullable = false)
    private int attack;

    @Column(nullable = false)
    private int defense;

    @Column(nullable = false)
    private String image;

    @ManyToMany(mappedBy = "cards")
    private Set<Deck> decks = new HashSet<>();

    public Creature() {}

    public int getCost()
    {
        return attack + defense;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getReferenceCode() { return referenceCode; }
    public void setReferenceCode(String referenceCode) { this.referenceCode = referenceCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Element getElement() { return element; }
    public void setElement(Element element) { this.element = element; }
    public int getAttack() { return attack; }
    public void setAttack(int attack) { this.attack = attack; }
    public int getDefense() { return defense; }
    public void setDefense(int defense) { this.defense = defense; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public Set<Deck> getDecks() { return decks; }
    public void setDecks(Set<Deck> decks) { this.decks = decks; }
}
