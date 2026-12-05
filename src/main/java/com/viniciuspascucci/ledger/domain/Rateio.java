package com.viniciuspascucci.ledger.domain;

import java.util.ArrayList;
import java.util.List;

public class Rateio {

    private Rateio() { }

    public static List<Long> dividir(long totalEmCentavos, int partes) {
        // 1. validar: partes precisa ser maior que zero → senão, IllegalArgumentException
        if (partes <= 0) {
            throw new IllegalArgumentException("Partes precisa ser maior que zero");
        }

        // 2. calcular a base (divisão inteira) e o resto
        long base = totalEmCentavos / partes;
        long resto = totalEmCentavos % partes;

        // 3. montar a lista: cada parte recebe a base, e as primeiras "resto" partes recebem +1
        List<Long> result = new ArrayList<>();
        for (int i = 0; i < partes; i++) {
            result.add(base + (i < resto ? 1 : 0));
        }
        // 4. devolver a lista
        return result;
    }
}
