package ar.edu.utn.frba.dds.donaciones.main.dtos.donantes;

import java.util.List;

public record PaginaDonantesResponse(
    List<DonanteResponse> content,
    long totalElements,
    int totalPages,
    int pageNumber,
    int pageSize
) {}
