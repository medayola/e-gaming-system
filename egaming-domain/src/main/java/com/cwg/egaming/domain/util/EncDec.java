package com.cwg.egaming.domain.util;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;
import org.jasypt.exceptions.EncryptionOperationNotPossibleException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * author: Josiah Adetayo
 * email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * date: July 22, 2016  18:39
 */

public enum EncDec {

    INSTANCE;

    StandardPBEStringEncryptor pbeStringEncryptor;

    private static final Logger LOGGER = LoggerFactory.getLogger(EncDec.class);

    private static final String password = "zK1idhqSmHYYw@ScyeKvFG0_ChjYp9fl";

    /**
     * Configure the StandardPBEStringEncryptor with
     * the password. The default settings will be used.
     */
    EncDec() {
        pbeStringEncryptor = new StandardPBEStringEncryptor();
        pbeStringEncryptor.setPassword(password);
        pbeStringEncryptor.setStringOutputType("hexadecimal");
        pbeStringEncryptor.initialize();
    }

    private String encrypt(String plainText) {
        String encryptedText = pbeStringEncryptor.encrypt(plainText);
        LOGGER.debug("Encrypted {} to {}", plainText, encryptedText);
        return encryptedText;
    }

    private String decrypt(String encryptedText) {
        try {
            String decryptedText = pbeStringEncryptor.decrypt(encryptedText);
            LOGGER.debug("Decrypted {} to {}", encryptedText, decryptedText);
            return decryptedText;
        } catch (EncryptionOperationNotPossibleException e) {
            //e.printStackTrace();
            LOGGER.error("EncryptionOperationNotPossibleException: " +
                    "The value might have been previously decrypted.");
            return "9100B9A36BE73CD216D994D320F4804FE3A90B82FC4E84A8";
        }
    }

    public String encryptAndEncode(String plainText) {
        return encrypt(plainText);
    }

    public String decodeAndDecrypt(String encryptedText) {
        return decrypt(encryptedText);
    }

//    public static void main(String[] args) {
////        System.out.printf("Encryption: "+EncDec.INSTANCE.encryptAndEncode("Josiah"));
//        System.out.printf("Decryption: "+EncDec.INSTANCE.decodeAndDecrypt("BE155D83BCF4C3CE175F122C26A2962A"));
//    }
}
