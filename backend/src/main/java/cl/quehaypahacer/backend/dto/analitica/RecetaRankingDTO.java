package cl.quehaypahacer.backend.dto.analitica;

public record RecetaRankingDTO(
        Long recetaId,
        String titulo,
        Long totalCocinadas,
        Double porcentaje
) {}
