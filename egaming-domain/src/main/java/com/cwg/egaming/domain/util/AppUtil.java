package com.cwg.egaming.domain.util;


import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * @author: Josiah Adetayo
 * @email: j.adetayo@bcs.org.uk, josiah.adetayo@cwg-plc.com
 * @created: Jul 24, 2016 7:40 PM
 */
public enum AppUtil {

    INSTANCE;
    private static final Logger LOGGER = LoggerFactory.getLogger(AppUtil.class);

    AppUtil() {}

    public final String toUpperCase(String input) {
        return StringUtils.capitalize(input);
    }


    //http://dev-blog.xoom.com/2013/09/15/a-fast-time-based-uuid-generator/
    private static UUID getTimeUUID() {
        return UUID.fromString(new com.eaio.uuid.UUID().toString());
    }

    public final boolean isNullOrEmpty(String arg) {
        return (arg == null) || ("".equals(arg)) || (arg.length() == 0);
    }

    public final boolean stringIsNullOrEmpty(String arg) {
        return (arg == null) || ("".equals(arg)) || (arg.length() == 0);
    }

    public final String generateUUIDTransactionNumber() {
        //generate random UUIDs
        return getTimeUUID().toString();
    }

    public int generateRandomNumber(int upperLimit, int lowerLimit) {

        Random rn = new Random();
        return generateRandomInteger(lowerLimit, upperLimit, rn);

    }


    /**
     * generates a random integer within a specified range
     *
     * @param aStart
     * @param aEnd
     * @param aRandom
     * @return
     */

    public int generateRandomInteger(int aStart, int aEnd, Random aRandom) {
        if (aStart > aEnd) {
            throw new IllegalArgumentException("Start cannot exceed End.");
        }
        //get the range, casting to long to avoid overflow problems
        long range = (long) aEnd - (long) aStart + 1;
        // compute a fraction of the range, 0 <= frac < range
        long fraction = (long) (range * aRandom.nextDouble());
        int randomNumber = (int) (fraction + aStart);
        return randomNumber;
    }


    public final String generatePassword(int num) {

        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()[]-+}{:?<>~";

        Random r = new Random();
        String generatedString = "";

        for (int i = 0; i < num; i++) {
            char character = (characters).charAt(r.nextInt(83));
            generatedString += character;
        }

        return generatedString;
    }

    public String generateCheckSum(String toHash) throws RuntimeException {
        try {
            return String.format("%032x", // produces lower case 32 char wide hexa left-padded with 0
                    new BigInteger(1, // handles large POSITIVE numbers
                            MessageDigest.getInstance("SHA1").digest(toHash.getBytes())));
        } catch (NoSuchAlgorithmException e) {
            // do whatever seems relevant
        }
        return null;
    }

    //("EEE MMM dd hh:mm:ss a zzz yyyy") Fri Jul 22 09:11:12 PM WAT 2016
    public final String formatDate(Date date) {
        DateFormat formatter = new SimpleDateFormat
                ("EEE MMM dd hh:mm:ss a zzz yyyy");
        // Return the formatted date
        return formatter.format(date);
    }


    public String generateCheckSumWithMD5(String toHash) throws RuntimeException {
        try {
            return String.format("%032x", // produces lower case 32 char wide hexa left-padded with 0
                    new BigInteger(1, // handles large POSITIVE numbers
                            MessageDigest.getInstance("MD5").digest(toHash.getBytes())));
        } catch (NoSuchAlgorithmException e) {
            // do whatever seems relevant
        }
        return null;
    }

    static byte[] concatenateByteArrays(List<byte[]> blocks) {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        for (byte[] b : blocks) {
            os.write(b, 0, b.length);
        }
        return os.toByteArray();
    }

    public static <T> Predicate<T> distinctByKey(Function<? super T, Object> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

}
