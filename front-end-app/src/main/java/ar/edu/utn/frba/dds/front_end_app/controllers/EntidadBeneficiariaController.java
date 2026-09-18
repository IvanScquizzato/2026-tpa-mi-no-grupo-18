package ar.edu.utn.frba.dds.front_end_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/entidadBeneficiaria")
@Controller
public class EntidadBeneficiariaController {

  @GetMapping("/")
  public String home(Model model) {
    return "redirect:/entidadBeneficiaria/misNecesidades";
  }

  @GetMapping("/misNecesidades")
  public String misNecesidades(Model model) {
    model.addAttribute("titulo", "Mis necesidades");
    model.addAttribute("vistaActual", "misNecesidades");
    return "entidadBeneficiaria/misNecesidades";
  }
  @GetMapping("/nuevaNecesidad")
  public String nuevaNecesidad(Model model) {
    model.addAttribute("titulo", "Nueva necesidad");
    model.addAttribute("vistaActual", "nuevaNecesidad");
    return "entidadBeneficiaria/nuevaNecesidad";
  }
  @GetMapping("/donacionesAsignadas")
  public String donacionesAsignadas(Model model) {
    model.addAttribute("titulo", "Donaciones asignadas");
    model.addAttribute("vistaActual", "donacionesAsignadas");
    return "entidadBeneficiaria/donacionesAsignadas";
  }
  @GetMapping("/donacionesEnMovimiento")
  public String donacionesEnMovimiento(Model model) {
    model.addAttribute("titulo", "Donaciones en movimiento");
    model.addAttribute("vistaActual", "donacionesEnMovimiento");
    return "entidadBeneficiaria/donacionesEnMovimiento";
  }

  @GetMapping("/detalleNecesidad")
  public String detalleNecesidad(Model model) {
    model.addAttribute("titulo", "Detalle necesidad");
    model.addAttribute("vistaActual", "detalleNecesidad");
    return "entidadBeneficiaria/detalleNecesidad";
  }
}
