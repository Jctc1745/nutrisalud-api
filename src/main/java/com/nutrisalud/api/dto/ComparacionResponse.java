package com.nutrisalud.api.dto;

import java.util.List;
import com.nutrisalud.api.enums.TipoEvaluacion;

public record ComparacionResponse(String empresa, TipoEvaluacion tipo,
                                  int totalTrabajadores, List<ComparacionItem> items) {
}