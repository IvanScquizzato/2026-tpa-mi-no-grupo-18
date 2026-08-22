package ar.edu.utn.frba.dds.incentivos.main.infrastructure.difusionInsignias;

import ar.edu.utn.frba.dds.incentivos.main.modelsEntities.difusion.MensajeDifusion;

public interface DifusionAdapter {
  public void difundir(MensajeDifusion mensaje) throws Exception;
}
