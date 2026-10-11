package ar.edu.utn.frba.dds.front_end_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import ar.edu.utn.frba.dds.front_end_app.dto.donante.DonanteDto;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionRequest;
import ar.edu.utn.frba.dds.front_end_app.dto.logistica.CamionResponse;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.DonanteApiService;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.logistica.LogisticaApiService;
import java.util.List;
import org.springframework.web.bind.annotation.RequestParam;

@RequestMapping("/personaAdministradora")
@Controller
public class PersonaAdministradoraController {

  private final DonanteApiService donanteApiService;
  private final LogisticaApiService logisticaApiService;

  public PersonaAdministradoraController(DonanteApiService donanteApiService,
                                          LogisticaApiService logisticaApiService) {
    this.donanteApiService = donanteApiService;
    this.logisticaApiService = logisticaApiService;
  }

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/gestionDeDonantes")
  public String gestionDeDonantes(
        @org.springframework.web.bind.annotation.RequestParam(required = false) String buscar,
        @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "todos") String tipo,
        @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "todos") String estado,
        Model model) {
    List<DonanteDto> donantes = donanteApiService.getAll(buscar, tipo, estado);
    model.addAttribute("donantes", donantes);
    model.addAttribute("paramBuscar", buscar);
    model.addAttribute("paramTipo", tipo);
    model.addAttribute("paramEstado", estado);
    model.addAttribute("totalDonantes", donantes.size());
    model.addAttribute("titulo", "Gestión de donantes");
    model.addAttribute("vistaActual", "gestionDeDonantes");
    return "personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/registroDeDonaciones")
  public String registroDeDonaciones(Model model) {
    model.addAttribute("titulo", "Registro de donaciones");
    model.addAttribute("vistaActual", "registroDeDonaciones");
    return "personaAdministradora/registroDeDonaciones";
  }

  @GetMapping("/asignacionDeDonaciones")
  public String asignacionDeDonaciones(Model model) {
    model.addAttribute("titulo", "Asignación de donaciones");
    model.addAttribute("vistaActual", "asignacionDeDonaciones");
    return "personaAdministradora/asignacionDeDonaciones";
  }

  @GetMapping("/camiones")
  public String camiones(Model model) {
    List<CamionResponse> camiones = logisticaApiService.obtenerTodosLosCamiones();
    model.addAttribute("camiones", camiones);
    model.addAttribute("totalCamiones", camiones.size());
    model.addAttribute("titulo", "Camiones");
    model.addAttribute("vistaActual", "camiones");
    return "personaAdministradora/camiones";
  }

  @PostMapping("/camiones")
  public String agregarCamion(CamionRequest request, RedirectAttributes redirectAttributes) {
      try {
          logisticaApiService.agregarCamion(request);
          redirectAttributes.addFlashAttribute("mensajeExito", "Camión registrado con éxito.");
      } catch (Exception e) {
          redirectAttributes.addFlashAttribute("mensajeError", "Error al agregar camión: " + e.getMessage());
      }
      return "redirect:/personaAdministradora/camiones";
  }

  @PostMapping("/camiones/{id}/eliminar")
  public String eliminarCamion(@PathVariable("id") String id, RedirectAttributes redirectAttributes) {
      try {
          logisticaApiService.eliminarCamion(id);
          redirectAttributes.addFlashAttribute("mensajeExito", "Camión eliminado correctamente.");
      } catch (Exception e) {
          redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar el camión: " + e.getMessage());
      }
      return "redirect:/personaAdministradora/camiones";
  }

  @PostMapping("/camiones/{id}/iniciarViaje")
  public String iniciarViajeCamion(@PathVariable("id") String id) {
      logisticaApiService.iniciarViaje(id);
      return "redirect:/personaAdministradora/camiones";
  }

  @GetMapping("/ranking")
  public String ranking(Model model) {
    model.addAttribute("titulo", "Ranking");
    model.addAttribute("vistaActual", "ranking");
    return "personaAdministradora/ranking";
  }

  @GetMapping("/registrarDonante")
  public String registrarDonante(Model model) {
    model.addAttribute("titulo", "Registrar donante");
    model.addAttribute("vistaActual", "registrarDonante");
    return "personaAdministradora/registrarDonante";
  }

  @GetMapping("/registrarRepresentante")
  public String registrarRepresentante(Model model) {
    model.addAttribute("titulo", "Registrar representante");
    model.addAttribute("vistaActual", "registrarRepresentante");
    return "personaAdministradora/registrarRepresentante";
  }

  @PostMapping("/donantes/{id}/baja")
  public String bajaDonante(@PathVariable("id") Long id) {
      donanteApiService.darDeBajaDonante(id);
      return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @PostMapping("/donantes/{id}/alta")
  public String altaDonante(@PathVariable("id") Long id) {
      donanteApiService.darDeAltaDonante(id);
      return "redirect:/personaAdministradora/gestionDeDonantes";
  }
}
