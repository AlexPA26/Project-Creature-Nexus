package com.dwes.proyectonexus.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.dwes.proyectonexus.Model.Creature;
import com.dwes.proyectonexus.Model.Deck;
import com.dwes.proyectonexus.Model.Element;
import com.dwes.proyectonexus.Model.MatchResult;
import com.dwes.proyectonexus.Repository.CreatureRepository;
import com.dwes.proyectonexus.Repository.DeckRepository;
import com.dwes.proyectonexus.Repository.ElementRepository;
import com.dwes.proyectonexus.Repository.MatchResultRepository;

@Service
public class NexusService
{
    public static final int MAX_CARTAS_DECK = 8;
    public static final int MAX_COSTE_DECK = 100;
    public static final int MIN_CARTAS_ELEMENTO = 2;
    public static final int MIN_ATAQUE_DEFENSA = 1;
    public static final int MAX_ATAQUE_DEFENSA = 10;
    public static final int MAX_IMAGEN_MB = 1;
    public static final int MAX_IMAGEN_BYTES = MAX_IMAGEN_MB * 1024 * 1024;
    public static final int CARTAS_INICIALES_MANO = 3;
    public static final int PRIMERA_RONDA = 1;
    public static final int RONDAS_CORTAS = 3;
    public static final int RONDAS_NORMALES = 5;
    public static final int RONDAS_LARGAS = 7;
    public static final int DIVISOR_DEFENSA = 2;
    public static final int BONO_ELEMENTAL = 2;
    public static final int PENALIZACION_ELEMENTAL = -1;
    public static final int MAX_NOMBRE_CRIATURA = 60;
    public static final int MAX_NOMBRE_MAZO = 60;
    public static final int MAX_ALIAS = 60;

    private final ElementRepository elementRepository;
    private final CreatureRepository creatureRepository;
    private final DeckRepository deckRepository;
    private final MatchResultRepository matchResultRepository;
    private final Map<Long, MatchState> activeMatches = new ConcurrentHashMap<>();
    private final AtomicLong matchIds = new AtomicLong();
    private final Random random = new Random();
    private final Path uploadDirectory = Paths.get("uploads");

    public NexusService(ElementRepository elementRepository, CreatureRepository creatureRepository,
                        DeckRepository deckRepository, MatchResultRepository matchResultRepository)
    {
        this.elementRepository = elementRepository;
        this.creatureRepository = creatureRepository;
        this.deckRepository = deckRepository;
        this.matchResultRepository = matchResultRepository;
    }

    // Lista todos los elementos y criaturas
    public List<Element> allElements()
    {
        return elementRepository.findAll();
    }

    public List<Creature> allCreatures()
    {
        // Cambiar si pide filtrar por otra cosa (como por ejemplo por elemento)
        return creatureRepository.findAllByOrderByNameAsc();
    }

    public List<Creature> creaturesByElement(String elementName)
    {
        if (elementName == null || elementName.isBlank())
        {
            return allCreatures();
        }
        return creatureRepository.findByElementNameOrderByNameAsc(elementName);
    }

    public Creature findCreature(Long id)
    {
        return creatureRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Criatura no encontrada."));
    }

    public Creature saveCreature(String name, Long elementId, Integer attack, Integer defense,
                                 MultipartFile image, Long creatureId)
    {
        // cleanName es el nombre de la criatura sin espacios al principio ni al final, o una cadena vacía si name es null
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty())
        {
            throw new IllegalArgumentException("Indica un nombre.");
        }

        if (cleanName.length() > MAX_NOMBRE_CRIATURA)
        {
            throw new IllegalArgumentException(
                "El nombre no puede superar " + MAX_NOMBRE_CRIATURA + " caracteres."
            );
        }
        if (attack == null || defense == null
            || attack < MIN_ATAQUE_DEFENSA || attack > MAX_ATAQUE_DEFENSA
            || defense < MIN_ATAQUE_DEFENSA || defense > MAX_ATAQUE_DEFENSA)
        {
            throw new IllegalArgumentException("El ataque y la defensa deben estar entre "
                + MIN_ATAQUE_DEFENSA + " y " + MAX_ATAQUE_DEFENSA + ".");
        }
        Element element = elementRepository.findById(elementId == null ? -1 : elementId)
            .orElseThrow(() -> new IllegalArgumentException("Selecciona un elemento."));

        Creature creature;
        if (creatureId == null)
        {
            creature = new Creature();
        }
        else
        {
            creature = findCreature(creatureId);
            if (!creature.getDecks().isEmpty())
            {
                throw new IllegalArgumentException("No se puede modificar una criatura que pertenece a un mazo.");
            }
        }

        Optional<Creature> duplicate = creatureRepository.findByNameIgnoreCase(cleanName);
        if (duplicate.isPresent() && !duplicate.get().getId().equals(creature.getId()))
        {
            throw new IllegalArgumentException("Ya existe una criatura con ese nombre.");
        }


        creature.setName(cleanName);
        creature.setElement(element);
        creature.setAttack(attack);
        creature.setDefense(defense);
        if (image != null && !image.isEmpty())
        {
            creature.setImage(saveUploadedImage(image));
        }
        else if (creature.getId() == null)
        {
            creature.setImage(defaultImage(element.getName()));
        }
        return creatureRepository.save(creature);
    }

    public void deleteCreature(Long id)
    {
        Creature creature = findCreature(id);
        if (!creature.getDecks().isEmpty())
        {
            throw new IllegalArgumentException("No se puede eliminar una criatura que pertenece a algún mazo.");
        }
        creatureRepository.delete(creature);
    }

    private String saveUploadedImage(MultipartFile image)
    {
        String contentType = image.getContentType();
        String originalName = image.getOriginalFilename();
        String lowerName = originalName == null ? "" : originalName.toLowerCase(Locale.ROOT);

        // Valida el tipo de archivo y la extensión
        boolean allowedType = "image/jpeg".equals(contentType) || "image/png".equals(contentType)|| "image/jpg".equals(contentType);

        boolean allowedName = lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png");
        if (!allowedType || !allowedName)
        {
            throw new IllegalArgumentException("La imagen debe ser JPG o PNG.");
        }

        if (image.getSize() > MAX_IMAGEN_BYTES)
        {
            throw new IllegalArgumentException("La imagen no puede superar " + MAX_IMAGEN_MB + " MB.");
        }
        try
        {
            Files.createDirectories(uploadDirectory);
            String extension = lowerName.endsWith(".png") ? ".png" : ".jpg";
            String fileName = UUID.randomUUID() + extension;
            Files.copy(image.getInputStream(), uploadDirectory.resolve(fileName));
            return "/uploads/" + fileName;
        }
        catch (IOException exception)
        {
            throw new IllegalArgumentException("No se pudo guardar la imagen.");
        }
    }

    // Fallback para cuando no se sube imagen, según el elemento
    private String defaultImage(String elementName)
    {
        if ("Agua".equals(elementName)) return "/img/criaturas/imagen-defecto-agua.webp";
        if ("Planta".equals(elementName)) return "/img/criaturas/imagen-defecto-planta.webp";
        if ("Eléctrico".equals(elementName)) return "/img/criaturas/imagen-defecto-electrico.webp";
        return "/img/criaturas/imagen-defecto-fuego.webp";
    }

    public List<Deck> personalDecks()
    {
        return deckRepository.findByPredefinedFalseOrderByNameAsc();
    }

    public List<Deck> predefinedDecks()
    {
        return deckRepository.findByPredefinedTrue();
    }

    public Deck findDeck(Long id)
    {
        return deckRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Mazo no encontrado."));
    }

    public Deck saveDeck(String name, List<Long> cardIds, Long deckId, LocalDateTime time)
    {

        time = LocalDateTime.now();
        // cleanName es el nombre del mazo sin espacios al principio ni al final, o una cadena vacía si name es null
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty())
        {
            throw new IllegalArgumentException("Indica un nombre para el mazo.");
        }

        if (cleanName.length() > MAX_NOMBRE_MAZO)
        {
            throw new IllegalArgumentException(
                "El nombre no puede superar " + MAX_NOMBRE_MAZO + " caracteres."
            );
        }
        Deck deck;
        if (deckId == null)
        {
            deck = new Deck();
            deck.setPredefined(false);
        }
        else
        {
            deck = findDeck(deckId);
            if (deck.isPredefined())
            {
                throw new IllegalArgumentException("No se puede modificar un mazo predefinido del ordenador.");
            }
        }

        if (cardIds == null || cardIds.size() != MAX_CARTAS_DECK)
        {
            throw new IllegalArgumentException("El mazo debe contener exactamente "
                + MAX_CARTAS_DECK + " cartas distintas.");
        }
        Set<Creature> cards = new HashSet<>();
        for (Long cardId : cardIds)
        {
            Creature card = findCreature(cardId);

            if (!cards.add(card))
            {
                throw new IllegalArgumentException("No puedes repetir una carta dentro del mazo.");
            }
        }


        int cost = 0;

        // Calcula el coste total del mazo y verifica el límite permitido
        for (Creature card : cards)
        {
            cost = cost + card.getCost();
        }

        if (cost > MAX_COSTE_DECK)
        {
            throw new IllegalArgumentException("El coste total es de " + cost
                + " puntos y el máximo es " + MAX_COSTE_DECK + ".");
        }

        Map<String, Integer> counts = new HashMap<>();
        for (Creature card : cards)
        {
            String elementName = card.getElement().getName();
            counts.put(elementName, counts.getOrDefault(elementName, 0) + 1);
        }

        if (counts.getOrDefault("Fuego", 0) < MIN_CARTAS_ELEMENTO
            || counts.getOrDefault("Agua", 0) < MIN_CARTAS_ELEMENTO
            || counts.getOrDefault("Planta", 0) < MIN_CARTAS_ELEMENTO)
        {
            throw new IllegalArgumentException("El mazo necesita al menos "
                + MIN_CARTAS_ELEMENTO + " criaturas de cada elemento.");
        }

        time = LocalDateTime.now();
        
        deck.setDate(time);
        deck.setName(cleanName);
        deck.setCards(cards);
        return deckRepository.save(deck);
    }

    // Elimina un mazo personal. Los de la CPU no se pueden eliminar.
    public void deleteDeck(Long id)
    {
        Deck deck = findDeck(id);
        if (deck.isPredefined())
        {
            throw new IllegalArgumentException("No se puede eliminar un mazo predefinido del ordenador.");
        }

        deck.getCards().clear();
        deckRepository.save(deck);
        deckRepository.delete(deck);
    }

    // startMatch inicia una partida con un alias, un mazo y un número de rondas
    public MatchState startMatch(String alias, Long deckId, int rounds)
    {
        String cleanAlias = alias == null ? "" : alias.trim();
        if (cleanAlias.isEmpty())
        {
            throw new IllegalArgumentException("Indica un alias.");
        }

        if (cleanAlias.length() > MAX_ALIAS)
        {
            throw new IllegalArgumentException(
                "El alias no puede superar " + MAX_ALIAS + " caracteres."
            );
        }

        if (rounds != RONDAS_CORTAS && rounds != RONDAS_NORMALES && rounds != RONDAS_LARGAS)
        {
            throw new IllegalArgumentException("Selecciona una partida de " + RONDAS_CORTAS + ", " + RONDAS_NORMALES + " o " + RONDAS_LARGAS + " rondas.");
        }

        Deck playerDeck = findDeck(deckId);
        if (playerDeck.isPredefined())
        {
            throw new IllegalArgumentException("Debes elegir uno de tus mazos personales.");
        }
        if (!isValidDeck(playerDeck))
        {
            throw new IllegalArgumentException("El mazo seleccionado no es válido.");
        }

        List<Deck> rivals = predefinedDecks();
        Deck rivalDeck = rivals.get(random.nextInt(rivals.size()));
        List<Creature> playerCards = new ArrayList<>(playerDeck.getCards());
        Collections.shuffle(playerCards);


        if (playerCards.size() != MAX_CARTAS_DECK)
        {
            throw new IllegalArgumentException("El mazo seleccionado no tiene "
                + MAX_CARTAS_DECK + " cartas.");
        }

        MatchState state = new MatchState();
        state.id = matchIds.incrementAndGet();
        state.alias = cleanAlias;
        state.playerDeck = playerDeck;
        state.rivalDeck = rivalDeck;
        state.rounds = rounds;
        state.currentRound = PRIMERA_RONDA;
        // subList es inclusivo en el índice inicial y exclusivo en el índice final, por eso se usa subList(0, CARTAS_INICIALES_MANO)
        // para obtener las primeras 3 cartas y subList(CARTAS_INICIALES_MANO, playerCards.size()) para obtener
        // el resto.
        state.hand = new ArrayList<>(playerCards.subList(0, CARTAS_INICIALES_MANO));
        state.available = new ArrayList<>(playerCards.subList(CARTAS_INICIALES_MANO, playerCards.size()));
        state.discarded = new ArrayList<>();
        state.rivalCards = new ArrayList<>(rivalDeck.getCards());
        Collections.shuffle(state.rivalCards);
        activeMatches.put(state.id, state);
        return state;
    }

    private boolean isValidDeck(Deck deck)
    {
        if (deck.getCards().size() != MAX_CARTAS_DECK
            || deck.getCost() > MAX_COSTE_DECK)
        {
            return false;
        }
        Map<String, Integer> counts = new HashMap<>();
        for (Creature card : deck.getCards())
        {
            counts.put(card.getElement().getName(), counts.getOrDefault(card.getElement().getName(), 0) + 1);
        }
        return counts.getOrDefault("Fuego", 0) >= MIN_CARTAS_ELEMENTO
            && counts.getOrDefault("Agua", 0) >= MIN_CARTAS_ELEMENTO
            && counts.getOrDefault("Planta", 0) >= MIN_CARTAS_ELEMENTO;
    }

    public MatchState getMatch(Long id)
    {
        MatchState state = activeMatches.get(id);
        if (state == null)
        {
            throw new IllegalArgumentException("La partida no existe o ya fue abandonada.");
        }

        return state;
    }

    public MatchState playRound(Long matchId, Long cardId)
    {
        MatchState state = getMatch(matchId);
        if (state.finished)
        {
            throw new IllegalArgumentException("La partida ya ha finalizado.");
        }
        Creature playerCard = null;
        for (Creature card : state.hand)
        {
            if (card.getId().equals(cardId))
            {
                playerCard = card;
                break;
            }
        }
        if (playerCard == null)
        {
            throw new IllegalArgumentException("Esa carta no está disponible en tu mano.");
        }
        if (state.rivalCards.isEmpty())
        {
            throw new IllegalArgumentException("El mazo rival ya no tiene cartas disponibles.");
        }

        Creature rivalCard = state.rivalCards.remove(0);
        state.rivalUsed.add(rivalCard);
        state.hand.remove(playerCard);
        state.discarded.add(playerCard);

        RoundResult round = resolveRound(playerCard, rivalCard);
        round.number = state.currentRound;
        state.lastRound = round;
        state.roundResults.add(round);
        if ("Victoria".equals(round.result)) state.playerWins++;
        if ("Derrota".equals(round.result)) state.rivalWins++;
        if ("Empate".equals(round.result)) state.draws++;

        if (!state.available.isEmpty())
        {
            state.hand.add(state.available.remove(0));
        }
        state.currentRound++;

        if (state.currentRound > state.rounds)
        {
            state.finished = true;
            finishMatch(state);
        }
        return state;
    }

    public RoundResult resolveRound(Creature playerCard, Creature rivalCard)
    {
        int playerBonus = elementBonus(playerCard.getElement().getName(), rivalCard.getElement().getName());
        int rivalBonus = elementBonus(rivalCard.getElement().getName(), playerCard.getElement().getName());
        int playerStrength = playerCard.getAttack()
            + playerCard.getDefense() / DIVISOR_DEFENSA + playerBonus;
        int rivalStrength = rivalCard.getAttack()
            + rivalCard.getDefense() / DIVISOR_DEFENSA + rivalBonus;

        RoundResult result = new RoundResult();
        result.playerCard = playerCard;
        result.rivalCard = rivalCard;
        result.playerStrength = playerStrength;
        result.rivalStrength = rivalStrength;

        if (playerStrength > rivalStrength)
        {
            result.result = "Victoria";
            result.explanation = playerCard.getName() + " wins with power " + playerStrength
                + " against " + rivalStrength + " from " + rivalCard.getName()
                + ". Attack, half defense, and elemental advantage are used.";
        }
        else if (rivalStrength > playerStrength)
        {
            result.result = "Derrota";
            result.explanation = rivalCard.getName() + " wins with power " + rivalStrength
                + " against " + playerStrength + " from " + playerCard.getName()
                + ". Attack, half defense, and elemental advantage are used.";
        }
        else
        {
            result.result = "Empate";
            result.explanation = "Powers are equal: " + playerStrength + " against " + rivalStrength
                + ". Attack, defense, and element are considered.";
        }
        return result;

    }

    // Calcula la bonificación o penalización elemental según el tipo de carta del jugador y del rival
    private int elementBonus(String attacker, String defender)
    {
        if ("Fuego".equals(attacker) && "Planta".equals(defender)) return BONO_ELEMENTAL;
        if ("Planta".equals(attacker) && "Agua".equals(defender)) return BONO_ELEMENTAL;
        if ("Agua".equals(attacker) && "Fuego".equals(defender)) return BONO_ELEMENTAL;
        if ("Fuego".equals(attacker) && "Agua".equals(defender)) return PENALIZACION_ELEMENTAL;
        if ("Planta".equals(attacker) && "Fuego".equals(defender)) return PENALIZACION_ELEMENTAL;
        if ("Agua".equals(attacker) && "Planta".equals(defender)) return PENALIZACION_ELEMENTAL;
        return 0;
    }

    private void finishMatch(MatchState state)
    {
        if (state.saved) return;

        String result;

        // Determina el resultado final de la partida
        if (state.playerWins > state.rivalWins) result = "Victoria";

        else if (state.rivalWins > state.playerWins) result = "Derrota";

        else result = "Empate"; 

        MatchResult matchResult = new MatchResult();
        matchResult.setFinishedAt(LocalDateTime.now());
        matchResult.setAlias(state.alias);
        matchResult.setPlayerDeckName(state.playerDeck.getName());
        matchResult.setRivalDeckName(state.rivalDeck.getName());
        matchResult.setRounds(state.rounds);
        matchResult.setPlayerWins(state.playerWins);
        matchResult.setRivalWins(state.rivalWins);
        matchResult.setDraws(state.draws);
        matchResult.setResult(result);
        matchResultRepository.save(matchResult);
        state.saved = true;
        state.finalResult = matchResult;
    }

    // Si el usuario abandona la partida, se elimina del mapa de partidas activas y no se guarda el resultado
    public void abandonMatch(Long id)
    {
        activeMatches.remove(id);
    }

    public List<MatchResult> history(Integer rounds)
    {
        if (rounds == null) return matchResultRepository.findAllByOrderByFinishedAtDesc();
        return matchResultRepository.findByRoundsOrderByFinishedAtDesc(rounds);
    }

    // Clases internas para mantener el estado de la partida y los resultados de cada ronda
    public static class MatchState
    {
        public Long id; // Identificador único de la partida
        public String alias; // Alias del jugador
        public Deck playerDeck; // Mazo del jugador
        public Deck rivalDeck; // Mazo del rival
        public int rounds; // Número total de rondas a jugar
        public int currentRound; // Número de la ronda actual
        public int playerWins; // Número de rondas ganadas por el jugador
        public int rivalWins; // Número de rondas ganadas por el rival
        public int draws; // Número de rondas empatadas
        public boolean finished; // Indica si la partida ha finalizado
        public boolean saved; // Indica si el resultado de la partida ya se ha guardado en la base de datos
        public MatchResult finalResult; // Resultado final de la partida, si ya se ha guardado
        public List<Creature> hand = new ArrayList<>();
        public List<Creature> available = new ArrayList<>();
        public List<Creature> discarded = new ArrayList<>();
        public List<Creature> rivalCards = new ArrayList<>();
        public Set<Creature> rivalUsed = new HashSet<>();
        public RoundResult lastRound;
        public List<RoundResult> roundResults = new ArrayList<>();
    }

    public static class RoundResult
    {
        public int number; // Número de la ronda
        public Creature playerCard; // Carta jugada por el jugador y el rival en esta ronda
        public Creature rivalCard; // Carta jugada por el jugador y el rival en esta ronda
        public int playerStrength; // Fuerza total calculada para cada carta, incluyendo ataque, defensa y bonificación elemental
        public int rivalStrength; // Fuerza total calculada para cada carta, incluyendo ataque, defensa y bonificación elemental
        public String result; // "Victoria", "Derrota" o "Empate"
        public String explanation; // Explicación de cómo se determinó el resultado de la ronda
    }
}
