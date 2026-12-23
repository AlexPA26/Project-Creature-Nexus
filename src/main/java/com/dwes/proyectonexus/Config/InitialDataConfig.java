package com.dwes.proyectonexus.Config;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.dwes.proyectonexus.Model.Creature;
import com.dwes.proyectonexus.Model.Deck;
import com.dwes.proyectonexus.Model.Element;
import com.dwes.proyectonexus.Repository.CreatureRepository;
import com.dwes.proyectonexus.Repository.DeckRepository;
import com.dwes.proyectonexus.Repository.ElementRepository;

import jakarta.annotation.PostConstruct;

@Component
public class InitialDataConfig
{
    private final ElementRepository elementRepository;
    private final CreatureRepository creatureRepository;
    private final DeckRepository deckRepository;

    public InitialDataConfig(ElementRepository elementRepository,
                             CreatureRepository creatureRepository,
                             DeckRepository deckRepository)
    {
        this.elementRepository = elementRepository;
        this.creatureRepository = creatureRepository;
        this.deckRepository = deckRepository;
    }

    // Se ejecuta una vez al arrancar la aplicación.
    @PostConstruct
    public void cargarDatosIniciales()
    {
        cargarElementos();
        cargarCriaturas();
        cargarMazos();
    }

    private void cargarElementos()
    {
        crearElementoSiNoExiste("Fuego");
        crearElementoSiNoExiste("Agua");
        crearElementoSiNoExiste("Planta");
    }

    private void crearElementoSiNoExiste(String nombre)
    {
        if (elementRepository.findByName(nombre).isEmpty())
        {
            elementRepository.save(new Element(nombre));
        }
    }

    private void cargarCriaturas()
    {
        String[][] criaturas =
        {
            {"F01","Fiery Dragon","Fuego","9","8","/img/criaturas/dragon-igneo.webp"},
            {"F02","Crimson Phoenix","Fuego","9","5","/img/criaturas/fenix-carmesi.webp"},
            {"F03","Amber Salamander","Fuego","8","3","/img/criaturas/salamandra-ambar.webp"},
            {"F04","Magma Golem","Fuego","5","8","/img/criaturas/golem-de-magma.webp"},
            {"F05","Solar Fox","Fuego","6","5","/img/criaturas/zorro-solar.webp"},
            {"F06","Wandering Spark","Fuego","4","4","/img/criaturas/chispa-errante.webp"},
            {"A01","Blue Leviathan","Agua","9","7","/img/criaturas/leviatan-azul.webp"},
            {"A02","Coral Siren","Agua","8","4","/img/criaturas/sirena-de-coral.webp"},
            {"A03","Abyssal Turtle","Agua","3","10","/img/criaturas/tortuga-abisal.webp"},
            {"A04","Tide Sentinel","Agua","5","8","/img/criaturas/centinela-de-mareas.webp"},
            {"A05","Mist Naiad","Agua","6","5","/img/criaturas/naiade-de-bruma.webp"},
            {"A06","Lantern Fish","Agua","4","4","/img/criaturas/pez-linterna.webp"},
            {"P01","Ancient Ent","Planta","4","10","/img/criaturas/ent-ancestral.webp"},
            {"P02","Moss Wolf","Planta","9","4","/img/criaturas/lobo-de-musgo.webp"},
            {"P03","Green Spine","Planta","8","4","/img/criaturas/espinazo-verde.webp"},
            {"P04","Root Guardian","Planta","5","9","/img/criaturas/guardian-de-raices.webp"},
            {"P05","Dawn Dryad","Planta","6","5","/img/criaturas/driada-del-alba.webp"},
            {"P06","Leaping Sprout","Planta","3","5","/img/criaturas/brote-saltarin.webp"}
        };


        for (String[] fila : criaturas)
        {
            if (creatureRepository.findByReferenceCode(fila[0]).isEmpty())
            {
                Element elemento = elementRepository.findByName(fila[2]).orElseThrow();

                Creature criatura = new Creature();
                criatura.setReferenceCode(fila[0]);
                criatura.setName(fila[1]);
                criatura.setElement(elemento);
                criatura.setAttack(Integer.parseInt(fila[3]));
                criatura.setDefense(Integer.parseInt(fila[4]));
                criatura.setImage(fila[5]);

                creatureRepository.save(criatura);
            }
        }
    }

    private void cargarMazos()
    {
        crearMazo("FURY", "Elemental Fury",
            new String[]{"F01","F03","F05","A02","A05","P02","P03","P05"});

        crearMazo("GUARDIANS", "Guardians of the Nexus",
            new String[]{"F04","F05","A03","A04","A05","P01","P04","P05"});

        crearMazo("EQUILIBRIUM", "Primordial Balance",
            new String[]{"F02","F04","F05","A02","A03","P03","P04","P05"});
    }


    private void crearMazo(String codigo, String nombre, String[] codigosCartas)
    {
        Deck mazo = deckRepository.findByReferenceCode(codigo).orElse(new Deck());
        mazo.setReferenceCode(codigo);
        mazo.setName(nombre);
        mazo.setPredefined(true);

        Set<Creature> cartas = new HashSet<>();
        for (String codigoCarta : codigosCartas)
        {
            Creature carta = creatureRepository.findByReferenceCode(codigoCarta).orElseThrow();
            cartas.add(carta);
        }

        mazo.setCards(cartas);
        deckRepository.save(mazo);
    }
}
