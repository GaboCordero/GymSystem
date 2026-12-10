package com.gymsystem.gymsystem.service;

import java.text.Normalizer;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TextoIdioma {

    private final MessageSource messageSource;

    public String traducir(String texto) {
        if (texto == null) {
            return "";
        }
        Locale idioma = LocaleContextHolder.getLocale();
        String original = texto.strip();
        String clave = "texto." + Normalizer.normalize(original, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", ".")
                .replaceAll("^\\.|\\.$", "");
        if (original.contains("₡")) {
            clave += ".colones";
        } else if (original.contains("$")) {
            clave += ".dolares";
        }
        if (original.endsWith("*")) {
            clave += ".obligatorio";
        } else if (original.endsWith(":")) {
            clave += ".etiqueta";
        }
        if (original.length() > 1 && original.equals(original.toUpperCase(Locale.ROOT))
                && !original.equals(original.toLowerCase(Locale.ROOT))) {
            clave += ".codigo";
        }
        String traduccion = messageSource.getMessage(clave, null, null, idioma);
        if (traduccion != null) {
            return traduccion;
        }
        if ("en".equals(idioma.getLanguage())) {
            String[][] patrones = {
                {"^Membresía vencida de (.+)$", "Expired membership for $1"},
                {"^Membresía por vencer \\((\\d+) días\\) de (.+)$", "Membership expiring in $1 days for $2"},
                {"^Plan nutricional vencido de (.+)$", "Expired nutrition plan for $1"},
                {"^Plan nutricional por vencer \\((\\d+) días\\) de (.+)$", "Nutrition plan expiring in $1 days for $2"},
                {"^Saldo pendiente de ₡(.+) en plan nutricional de (.+)$", "Outstanding balance of ₡$1 for nutrition plan of $2"},
                {"^Saldo pendiente de ₡(.+) en membresía de (.+)$", "Outstanding balance of ₡$1 for membership of $2"},
                {"^(.+) - Saldo: ₡(.+)$", "$1 - Balance: ₡$2"}
            };
            for (String[] patron : patrones) {
                if (texto.matches(patron[0])) {
                    return texto.replaceFirst(patron[0], patron[1]);
                }
            }
            if (texto.startsWith("Posee un saldo pendiente, ya pagó: ")) {
                return texto.replace("Posee un saldo pendiente, ya pagó: ",
                        traducir("Posee un saldo pendiente, ya pagó:") + " ")
                        .replace(" de: ", " " + traducir("de:") + " ");
            }
            if (texto.startsWith("Su membresía vence el: ")) {
                return texto.replace("Su membresía vence el: ", traducir("Su membresía vence el:") + " ");
            }
            if (texto.startsWith("El monto supera el saldo pendiente de ₡")) {
                return texto.replace("El monto supera el saldo pendiente de ₡",
                        traducir("El monto supera el saldo pendiente de ₡"));
            }
            if (texto.startsWith("Producto no encontrado con ID: ")) {
                return texto.replace("Producto no encontrado con ID: ", traducir("Producto no encontrado con ID:") + " ");
            }
            if (texto.startsWith("Stock insuficiente para el producto: ")) {
                return texto.replace("Stock insuficiente para el producto: ", traducir("Stock insuficiente para el producto:") + " ")
                        .replace(" (Disponibles: ", " (" + traducir("Disponibles:") + " ");
            }
        }
        return texto;
    }
}
