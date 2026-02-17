package com.example.fednow.security;

import java.security.*;
import java.util.Base64;

public final class CryptoUtil {

    private CryptoUtil() {}

    public static KeyPair generateRsaKeyPair(int bits) throws NoSuchAlgorithmException {
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(bits);
        return gen.generateKeyPair();
    }

    public static String encodePublicKey(PublicKey key) {
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public static String encodePrivateKey(PrivateKey key) {
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }

    public static PublicKey decodePublicKey(String b64) throws GeneralSecurityException {
        byte[] bytes = Base64.getDecoder().decode(b64);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePublic(new java.security.spec.X509EncodedKeySpec(bytes));
    }

    public static PrivateKey decodePrivateKey(String b64) throws GeneralSecurityException {
        byte[] bytes = Base64.getDecoder().decode(b64);
        KeyFactory kf = KeyFactory.getInstance("RSA");
        return kf.generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(bytes));
    }

    public static String sign(PrivateKey privateKey, byte[] data) throws GeneralSecurityException {
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(privateKey);
        sig.update(data);
        return Base64.getEncoder().encodeToString(sig.sign());
    }

    public static boolean verify(PublicKey publicKey, byte[] data, String signatureB64) throws GeneralSecurityException {
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initVerify(publicKey);
        sig.update(data);
        byte[] sigBytes = Base64.getDecoder().decode(signatureB64);
        return sig.verify(sigBytes);
    }
}
