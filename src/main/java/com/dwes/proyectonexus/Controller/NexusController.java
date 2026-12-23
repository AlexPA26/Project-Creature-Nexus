package com.dwes.proyectonexus.Controller;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.dwes.proyectonexus.Model.Creature;
import com.dwes.proyectonexus.Model.Deck;
import com.dwes.proyectonexus.Service.NexusService;

@Controller
public class NexusController
{

    private final NexusService service;

    public NexusController(NexusService service)
    {
        this.service = service;
    }

    // Envía las reglas configurables a las páginas Thymeleaf.
    // !!!! Muy importante si se añaden nuevas reglas !!!!!
    private void agregarReglasAlModelo(Model model)
    {
        model.addAttribute("maxCartasMazo", NexusService.MAX_CARTAS_DECK);
        model.addAttribute("maxCosteMazo", NexusService.MAX_COSTE_DECK);
        model.addAttribute("minCartasElemento", NexusService.MIN_CARTAS_ELEMENTO);
        model.addAttribute("minAtaqueDefensa", NexusService.MIN_ATAQUE_DEFENSA);
        model.addAttribute("maxAtaqueDefensa", NexusService.MAX_ATAQUE_DEFENSA);
        model.addAttribute("cartasMano", NexusService.CARTAS_INICIALES_MANO);
        model.addAttribute("rondasCortas", NexusService.RONDAS_CORTAS);
        model.addAttribute("rondasNormales", NexusService.RONDAS_NORMALES);
        model.addAttribute("rondasLargas", NexusService.RONDAS_LARGAS);
        model.addAttribute("bonoElemental", NexusService.BONO_ELEMENTAL);
        model.addAttribute("penalizacionElemental", NexusService.PENALIZACION_ELEMENTAL);
        model.addAttribute("divisorDefensa", NexusService.DIVISOR_DEFENSA);
        model.addAttribute("maxImagenMb", NexusService.MAX_IMAGEN_MB);

        // Esto no se pide en el enunciado pero es siempre útil para evitar nombres GIGANTES
        model.addAttribute("maxNombreCriatura", NexusService.MAX_NOMBRE_CRIATURA);
        model.addAttribute("maxNombreMazo", NexusService.MAX_NOMBRE_MAZO);
        model.addAttribute("maxAlias", NexusService.MAX_ALIAS);
    }

    // Paginas principales

    @GetMapping({"/", "/inicio"})
    public String inicio(Model model)
    {
        agregarReglasAlModelo(model);
        return "inicio";
    }

    // Pagina de reglas
    @GetMapping("/reglas")
    public String reglas(Model model)
    {
        agregarReglasAlModelo(model);
        return "reglas";
    }

    // Catalogo de criaturas

    @GetMapping("/cartas")
    public String mostrarCartas(@RequestParam(required = false) String tipo,
                                @RequestParam(required = false) String error,
                                @RequestParam(required = false) String success,
                                Model model)
    {
        model.addAttribute("cartas", service.creaturesByElement(tipo));
        model.addAttribute("tipo", tipo);
        model.addAttribute("error", error);
        model.addAttribute("success", success);
        return "cartas";
    }

    @GetMapping("/cartas/nueva")
    public String formularioNuevaCarta(Model model)
    {
        model.addAttribute("criatura", new Creature());
        model.addAttribute("elementos", service.allElements());
        model.addAttribute("editando", false);
        agregarReglasAlModelo(model);
        return "formulario-carta";
    }

    // Este GetMapping es para editar una criatura existente, se pasa el ID de la criatura a editar en la URL.
    @GetMapping("/cartas/{id}/editar")
    public String formularioEditarCarta(@PathVariable Long id, Model model)
    {
        Creature carta = service.findCreature(id);

        if (!carta.getDecks().isEmpty())
        {
            return mostrarCartas(null, "No se puede modificar una criatura que pertenece a un mazo.",
                                  null, model);
        }

        model.addAttribute("criatura", carta);
        model.addAttribute("elementos", service.allElements());
        model.addAttribute("editando", true);
        agregarReglasAlModelo(model);
        return "formulario-carta";
    }

    // Este PostMapping es para crear una nueva criatura, se pasa null como ID ya que es una nueva criatura.
    // Esto CREA una nueva criatura, no la edita, para editarla se utiliza el PostMapping de abajo.
    @PostMapping("/cartas")
    public String crearCarta(@RequestParam String nombre,
                             @RequestParam Long tipoId,
                             @RequestParam Integer ataque,
                             @RequestParam Integer defensa,
                             @RequestParam(required = false) MultipartFile imagenArchivo,
                             RedirectAttributes mensajes) {
        try
        {
            service.saveCreature(nombre, tipoId, ataque, defensa, imagenArchivo, null);
            mensajes.addAttribute("success", "Criatura guardada correctamente.");
            return "redirect:/cartas";
        }

        catch (IllegalArgumentException error)
        {
            // Si hay un error, redirige a la página de cartas con el mensaje de error
            mensajes.addAttribute("error", error.getMessage());
            return "redirect:/cartas";
        }
    }

    // Este PostMapping es para editar una criatura existente, se pasa el ID de la criatura a editar en la URL.
    @PostMapping("/cartas/{id}")
    public String editarCarta(@PathVariable Long id,
                              @RequestParam String nombre,
                              @RequestParam Long tipoId,
                              @RequestParam Integer ataque,
                              @RequestParam Integer defensa,
                              @RequestParam(required = false) MultipartFile imagenArchivo,
                              RedirectAttributes mensajes) {
        try
        {
            service.saveCreature(nombre, tipoId, ataque, defensa, imagenArchivo, id);
            mensajes.addAttribute("success", "Criatura modificada correctamente.");
        }
        catch (IllegalArgumentException error)
        {
            mensajes.addAttribute("error", error.getMessage());
        }

        return "redirect:/cartas";
    }

    @PostMapping("/cartas/{id}/eliminar")
    public String eliminarCarta(@PathVariable Long id, RedirectAttributes mensajes) {
        try
        {
            service.deleteCreature(id);
            mensajes.addAttribute("success", "Criatura eliminada.");
        }
        catch (IllegalArgumentException error)
        {
            mensajes.addAttribute("error", error.getMessage());
        }

        return "redirect:/cartas";
    }

    // Mazos

    @GetMapping("/mazos")
    public String mostrarMazos(@RequestParam(required = false) String error,
                               @RequestParam(required = false) String success,
                               Model model)
    {
        model.addAttribute("personales", service.personalDecks());
        model.addAttribute("predefinidos", service.predefinedDecks());
        model.addAttribute("error", error);
        model.addAttribute("success", success);
        agregarReglasAlModelo(model);
        return "mazos";
    }

    @GetMapping("/mazos/nuevo")
    public String formularioNuevoMazo(Model model)
    {
        model.addAttribute("mazo", new Deck());
        model.addAttribute("cartas", service.allCreatures());
        model.addAttribute("editando", false);
        agregarReglasAlModelo(model);
        return "formulario-mazo";
    }


    @GetMapping("/mazos/{id}/editar")
    public String formularioEditarMazo(@PathVariable Long id, Model model)
    {
        Deck mazo = service.findDeck(id);

        if (mazo.isPredefined())
        {
            return mostrarMazos("No se puede editar un mazo predefinido del ordenador.", null, model);
        }

        List<Long> cartasSeleccionadas = new ArrayList<>();
        // Se obtienen los IDs de las cartas del mazo para enviarlos al formulario y que aparezcan seleccionadas
        for (Creature carta : mazo.getCards())
        {
            cartasSeleccionadas.add(carta.getId());
        }

        model.addAttribute("mazo", mazo);
        model.addAttribute("cartas", service.allCreatures());
        model.addAttribute("seleccionadas", cartasSeleccionadas);
        model.addAttribute("editando", true);
        agregarReglasAlModelo(model);
        return "formulario-mazo";
    }

    @GetMapping("/mazos/{id}/duplicar")
    public String duplicarMazo(@PathVariable Long id, Model model, LocalDateTime time)
    {
        Deck mazo = service.findDeck(id);
        Deck nuevoMazo = new Deck();
        String prefixCopy = "Copia de ";
        String subfixCopy = ")";
        int contador = 1;
        String copiaNombre = "";

        boolean addSubfix = true;

        if (mazo.getName().endsWith(subfixCopy))
        {
            contador = mazo.getName().charAt(mazo.getName().length() - 1);
            System.out.println("MARCA DUPLICAR: " + contador);
            addSubfix = false;
        }


        System.out.println(mazo.getName());

        if (mazo.getName().startsWith(prefixCopy))
        {
            if (mazo.getName().endsWith(contador + subfixCopy))
            {
                contador++;
                if (addSubfix) copiaNombre = prefixCopy + mazo.getName() + " (" + contador + subfixCopy;
                if (!addSubfix) copiaNombre = prefixCopy + mazo.getName();
            }
            else
            {
                if (addSubfix) copiaNombre = mazo.getName() + " (" + contador + subfixCopy;
                if (!addSubfix) copiaNombre = mazo.getName();
            }
        }
        else
        {
            copiaNombre = prefixCopy + mazo.getName();
        }

        Set<Creature> copiaCartas = mazo.getCards();
        String copiaReference = mazo.getReferenceCode();
//        int copiaCoste = mazo.getCost();

        List<Long> idCartas = new ArrayList<>();

        for (Creature carta : mazo.getCards())
        {
            idCartas.add(carta.getId());
        }

        nuevoMazo.setName(copiaNombre);
        nuevoMazo.setCards(copiaCartas);
        nuevoMazo.setReferenceCode(copiaReference);

        service.saveDeck(copiaNombre, idCartas, null, time);

        return "redirect:/mazos";
    }
    @PostMapping("/mazos")
    public String crearMazo(@RequestParam String nombre,
                            @RequestParam(required = false) List<Long> cartaIds,
                            @RequestParam(required = false) LocalDateTime time,
                            RedirectAttributes mensajes)
    {
        time = LocalDateTime.now();
        try
        {
            service.saveDeck(nombre, cartaIds, null, time);
            mensajes.addAttribute("success", "Mazo guardado correctamente.");
        }
        catch (IllegalArgumentException error)
        {
            mensajes.addAttribute("error", error.getMessage());
        }

        return "redirect:/mazos";
    }

    @PostMapping("/mazos/{id}")
    public String editarMazo(@PathVariable Long id,
                             @RequestParam String nombre,
                             @RequestParam(required = false) List<Long> cartaIds,
                             @RequestParam(required = false) LocalDateTime time,
                             RedirectAttributes mensajes)
    {
        try
        {
            service.saveDeck(nombre, cartaIds, id, time);
            mensajes.addAttribute("success", "Mazo actualizado correctamente.");
        }
        catch (IllegalArgumentException error)
        {
            mensajes.addAttribute("error", error.getMessage());
        }
        return "redirect:/mazos";
    }

    @PostMapping("/mazos/{id}/eliminar")
    public String eliminarMazo(@PathVariable Long id, RedirectAttributes mensajes)
    {
        try
        {
            service.deleteDeck(id);
            mensajes.addAttribute("success", "Deck deleted correctly.");
        }
        catch (IllegalArgumentException error)
        {
            mensajes.addAttribute("error", error.getMessage());
        }
        return "redirect:/mazos";
    }

    // Partidas

    @GetMapping("/nueva-partida")
    public String nuevaPartida(@RequestParam(required = false) String error, Model model)
    {
        model.addAttribute("personales", service.personalDecks());
        model.addAttribute("error", error);
        agregarReglasAlModelo(model);
        return "nueva-partida";
    }

    // RedirectAttributes sirve para enviar mensajes de error a la página de nueva partida si ocurre algún problema al iniciar la partida.
    @PostMapping("/nueva-partida")
    public String iniciarPartida(@RequestParam String alias,
                                 @RequestParam Long mazoId,
                                 @RequestParam int numeroRondas,
                                 RedirectAttributes mensajes)
    {
        try
        {
            NexusService.MatchState partida = service.startMatch(alias, mazoId, numeroRondas);
            return "redirect:/combate/" + partida.id;
        }
        catch (IllegalArgumentException error) {
            mensajes.addAttribute("error", error.getMessage());
            return "redirect:/nueva-partida";
        }
    }

    // El RequestParam error es opcional, se utiliza para mostrar mensajes de error en la página de combate si ocurre algún problema al jugar una ronda.
    @GetMapping("/combate/{id}")
    public String mostrarCombate(@PathVariable Long id,
                                 @RequestParam(required = false) String error,
                                 Model model)
    {
        NexusService.MatchState partida = service.getMatch(id);

        if (partida.finished)
        {
            return "redirect:/resultado/" + id;
        }

        model.addAttribute("partida", partida);
        model.addAttribute("disponibles", partida.hand.size());
        model.addAttribute("restantes", partida.available.size());
        model.addAttribute("descartadas", partida.discarded.size());
        model.addAttribute("error", error);
        return "combate";
    }

    @PostMapping("/combate/{id}/jugar")
    public String jugarRonda(@PathVariable Long id,
                             @RequestParam Long cartaId,
                             RedirectAttributes mensajes)
    {
        try
        {
            NexusService.MatchState partida = service.playRound(id, cartaId);
            if (partida.finished)
            {
                return "redirect:/resultado/" + id;
            }
        }
        catch (IllegalArgumentException error)
        {
            mensajes.addAttribute("error", error.getMessage());
        }
        return "redirect:/combate/" + id;
    }

    @PostMapping("/combate/{id}/abandonar")
    public String abandonarPartida(@PathVariable Long id)
    {
        service.abandonMatch(id);
        return "redirect:/nueva-partida";
    }

    @GetMapping("/resultado/{id}")
    public String mostrarResultado(@PathVariable Long id, Model model)
    {
        NexusService.MatchState partida = service.getMatch(id);

        // Si la partida no ha terminado, redirige al combate, ya que no se puede mostrar el resultado aún
        if (!partida.finished)
        {
            return "redirect:/combate/" + id;
        }

        model.addAttribute("partida", partida);
        model.addAttribute("resultado", partida.finalResult);
        return "resultado";
    }

    // Historial

    @GetMapping("/historial")
    public String mostrarHistorial(@RequestParam(required = false) Integer tipo, Model model)
    {
        // Validar el parámetro tipo, solo se permiten los valores 3, 5 y 7, si no es uno de esos valores,
        // se establece como null para mostrar todas las partidas
        if (tipo != null
            && tipo != NexusService.RONDAS_CORTAS
            && tipo != NexusService.RONDAS_NORMALES
            && tipo != NexusService.RONDAS_LARGAS)
        {
            tipo = null;
        }

        model.addAttribute("partidas", service.history(tipo));
        model.addAttribute("tipo", tipo);
        agregarReglasAlModelo(model);
        return "historial";
    }
}
