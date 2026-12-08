package ar.edu.utn.frba.dds.notificacion;

public class NotificacionTest {
/*
  private GestorNotificaciones gestor;
  private Destinatario destinatario;

  @BeforeEach
  public void setUp() {
    WhatsappCanal whatsappMock = mock(WhatsappCanal.class);
    when(whatsappMock.soporta(TipoDeContacto.WHATSAPP)).thenReturn(true);
    when(whatsappMock.enviar(any(), anyString())).thenReturn(true);

    List<Notificador> notificadores = Arrays.asList(
        new EmailCanal(),
        whatsappMock,
        new MensajeCanal()
    );
    gestor = new GestorNotificaciones(notificadores);

    List<MedioDeContacto> medios = new ArrayList<>();
    medios.add(new MedioDeContacto("juan@gmail.com", TipoDeContacto.EMAIL, true));
    medios.add(new MedioDeContacto("+541122334455", TipoDeContacto.WHATSAPP, true));
    medios.add(new MedioDeContacto("+541122334455", TipoDeContacto.SMS, false));

    destinatario = new Destinatario("Juan Perez", medios);
  }

  @Test
  public void testDespacharNotificacionAContactosPreferidos() {
    PlantillaCanal plantilla = new PlantillaCanal(
        "Aviso de Donación",
        "Hola Juan, gracias por tu donación.",
        "DonaTrack",
        null, null, null, null,
        LocalDateTime.now(),
        TipoDeContacto.EMAIL
    );

    Notificacion notificacion = new Notificacion(
        destinatario,
        "Hola Juan, gracias por tu donación.",
        plantilla,
        new ArrayList<>()
    );

    gestor.despachadorDeNotificaciones(notificacion, notificacion.getMensaje());

    // Se debería haber enviado por EMAIL y WHATSAPP (preferidos)
    Assertions.assertEquals(2, notificacion.getEstadoNotificaciones().size());
    Assertions.assertEquals(TipoDeEstado.ENVIADA, notificacion.obtenerUltimoEstado().getTipo());
  }
  */
}
