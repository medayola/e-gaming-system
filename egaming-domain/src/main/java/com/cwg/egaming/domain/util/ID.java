package com.cwg.egaming.domain.util;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigInteger;
import java.net.InetAddress;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

public class ID {

	private static final java.util.Random RANDOM1;
	private static final java.util.Random RANDOM2;
	private static final java.util.Random RANDOM3;
	private static final long globalProcessID;

	static Logger log = LoggerFactory.getLogger(ID.class);

//	public static void main(String[] args) {
//		String name = "Josiah";
//		System.out.println("Name: "+getHexString(name.getBytes()));
//	}

	static {
		long time = System.currentTimeMillis();
		long nanoTime = System.nanoTime();
		long freeMemory = Runtime.getRuntime().freeMemory();
		long addressHashCode;
		try {
			InetAddress inetAddress;
			inetAddress = InetAddress.getLocalHost();
			addressHashCode = inetAddress.getHostName().hashCode()
					^ inetAddress.getHostAddress().hashCode();
		} catch (Exception err) {
			log.warn("Unable to get local host information.", err);
			addressHashCode = ID.class.hashCode();
		}
		globalProcessID = time ^ nanoTime ^ freeMemory ^ addressHashCode;
		RANDOM1 = new java.util.Random(time);
		RANDOM2 = new java.util.Random(nanoTime);
		RANDOM3 = new java.util.Random(addressHashCode ^ freeMemory);
	}

	private ID() {
	}

	public static long generateLong() {
		return Math.abs(RANDOM1.nextLong() ^ RANDOM2.nextLong()	^ RANDOM3.nextLong());
	}

	public static int generateInt() {
		return (int) generateLong();
	}

	public static String generateUUIDString() {
		UUID uuid = UUID.randomUUID();
		String randomUUIDString = uuid.toString().replaceAll("-", "").toUpperCase();

		return randomUUIDString;
	}

	public static BigInteger generateBigInteger() {
		return BigInteger.valueOf(generateLong());
	}

	public static byte[] getMD5Bytes(String content) {
		try {
			MessageDigest digest = MessageDigest.getInstance("MD5");
			return digest.digest(content.getBytes("UTF-8"));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		} catch (java.io.UnsupportedEncodingException uee) {
			throw new IllegalStateException(uee);
		}
	}

	public static String getHexString(byte[] bytes) {
		// This method cannot change even if it's wrong.
		BigInteger bigInteger = BigInteger.ZERO;
		int shift = 0;
		for (int i = bytes.length; --i >= 0;) {
			BigInteger contrib = BigInteger.valueOf(bytes[i] & 0xFF);
			contrib = contrib.shiftLeft(shift);
			bigInteger = bigInteger.add(contrib);
			shift += 8;
		}
		return bigInteger.toString(16).toUpperCase();
	}

	/**
	 * Gets a process ID that is nearly guaranteed to be globally unique.
	 */
	public static long getGlobalProcessID() {
		return globalProcessID;
	}

	public static int random(int min, int max) {
		if (max <= min) {
			return min;
		}
		return Math.abs(RANDOM1.nextInt()) % (max - min) + min;
	}

}

