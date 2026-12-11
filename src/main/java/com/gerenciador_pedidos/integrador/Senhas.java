package com.gerenciador_pedidos.integrador;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Senhas {
    private static final int ITERACOES = 210_000;
    private Senhas() {}
    static String criar(String senha) {
        if (senha == null || senha.length() < 8 || senha.length() > 128)
            throw new IllegalArgumentException("A senha deve ter de 8 a 128 caracteres.");
        byte[] sal = new byte[16]; new SecureRandom().nextBytes(sal);
        return ITERACOES + ":" + Base64.getEncoder().encodeToString(sal) + ":" + Base64.getEncoder().encodeToString(derivar(senha, sal, ITERACOES));
    }
    static boolean conferir(String senha, String hash) {
        if (senha == null || senha.length() > 128) return false;
        try {
            String[] partes = hash.split(":");
            return MessageDigest.isEqual(Base64.getDecoder().decode(partes[2]),
                derivar(senha, Base64.getDecoder().decode(partes[1]), Integer.parseInt(partes[0])));
        } catch (RuntimeException ex) { return false; }
    }
    private static byte[] derivar(String senha, byte[] sal, int iteracoes) {
        PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), sal, iteracoes, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        catch (Exception ex) { throw new IllegalStateException("Não foi possível processar a senha.", ex); }
        finally { spec.clearPassword(); }
    }
}
