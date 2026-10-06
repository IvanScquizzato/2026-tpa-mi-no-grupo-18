package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.dds.front_end_app.services.back_services.donaciones.EntidadBeneficiariaApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequestMapping("/personaAdministradora")
@Controller
public class PersonaAdministradoraController {
  private static final Logger log = LoggerFactory.getLogger(PersonaAdministradoraController.class);

  private final EntidadBeneficiariaApiService entidadBeneficiariaApiService;

  public PersonaAdministradoraController(EntidadBeneficiariaApiService entidadBeneficiariaApiService) {
    this.entidadBeneficiariaApiService = entidadBeneficiariaApiService;
  }

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/personaAdministradora/gestionDeDonantes";
  }

  @GetMapping("/gestionDeDonantes")
  public String gestionDeDonantes(Model model) {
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
    model.addAttribute("titulo", "Camiones");
    model.addAttribute("vistaActual", "camiones");
    return "personaAdministradora/camiones";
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

  @GetMapping("/registrarEntidadBeneficiaria")
  public String registrarEntidadBeneficiaria(Model model) {
    model.addAttribute("titulo", "Registrar entidad beneficiaria");
    model.addAttribute("vistaActual", "registrarEntidadBeneficiaria");
    return "personaAdministradora/registrarEntidadBeneficiaria";
  }

  // TODO: crear también el usuario en autenticacion-service para que la entidad pueda iniciar sesión.
  // Hoy solo se da de alta en donaciones-service.
  @PostMapping("/registrarEntidadBeneficiaria")
  public String procesarRegistroEntidadBeneficiaria(@ModelAttribute RegistroEntidadBeneficiariaForm form,
                                                    Model model,
                                                    RedirectAttributes redirectAttributes) {
    try {
      EntidadBeneficiariaDTO entidad = entidadBeneficiariaApiService.crear(form.toRequest());
      redirectAttributes.addFlashAttribute("exito",
          "La entidad \"" + entidad.razonSocial() + "\" se registró correctamente.");
      return "redirect:/personaAdministradora/registrarEntidadBeneficiaria";
    } catch (Exception e) {
      log.error("Error al registrar entidad beneficiaria: {}", e.getMessage());
      model.addAttribute("titulo", "Registrar entidad beneficiaria");
      model.addAttribute("vistaActual", "registrarEntidadBeneficiaria");
      model.addAttribute("error", "No se pudo registrar la entidad. Intentá nuevamente.");
      // Se devuelve lo que cargó el usuario para que no tenga que completar todo de nuevo
      model.addAttribute("form", form);
      return "personaAdministradora/registrarEntidadBeneficiaria";
    }
  }
}
