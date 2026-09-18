package ar.edu.utn.frba.dds.front_end_app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccesoController {
  @GetMapping("/")
  public String home() {
    return "redirect:/main";
  }
}
