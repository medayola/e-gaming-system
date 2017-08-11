package com.cwg.egaming.oauth.config;

import javax.net.ssl.ManagerFactoryParameters;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactorySpi;
import javax.net.ssl.X509TrustManager;
import java.security.*;
import java.security.cert.X509Certificate;

/**
 * @author: Clement Nosariemen Ojo
 * @email: clement.ojo@cwlgroup.com, clement.ojo@live.com
 * date:     April 28, 2016  2:30 PM
 * <p>
 * For the Good of all, don't modify this class (EXCEPT if you know what you are doing)
 * as it is used internally to run all https calls and bypasses all certificates,
 * trusts and other sorts. We have embedded this here to communicate
 * with External services via https seamlessly.
 */
/* This is only for testing purposes.  DO NOT USE FOR PRODUCTION !!!
 * It guarantees ssl handshake with unverified server with self created certificate
 * If you are trying to connect to Oauth server
 * that you started on your localhost operating on https
 * and using self-signed certificate you have to uncomment below annotations
 */
public final class XTrustProvider extends Provider {

	/**
	 *
	 */
	private static final long serialVersionUID = -934550113858580432L;
	private final static String NAME = "XTrustJSSE";
	private final static String INFO = "XTrust JSSE Provider (implements trust factory with truststore validation disabled)";
	private final static double VERSION = 1.0D;

	@SuppressWarnings({"unchecked", "rawtypes"})
	public XTrustProvider() {
		super(NAME, VERSION, INFO);

		AccessController.doPrivileged(new PrivilegedAction() {
			public Object run() {
				put("TrustManagerFactory."
								+ TrustManagerFactoryImpl.getAlgorithm(),
						TrustManagerFactoryImpl.class.getName());
				return null;
			}
		});
	}

	public static void install() {
		if (Security.getProvider(NAME) == null) {
			Security.insertProviderAt(new XTrustProvider(), 2);
			Security.setProperty("ssl.TrustManagerFactory.algorithm",
					TrustManagerFactoryImpl.getAlgorithm());
		}
	}

	public final static class TrustManagerFactoryImpl extends
			TrustManagerFactorySpi {

		public TrustManagerFactoryImpl() {
		}

		public static String getAlgorithm() {
			return "XTrust509";
		}

		protected void engineInit(KeyStore keystore) throws KeyStoreException {
		}

		protected void engineInit(ManagerFactoryParameters mgrparams)
				throws InvalidAlgorithmParameterException {
			throw new InvalidAlgorithmParameterException(XTrustProvider.NAME
					+ " does not use ManagerFactoryParameters");
		}

		protected TrustManager[] engineGetTrustManagers() {
			return new TrustManager[]{new X509TrustManager() {
				public X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				public void checkClientTrusted(X509Certificate[] certs,
				                               String authType) {
				}

				public void checkServerTrusted(X509Certificate[] certs,
				                               String authType) {
				}
			}};
		}
	}
}
