package ar.edu.utn.frba.dds.front_end_app.config;

import ar.edu.utn.frba.dds.front_end_app.interceptors.VerificarIdDonanteInterceptor;
import ar.edu.utn.frba.dds.front_end_app.interceptors.VerificarIdEntidadInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  private final VerificarIdEntidadInterceptor verificarIdEntidadInterceptor;
  private final VerificarIdDonanteInterceptor verificarIdDonanteInterceptor;
  public WebMvcConfig(VerificarIdEntidadInterceptor verificarIdEntidadInterceptor, VerificarIdDonanteInterceptor verificarIdDonanteInterceptor) {
    this.verificarIdEntidadInterceptor = verificarIdEntidadInterceptor;
    this.verificarIdDonanteInterceptor = verificarIdDonanteInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry){
    registry.addInterceptor(verificarIdEntidadInterceptor)
        .addPathPatterns("/entidadBeneficiaria/**");
    registry.addInterceptor(verificarIdDonanteInterceptor)
        .addPathPatterns("/personaDonante/**");
  }
}
