package ar.edu.utn.frba.dds.front_end_app.dto.donante;

import java.util.List;

public record PaginaDonantesDto(
    List<DonanteDto> content,
    long totalElements,
    int totalPages,
    int pageNumber,
    int pageSize
) {}
