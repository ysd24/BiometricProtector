package io.github.ysd24.biometriccryptowrapper;

public class ConcealedData {

    byte[] encryptedText;

    byte[] srcVector;

    public ConcealedData(byte[] encryptedText, byte[] srcVector) {
        this.encryptedText = encryptedText;
        this.srcVector = srcVector;
    }

    public byte[] getEncryptedText() {
        return encryptedText;
    }

    public byte[] getSrcVector() {
        return srcVector;
    }
}
