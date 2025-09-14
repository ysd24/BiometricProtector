package io.github.ysd24.biometriccryptowrapper;

import javax.crypto.Cipher;

import io.github.ysd24.biometriccryptowrapper.ConcealedData;

public interface CryptoOrganizer {

    Cipher configuredCipherEncryption(String secretKeyTag) throws Exception;
    Cipher configuredCipherDecryption(String secretKeyTag, byte[] srcVector) throws Exception;
    ConcealedData doEncrypt(String originText, Cipher cipher) throws Exception;
    String doDecrypt(byte[] encryptedText, Cipher cipher) throws Exception;
}
