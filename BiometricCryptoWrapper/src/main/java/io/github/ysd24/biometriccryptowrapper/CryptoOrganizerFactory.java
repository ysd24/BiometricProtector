package io.github.ysd24.biometriccryptowrapper;

public class CryptoOrganizerFactory {

    public static CryptoOrganizer createCryptoOrganizer() {
        return new CryptoOrganizerImpl();
    }
}
