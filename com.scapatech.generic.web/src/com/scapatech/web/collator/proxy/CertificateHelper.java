package com.scapatech.web.collator.proxy;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.InvalidKeyException;
import java.security.Key;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Security;
import java.security.SignatureException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateParsingException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bouncycastle.asn1.ASN1Encodable;
import org.bouncycastle.asn1.ASN1InputStream;
import org.bouncycastle.asn1.ASN1Sequence;
import org.bouncycastle.asn1.DERSequence;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.asn1.x500.style.RFC4519Style;
import org.bouncycastle.asn1.x509.AuthorityKeyIdentifier;
import org.bouncycastle.asn1.x509.BasicConstraints;
import org.bouncycastle.asn1.x509.Extension;
import org.bouncycastle.asn1.x509.GeneralName;
import org.bouncycastle.asn1.x509.SubjectKeyIdentifier;
import org.bouncycastle.asn1.x509.SubjectPublicKeyInfo;
import org.bouncycastle.cert.CertIOException;
import org.bouncycastle.cert.X509CertificateHolder;
import org.bouncycastle.cert.X509v3CertificateBuilder;
import org.bouncycastle.cert.bc.BcX509ExtensionUtils;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.ContentSigner;
import org.bouncycastle.operator.OperatorCreationException;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;

import com.scapatech.utils.logger.Logger;


public final class CertificateHelper
{
    public static final String PROVIDER_NAME = BouncyCastleProvider.PROVIDER_NAME;
	//we normally do not need this as it is loaded by jvm
    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    private static String KEYGEN_ALGORITHM = "RSA";
    private static final String SECURE_RANDOM_ALGORITHM = "SHA1PRNG";
    private static String SIGNATURE_ALGORITHM = "SHA256WithRSA"; //or "SHA256WithRSAEncryption" as it is the same
    //private static final int ROOT_KEYSIZE = 2048; //slower and browsers are not too fussy on this one
    private static int FAKE_KEYSIZE = 2048;
    private static final Date NOT_BEFORE = new Date(System.currentTimeMillis() - 86400000L * 365); // -1 year
    private static Date NOT_AFTER = new Date(System.currentTimeMillis() + 86400000L * 365 * 10);     // 10 years
    
    public CertificateHelper () {}
    
    public CertificateHelper(String keyAlg, String fakeKeySize, String signatureAlgorithm, String validity){
    	KEYGEN_ALGORITHM = keyAlg;
    	FAKE_KEYSIZE = Integer.valueOf(fakeKeySize);
    	SIGNATURE_ALGORITHM = signatureAlgorithm;
    	NOT_AFTER = new Date(System.currentTimeMillis() + 86400000L * Integer.valueOf(validity));
    }

    public KeyPair generateKeyPair()
            throws NoSuchAlgorithmException, NoSuchProviderException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(KEYGEN_ALGORITHM);
        SecureRandom secureRandom = SecureRandom.getInstance(SECURE_RANDOM_ALGORITHM);
        generator.initialize(FAKE_KEYSIZE, secureRandom);
        return generator.generateKeyPair();
    }

    private static SubjectKeyIdentifier createSubjectKeyIdentifier(Key key)
            throws IOException {
        ByteArrayInputStream bIn = new ByteArrayInputStream(key.getEncoded());
        ASN1InputStream is = null;
        try {
            is = new ASN1InputStream(bIn);
            ASN1Sequence seq = (ASN1Sequence) is.readObject();
            SubjectPublicKeyInfo info = SubjectPublicKeyInfo.getInstance(seq);
            return new BcX509ExtensionUtils().createSubjectKeyIdentifier(info);
        } finally {
        	try {
                if (is != null) {
                    is.close();
                }
            } catch (IOException ioe) {
                // ignore
            }
        }
    }
   
    private static AuthorityKeyIdentifier createAuthorityKeyIdentifier(Key key)
            throws IOException {
        ByteArrayInputStream bIn = new ByteArrayInputStream(key.getEncoded());
        ASN1InputStream is = null;
        try {
            is = new ASN1InputStream(bIn);
            ASN1Sequence seq = (ASN1Sequence) is.readObject();
            SubjectPublicKeyInfo info = SubjectPublicKeyInfo.getInstance(seq);
            return new BcX509ExtensionUtils().createAuthorityKeyIdentifier(info);
        } finally {
        	try {
                if (is != null) {
                    is.close();
                }
            } catch (IOException ioe) {
                // ignore
            }
        }
    }
    
    // get RFC4519 name (bouncycastle) not RFC2253 X500 name (SUN) as this is in reverse order
    public X500Name getBCSubject(X509Certificate cert){
    	String sunSubject = cert.getSubjectX500Principal().getName();
    	X500Name subject = new X500Name(RFC4519Style.INSTANCE, sunSubject);
    	return subject;
    }
    
    public X500Name getBCIssuer(X509Certificate cert){
    	String sunIssuer = cert.getIssuerX500Principal().getName();
    	X500Name issuer = new X500Name(RFC4519Style.INSTANCE, sunIssuer);
    	return issuer;
    }
    
    // get RFC4519 name (bouncycastle) from RFC2253 X500 name (SUN) 
    private X500Name getBCName(String sunName){
    	X500Name subject = new X500Name(RFC4519Style.INSTANCE, sunName);
    	return subject;
    }
    
    // using real server_cert and our own root caCert and corresponding caPrivKey
    public X509Certificate createFakeServerCertificate(
    		KeyPair keyPair,
    		X509Certificate server_cert,
    		X509Certificate caCert,
    		PrivateKey caPrivKey,
    		Logger logger)
            throws NoSuchAlgorithmException, NoSuchProviderException,
            IOException, OperatorCreationException, CertificateException,
            InvalidKeyException, SignatureException, KeyStoreException {

    	//X500Name subject = new JcaX509CertificateHolder(server_cert.getSubject();
    	X500Name subject = new X509CertificateHolder(server_cert.getEncoded()).getSubject();
        //get Alternative names from server certificate
    	Collection<List<?>> altNamesCollection = null;
		try {
			altNamesCollection = server_cert.getSubjectAlternativeNames();
		} catch (CertificateParsingException e1) {
			logger.warning("CertificateHelper:createFakeServerCertificate", "Could not access Alternative names in " + subject , e1);
			return null;
		}
		return createServerCertificate(keyPair, subject, altNamesCollection, caCert, caPrivKey, logger);
    }
    
    public X509Certificate createServerCertificate(
    		KeyPair keyPair, 
    		String subject,
    		Collection<List<?>> altNamesCollection,
            Certificate caCert, 
            PrivateKey caPrivKey,
            Logger logger)
            throws NoSuchAlgorithmException, NoSuchProviderException,
            IOException, OperatorCreationException, CertificateException,
            InvalidKeyException, SignatureException, KeyStoreException {
    	
    	return createServerCertificate(keyPair,getBCName(subject), altNamesCollection, caCert, caPrivKey, logger);
    }
    
	/**
	 *	Create a new signed server certificate.
	 *
	 *	@param subject				This must be in bouncycastle format NOT getSubjectX500Principal().getName()
	 *	as that will come back in reversed order
	 */
    private X509Certificate createServerCertificate(
    		KeyPair keyPair, 
    		X500Name subject,
    		Collection<List<?>> altNamesCollection,
            Certificate caCert, 
            PrivateKey caPrivKey,
            Logger logger)
            throws NoSuchAlgorithmException, NoSuchProviderException,
            IOException, OperatorCreationException, CertificateException,
            InvalidKeyException, SignatureException, KeyStoreException {

    	X500Name issuer = new X509CertificateHolder(caCert.getEncoded()).getSubject();
        
    	BigInteger serial = BigInteger.valueOf(initRandomSerial());

        X509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(
                issuer, serial, NOT_BEFORE, NOT_AFTER, subject,
                (PublicKey)keyPair.getPublic());
        
        builder.addExtension(Extension.subjectKeyIdentifier, false,
                createSubjectKeyIdentifier((PublicKey)keyPair.getPublic()));
        
        builder.addExtension(Extension.authorityKeyIdentifier, false,
                createAuthorityKeyIdentifier((PublicKey)caCert.getPublicKey()));
        
        builder.addExtension(Extension.basicConstraints, false,
                new BasicConstraints(false));
        //alternative names
        if (altNamesCollection != null && !altNamesCollection.isEmpty())
	        {
		        SubjectAlternativeNameHolder AltNames = new SubjectAlternativeNameHolder();
		        AltNames.addAll(altNamesCollection);
		        AltNames.fillInto(builder);
	        }
        //sign certificate
        X509Certificate cert = signCertificate(builder, caPrivKey);
        //check if all went ok here
        //cert.checkValidity(new Date());
        try {
        	cert.verify(caCert.getPublicKey());
        }
        catch(Throwable thr){
            	logger.error("CertificateHelper:createServerCertificate", "Server certificate created is not valid " + subject , thr);
            	cert = null;
        }

        return cert;
    }

    private static X509Certificate signCertificate(
            X509v3CertificateBuilder certificateBuilder,
            PrivateKey signedWithPrivateKey) throws OperatorCreationException,
            CertificateException {
    	String signatureAlg = SIGNATURE_ALGORITHM;
    	
        ContentSigner signer = new JcaContentSignerBuilder(signatureAlg).setProvider(PROVIDER_NAME).build(signedWithPrivateKey);
        return new JcaX509CertificateConverter().setProvider(PROVIDER_NAME).getCertificate(certificateBuilder.build(signer));
    }

    public static long initRandomSerial() {
        final Random rnd = new Random();
        rnd.setSeed(System.currentTimeMillis());
        // prevent browser certificate caches, cause of doubled serial numbers
        // using 48bit random number
        long rsl = ((long) rnd.nextInt()) << 32 | (rnd.nextInt() & 0xFFFFFFFFL);
        // let reserve of 16 bit for increasing, serials have to be positive
        rsl = rsl & 0x0000FFFFFFFFFFFFL;
        return rsl;
    }
    
	/**
	 *	Inner class used to create Subject Alternative Names list. 
	 *  This list is added to a certificate being created
	 */
    private final class SubjectAlternativeNameHolder {

        private final Pattern TAGS_PATTERN = Pattern.compile("["+ GeneralName.iPAddress + GeneralName.dNSName + "]");

        private final List<ASN1Encodable> sanList = new ArrayList<ASN1Encodable>();

        public void addIpAddress(String ipAddress) {
        	sanList.add(new GeneralName(GeneralName.iPAddress, ipAddress));
        }

        public void addDomainName(String subjectAlternativeName) {
        	sanList.add(new GeneralName(GeneralName.dNSName, subjectAlternativeName));
        }

        public void fillInto(X509v3CertificateBuilder certGen)
                throws CertIOException {
            if (!sanList.isEmpty()) {
                ASN1Encodable[] encodables = sanList.toArray(new ASN1Encodable[sanList.size()]);
                certGen.addExtension(Extension.subjectAlternativeName, false, new DERSequence(encodables));
            }
        }

        public void addAll(Collection<List<?>> subjectAlternativeNames) {
            if (subjectAlternativeNames != null) {
                for (List<?> each : subjectAlternativeNames) {
                	sanList.add(parseGeneralName(each));
                }
            }
        }

        private ASN1Encodable parseGeneralName(List<?> nameEntry) {
            if (nameEntry == null || nameEntry.size() != 2) {
                throw new IllegalArgumentException(nameEntry != null ? String.valueOf(nameEntry) : "nameEntry is null");
            }
            String tag = String.valueOf(nameEntry.get(0));
            Matcher m = TAGS_PATTERN.matcher(tag);
            if (m.matches()) {
                return new GeneralName(Integer.valueOf(tag), String.valueOf(nameEntry.get(1)));
            }
            throw new IllegalArgumentException(String.valueOf(nameEntry));
        }
    }  
}
