package com.gerenciador_pedidos.integrador;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

final class Regras {
    private Regras() {}
    static String texto(String s, String campo, int max) {
        if (s == null || s.isBlank() || s.trim().length() > max)
            throw new IllegalArgumentException(campo + " obrigatório, até " + max + " caracteres.");
        return s.trim();
    }
    static String login(String s) {
        String login = texto(s, "Login", 60).toLowerCase(Locale.ROOT);
        if (!login.matches("[a-z0-9._-]{3,60}")) throw new IllegalArgumentException("Login: 3 a 60 letras, números, ponto, hífen ou sublinhado.");
        return login;
    }
    static String cpf(String value) {
        String cpf = texto(value, "CPF", 14).replace(".", "").replace("-", "");
        if (!cpf.matches("[0-9]{11}") || cpf.chars().distinct().count() == 1)
            throw new IllegalArgumentException("CPF inválido.");
        for (int n = 9; n <= 10; n++) {
            int soma = 0;
            for (int i = 0; i < n; i++) soma += (cpf.charAt(i) - '0') * (n + 1 - i);
            int digito = (soma * 10) % 11;
            if (digito == 10) digito = 0;
            if (digito != cpf.charAt(n) - '0') throw new IllegalArgumentException("CPF inválido.");
        }
        return cpf;
    }
    static BigDecimal dinheiro(BigDecimal valor, boolean positivo) {
        if (valor == null || (positivo && valor.signum() <= 0))
            throw new IllegalArgumentException("Valor deve ser maior que zero.");
        try {
            BigDecimal v = valor.setScale(2, RoundingMode.UNNECESSARY);
            if (v.precision() > 15) throw new IllegalArgumentException("Valor excede NUMERIC(15,2).");
            return v;
        } catch (ArithmeticException ex) { throw new IllegalArgumentException("Utilize até duas casas decimais."); }
    }
}
