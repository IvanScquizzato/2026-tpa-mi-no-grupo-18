package ar.edu.utn.frba.dds.front_end_app.controllers;

import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.dds.front_end_app.dto.entidad_beneficiaria.NecesidadDTO;
import ar.edu.utn.frba.dds.front_end_app.services.EntidadBeneficiariaServiceImpl;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/entidadBeneficiaria")
@Controller
public class EntidadBeneficiariaController {
  private final EntidadBeneficiariaServiceImpl entidadBeneficiariaService;

  public EntidadBeneficiariaController(EntidadBeneficiariaServiceImpl entidadBeneficiariaService) {
    this.entidadBeneficiariaService = entidadBeneficiariaService;
  }

  @GetMapping("")
  public String home(Model model) {
    return "redirect:/entidadBeneficiaria/misNecesidades";
  }

  @GetMapping("/misNecesidades")
  public String misNecesidades(Model model, Authentication authentication) {
    long id = 1;
    List<NecesidadDTO>  necesidades = entidadBeneficiariaService.getNecesidadesByIdEntidad(id);

    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vistaActual", "misNecesidades");
    model.addAttribute("necesidades",necesidades);
    return "entidadBeneficiaria/misNecesidades";
  }
  @GetMapping("/nuevaNecesidad")
  public String nuevaNecesidad(Model model) {
    long id = 1;
    EntidadBeneficiariaDTO entidad = entidadBeneficiariaService.getEntidadById(id);
    model.addAttribute("titulo", "Nueva necesidad");
    model.addAttribute("vistaActual", "nuevaNecesidad");
    return "entidadBeneficiaria/nuevaNecesidad";
  }
  @GetMapping("/donacionesAsignadas")
  public String donacionesAsignadas(Model model) {
    long id = 1;
    EntidadBeneficiariaDTO entidad = entidadBeneficiariaService.getEntidadById(id);
    model.addAttribute("titulo", "Donaciones asignadas");
    model.addAttribute("vistaActual", "donacionesAsignadas");
    return "entidadBeneficiaria/donacionesAsignadas";
  }
  @GetMapping("/donacionesEnMovimiento")
  public String donacionesEnMovimiento(Model model) {
    long id = 1;
    EntidadBeneficiariaDTO entidad = entidadBeneficiariaService.getEntidadById(id);
    model.addAttribute("titulo", "Donaciones en movimiento");
    model.addAttribute("vistaActual", "donacionesEnMovimiento");
    return "entidadBeneficiaria/donacionesEnMovimiento";
  }

  @GetMapping("/detalleNecesidad")
  public String detalleNecesidad(Model model) {
    long id = 1;
    EntidadBeneficiariaDTO entidad = entidadBeneficiariaService.getEntidadById(id);
    model.addAttribute("titulo", "Detalle necesidad");
    model.addAttribute("vistaActual", "detalleNecesidad");
    return "entidadBeneficiaria/detalleNecesidad";
  }
}
