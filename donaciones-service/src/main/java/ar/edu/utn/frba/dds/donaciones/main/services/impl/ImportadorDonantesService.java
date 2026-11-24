package ar.edu.utn.frba.dds.donaciones.main.services.impl;

import ar.edu.utn.frba.dds.donaciones.main.dtos.DonanteCsv.RegistroDonanteDto;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.DonanteResponse;
import ar.edu.utn.frba.dds.donaciones.main.dtos.donantes.MedioDeContactoDTO;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.AuthClient;
import ar.edu.utn.frba.dds.donaciones.main.infrastructure.IncentivosClient;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.MedioDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.contactos.TipoDeContacto;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Donante;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Humana;
import ar.edu.utn.frba.dds.donaciones.main.modelsEntities.donantes.Juridica;
import ar.edu.utn.frba.dds.donaciones.main.repositories.DonanteRepository;
import ar.edu.utn.frba.dds.donaciones.main.services.LectorDonantes;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Service
public class ImportadorDonantesService {

  private final LectorDonantes lectorDonantes;
  private DonanteRepository donanteRepository;
  private AuthClient authClient;
  private IncentivosClient incentivosClient;

  @PersistenceContext
  private EntityManager entityManager;

  private static final int BATCH_SIZE = 1000;

  // Constructor para tests unitarios
  public ImportadorDonantesService(LectorDonantes lectorDonantes) {
    this.lectorDonantes = lectorDonantes;
  }

  // Constructor completo para inyección de dependencias en Spring Boot
  @Autowired
  public ImportadorDonantesService(
      LectorDonantes lectorDonantes,
      DonanteRepository donanteRepository,
      AuthClient authClient,
      IncentivosClient incentivosClient) {
    this.lectorDonantes = lectorDonantes;
    this.donanteRepository = donanteRepository;
    this.authClient = authClient;
    this.incentivosClient = incentivosClient;
  }

  public void setEntityManager(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  public List<Donante> importar(MultipartFile file) {
    String nombreArchivo = file != null ? file.getOriginalFilename() : "desconocido";
    log.debug("[Flujo 1] Iniciando lectura y mapeo a entidades de dominio para el archivo '{}'.", nombreArchivo);
    try {
      // Obtenemos el flujo de datos del archivo y se lo pasamos al lector de donantes
      List<RegistroDonanteDto> registros = lectorDonantes.leerDonantes(file.getInputStream());

      List<Donante> donantes = new ArrayList<>();
      int cantidadHumanas = 0;
      int cantidadJuridicas = 0;
      int sinContactos = 0;
      for (RegistroDonanteDto dto : registros) {
        Donante donante = mapearDonante(dto);
        if (donante instanceof Humana) {
          cantidadHumanas++;
        } else if (donante instanceof Juridica) {
          cantidadJuridicas++;
        }
        if (donante.getContactos() == null || donante.getContactos().isEmpty()) {
          sinContactos++;
        }
        donantes.add(donante);
      }
      log.info("[Flujo 1] Mapeo de CSV '{}' finalizado: total={}, personasHumanas={}, personasJuridicas={}, sinMediosDeContacto={}.",
          nombreArchivo, donantes.size(), cantidadHumanas, cantidadJuridicas, sinContactos);
      if (sinContactos > 0) {
        log.warn("[Flujo 1] Se detectaron {} donantes sin email ni teléfono en el archivo '{}'.", sinContactos, nombreArchivo);
      }
      return donantes;
    } catch (java.io.IOException e) {
      log.error("[Flujo 1] Error de E/S al abrir o leer el archivo CSV '{}': {}", nombreArchivo, e.getMessage(), e);
      throw new ar.edu.utn.frba.dds.donaciones.main.exceptions.ImportacionException(
          "Error al leer el archivo CSV de donantes", e);
    }
  }

  @Transactional
  public List<DonanteResponse> importarYPersistir(MultipartFile file) {
    long inicioMs = System.currentTimeMillis();
    String nombreArchivo = file != null ? file.getOriginalFilename() : "desconocido";
    long tamanoBytes = file != null ? file.getSize() : 0L;
    log.info("[Flujo 1] Iniciando migración masiva de Donantes desde archivo CSV '{}' ({} bytes)...",
        nombreArchivo, tamanoBytes);

    List<Donante> donantes = importar(file);
    List<DonanteResponse> responses = new ArrayList<>();
    if (donantes.isEmpty()) {
      log.warn("[Flujo 1] El archivo CSV '{}' no contiene donantes para persistir. Migración finalizada con 0 registros.", nombreArchivo);
      return responses;
    }

    int totalDonantes = donantes.size();
    int totalLotes = (int) Math.ceil((double) totalDonantes / BATCH_SIZE);
    int totalConAuth = 0;
    int donantesProcesados = 0;
    log.debug("[Flujo 1] Preparando persistencia por lotes: totalDonantes={}, batchSize={}, totalLotes={}.",
        totalDonantes, BATCH_SIZE, totalLotes);

    for (int i = 0; i < donantes.size(); i += BATCH_SIZE) {
      int numeroLote = (i / BATCH_SIZE) + 1;
      int finLote = Math.min(i + BATCH_SIZE, donantes.size());
      List<Donante> lote = donantes.subList(i, finLote);

      log.debug("[Flujo 1] Procesando lote {}/{} (índices {} a {}, tamaño={}).",
          numeroLote, totalLotes, i + 1, finLote, lote.size());

      try {
        int vinculadosEnLote = registrarUsuariosAuthPorLote(lote, numeroLote, totalLotes);
        totalConAuth += vinculadosEnLote;

        if (this.donanteRepository != null) {
          this.donanteRepository.saveAll(lote);
        } else {
          log.warn("[Flujo 1] DonanteRepository es nulo; no se persistió el lote {}/{} en base de datos.",
              numeroLote, totalLotes);
        }

        if (this.entityManager != null) {
          this.entityManager.flush();
          this.entityManager.clear();
          log.debug("[Flujo 1] Flush y clear de EntityManager ejecutados para lote {}/{}.", numeroLote, totalLotes);
        }

        for (Donante donante : lote) {
          responses.add(mapearResponse(donante));
          donantesProcesados++;
          if (donantesProcesados % 1000 == 0) {
            log.info("[Flujo 1] Migración masiva en progreso: {} donantes procesados e insertados ({}/{}).",
                donantesProcesados, donantesProcesados, totalDonantes);
          }
        }
      } catch (Exception e) {
        log.error("[Flujo 1] Error crítico al procesar/persistir lote {}/{} (registros {} a {}): {}",
            numeroLote, totalLotes, i + 1, finLote, e.getMessage(), e);
        throw e;
      }
    }

    long tiempoMs = System.currentTimeMillis() - inicioMs;
    log.info("[Flujo 1] Migración masiva finalizada con éxito. Total: {} donantes en {} ms (lotes={}, usuariosAuthVinculados={}/{}).",
        responses.size(), tiempoMs, totalLotes, totalConAuth, totalDonantes);
    if (totalConAuth < totalDonantes) {
      log.warn("[Flujo 1] Migración finalizada con vinculación parcial de credenciales: {} donantes quedaron sin idUsuarioAuth.",
          totalDonantes - totalConAuth);
    }
    return responses;
  }

  private int registrarUsuariosAuthPorLote(List<Donante> lote, int numeroLote, int totalLotes) {
    if (lote.isEmpty()) {
      return 0;
    }
    if (this.authClient == null) {
      log.warn("[Flujo 1] AuthClient no disponible; se omite la creación de credenciales para lote {}/{} ({} donantes).",
          numeroLote, totalLotes, lote.size());
      return 0;
    }

    List<Map<String, String>> usuariosBatch = new ArrayList<>(lote.size());
    for (Donante donante : lote) {
      String doc = obtenerDocumento(donante);
      String nombreCompleto = obtenerNombre(donante);
      String username = !doc.isBlank()
          ? "donante_" + doc
          : "donante_" + normalizarTexto(nombreCompleto);
      // Contraseña unificada para carga masiva (aprovecha cache BCrypt precalculado)
      String password = "Donante.1234";

      usuariosBatch.add(Map.of(
          "username", username,
          "password", password,
          "nombre", nombreCompleto,
          "rol", "DONANTE"
      ));
    }

    log.debug("[Flujo 1] Solicitando registro batch de {} usuarios en autenticacion-service (lote {}/{}).",
        usuariosBatch.size(), numeroLote, totalLotes);
    Map<String, Long> idsPorUsername = this.authClient.registrarUsuariosBatch(usuariosBatch);

    int vinculados = 0;
    for (int i = 0; i < lote.size(); i++) {
      String username = usuariosBatch.get(i).get("username");
      Long idAuth = idsPorUsername.get(username);
      if (idAuth != null) {
        lote.get(i).setIdUsuarioAuth(idAuth);
        vinculados++;
      }
    }

    if (vinculados < lote.size()) {
      log.warn("[Flujo 1] Lote {}/{}: vinculación parcial con autenticacion-service ({}/{} donantes con idUsuarioAuth).",
          numeroLote, totalLotes, vinculados, lote.size());
    } else {
      log.debug("[Flujo 1] Lote {}/{}: {} usuarios vinculados correctamente con autenticacion-service.",
          numeroLote, totalLotes, vinculados);
    }
    return vinculados;
  }

  private String obtenerDocumento(Donante donante) {
    if (donante instanceof Humana h && h.getNumeroDeDocumento() != null) {
      return h.getNumeroDeDocumento().replaceAll("[^a-zA-Z0-9]", "");
    }
    if (donante instanceof Juridica j && j.getNroCuit() != null) {
      return j.getNroCuit().replaceAll("[^a-zA-Z0-9]", "");
    }
    return "";
  }

  private DonanteResponse mapearResponse(Donante donante) {
    String nombre = obtenerNombre(donante);
    String tipo = donante instanceof Humana ? "HUMANA" : (donante instanceof Juridica ? "JURIDICA" : "DESCONOCIDO");

    return new DonanteResponse(
        donante.getId(),
        nombre,
        donante.getContactos() == null ? List.of() : donante.getContactos().stream()
            .map(c -> new MedioDeContactoDTO(c.getTipoDeContacto(), c.getValorDelContacto()))
            .toList(),
        tipo,
        donante.getEstaActivo()
    );
  }

  private String obtenerNombre(Donante donante) {
    if (donante instanceof Humana h) {
      return ((h.getNombre() != null ? h.getNombre() : "") + " " + (h.getApellido() != null ? h.getApellido() : "")).trim();
    } else if (donante instanceof Juridica j) {
      return j.getRazonSocial() != null ? j.getRazonSocial() : "Empresa";
    }
    return "Donante";
  }

  private String normalizarTexto(String texto) {
    if (texto == null || texto.isBlank()) return "user" + System.currentTimeMillis();
    return Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replaceAll("\\p{M}", "")
        .toLowerCase()
        .replaceAll("[^a-z0-9]", "");
  }

  private Donante mapearDonante(RegistroDonanteDto dto) {

    Donante donante;
    if (dto.getTipoPersona() != null && dto.getTipoPersona().equalsIgnoreCase("HUMANA")) {
      donante = crearHumana(dto);
    } else if (dto.getTipoPersona() != null && dto.getTipoPersona().equalsIgnoreCase("JURIDICA")) {
      donante = crearJuridica(dto);
    } else {
      log.error("[Flujo 1] Registro inválido en CSV: tipoPersona='{}' desconocido para documento='{}', nombre='{}'.",
          dto.getTipoPersona(), dto.getDocumento(), dto.getNombreORazonSocial());
      throw new IllegalArgumentException("Tipo de donante desconocido: " + dto.getClass());
    }

    donante.setEstaActivo(true);
    crearContactos(dto).forEach(donante::agregarContacto);

    return donante;
  }

  private Humana crearHumana(
      RegistroDonanteDto dto) {

    String[] datos = separarNombreApellido(
        dto.getNombreORazonSocial());

    Humana humana = new Humana();

    humana.setNombre(datos[0]);

    humana.setApellido(datos[1]);

    humana.setNumeroDeDocumento(dto.getDocumento());

    return humana;
  }

  private Juridica crearJuridica(
      RegistroDonanteDto dto) {

    Juridica juridica = new Juridica();

    juridica.setRazonSocial(
        dto.getNombreORazonSocial());

    juridica.setNroCuit(
        dto.getDocumento());

    return juridica;
  }

  private List<MedioDeContacto> crearContactos(
      RegistroDonanteDto dto) {

    List<MedioDeContacto> contactos = new ArrayList<>();

    if (dto.getEmail() != null &&
        !dto.getEmail().isBlank()) {

      MedioDeContacto email = new MedioDeContacto();

      email.setTipoDeContacto(
          TipoDeContacto.EMAIL);

      email.setValorDelContacto(
          dto.getEmail());

      email.setEsPreferido(true);

      contactos.add(email);
    }

    if (dto.getTelefono() != null &&
        !dto.getTelefono().isBlank()) {

      MedioDeContacto telefono = new MedioDeContacto();

      telefono.setTipoDeContacto(
          TipoDeContacto.SMS);

      telefono.setValorDelContacto(
          dto.getTelefono());

      telefono.setEsPreferido(false);

      contactos.add(telefono);
    }

    return contactos;
  }

  private String[] separarNombreApellido(
      String valor) {

    String[] partes = valor.trim()
        .split("\\s+", 2);

    if (partes.length < 2) {

      return new String[] {
          partes[0],
          ""
      };
    }

    return partes;
  }
}