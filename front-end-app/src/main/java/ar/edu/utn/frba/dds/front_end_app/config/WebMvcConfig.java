package ar.edu.utn.frba.dds.front_end_app.config;

import ar.edu.utn.frba.dds.front_end_app.interceptors.VerificarIdEntidadInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

  private final VerificarIdEntidadInterceptor verificarIdEntidadInterceptor;

  public WebMvcConfig(VerificarIdEntidadInterceptor verificarIdEntidadInterceptor) {
    this.verificarIdEntidadInterceptor = verificarIdEntidadInterceptor;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry){
    registry.addInterceptor(verificarIdEntidadInterceptor)
        .addPathPatterns("/entidadBeneficiaria/**");
  }
}
