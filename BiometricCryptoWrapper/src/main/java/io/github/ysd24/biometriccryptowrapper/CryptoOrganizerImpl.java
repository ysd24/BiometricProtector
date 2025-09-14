package io.github.ysd24.biometriccryptowrapper;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidAlgorithmParameterException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.security.spec.AlgorithmParameterSpec;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

class CryptoOrganizerImpl implements CryptoOrganizer {

    static int KEY_SIZE = 256;
    static String ENCRYPTION_BLOCK_MODE = KeyProperties.BLOCK_MODE_GCM;
    static String ENCRYPTION_PADDING = KeyProperties.ENCRYPTION_PADDING_NONE;
    static String ENCRYPTION_ALGORITHM = KeyProperties.KEY_ALGORITHM_AES;
    String ANDROID_KEYSTORE = "AndroidKeyStore";

    @Override
    public Cipher configuredCipherEncryption(String secretKeyTag) throws Exception {
        String transformation = ENCRYPTION_ALGORITHM+"/"+ENCRYPTION_BLOCK_MODE+"/"+ENCRYPTION_PADDING;
        Cipher cipher = Cipher.getInstance(transformation);
        cipher.init(Cipher.ENCRYPT_MODE, fetchSecretKey(secretKeyTag));
        return cipher;
    }

    @Override
    public Cipher configuredCipherDecryption(String secretKeyTag, byte[] vector) throws Exception {
        String transformation = ENCRYPTION_ALGORITHM+"/"+ENCRYPTION_BLOCK_MODE+"/"+ENCRYPTION_PADDING;
        Cipher cipher = Cipher.getInstance(transformation);
        cipher.init(Cipher.DECRYPT_MODE, fetchSecretKey(secretKeyTag), new GCMParameterSpec(128, vector));
        return cipher;
    }

    @Override
    public ConcealedData doEncrypt(String originText, Cipher cipher) throws Exception {
        return new ConcealedData(cipher.doFinal(originText.getBytes(StandardCharsets.UTF_8)), cipher.getIV());
    }

    @Override
    public String doDecrypt(byte[] encryptedText, Cipher cipher) throws Exception{
        return new String(cipher.doFinal(encryptedText), StandardCharsets.UTF_8);
    }

    SecretKey fetchSecretKey(String alias)
            throws KeyStoreException, CertificateException, IOException, NoSuchAlgorithmException,
            UnrecoverableKeyException, NoSuchProviderException, InvalidAlgorithmParameterException {

        SecretKey secretKey = null;
        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);
        secretKey = (SecretKey) keyStore.getKey(alias, null);
        if (secretKey != null) return secretKey;

        AlgorithmParameterSpec spec = getParameterSpec(alias);

        String ENCRYPTION_ALGORITHM = KeyProperties.KEY_ALGORITHM_AES;
        KeyGenerator keyGenerator = KeyGenerator.getInstance(ENCRYPTION_ALGORITHM, ANDROID_KEYSTORE);
        keyGenerator.init(spec);
        return keyGenerator.generateKey();
    }

    @NonNull
    private static AlgorithmParameterSpec getParameterSpec(String alias) {

        return new KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(KEY_SIZE)
                .setBlockModes(ENCRYPTION_BLOCK_MODE)
                .setEncryptionPaddings(ENCRYPTION_PADDING)
                .setUserAuthenticationRequired(true)
                .build();
    }
}
