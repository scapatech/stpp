package com.scapatech.http.xml.soap;

import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

import org.apache.xml.security.keys.content.X509Data;
import org.apache.xml.security.signature.XMLSignature;
import org.apache.xml.security.transforms.Transforms;
import org.apache.xml.security.utils.Constants;
import org.apache.xml.security.utils.ElementProxy;
import org.apache.xml.security.utils.XMLUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

public final class XMLUtil
{
	/*public static final void main(String[] args)throws Throwable
	{
		System.out.println("START main()");

//		String key_store_file = args[0];
//		String key_store_type = args[1];
//		String key_store_password = args[2];
//		String private_key_alias = args[3];
//		String private_key_password = args[4];
//		String certificate_alias = args[5];
//		String xml_string = args[6];


String key_store_file = "C:/Working/Scapa3/com.scapatech.hyades.core/applications/com.scapatech.generic.http_1_1/certificates/doubleprotected.pk12";
String key_store_type = "PKCS12";
String key_store_password = "bananas";
String private_key_alias = "banana";
String private_key_password = "bananas";
String certificate_alias = "banana";
String xml_string = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
+"<soapenv:Envelope xmlns:soapenv=\""
  +"http://schemas.xmlsoap.org/soap/envelope/\" "
  +"xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" "
  +"xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
+"<soapenv:Body>"
  +"<ns1:getPrice soapenv:encodingStyle="
    +"\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:ns1=\"urn:quote\">"
   +"<symbol xsi:type=\"xsd:string\">IBM</symbol>"
  +"</ns1:getPrice>"
+"</soapenv:Body>"
+"<AppBodies><RegistrationRequest><Qwerty></Qwerty></RegistrationRequest></AppBodies>"
+"</soapenv:Envelope>";

		System.out.println(new StringBuffer().append("key_store_file[").append(key_store_file).append("]").toString());
		System.out.println(new StringBuffer().append("key_store_type[").append(key_store_type).append("]").toString());
		System.out.println(new StringBuffer().append("key_store_password[").append(key_store_password).append("]").toString());
		System.out.println(new StringBuffer().append("private_key_alias[").append(private_key_alias).append("]").toString());
		System.out.println(new StringBuffer().append("private_key_password[").append(private_key_password).append("]").toString());
		System.out.println(new StringBuffer().append("certificate_alias[").append(certificate_alias).append("]").toString());
		System.out.println(new StringBuffer().append("xml_string[").append(xml_string).append("]").toString());

		String signed_xml = getXMLSignature(key_store_file,
											key_store_type,
											key_store_password,
											private_key_alias,
											private_key_password,
											certificate_alias,
											xml_string);
		System.out.println(new StringBuffer().append("getXMLSignature() returned[").append(signed_xml).append("]").toString());

		System.out.println("START main()");
	}*/

	/*public static final void main(String[] args)throws Throwable
	{
		System.out.println("START main()");//$NON-NLS-1$

//		String key_store_file = args[0];
//		String key_store_type = args[1];
//		String key_store_password = args[2];
//		String private_key_alias = args[3];
//		String private_key_password = args[4];
//		String certificate_alias = args[5];
//		String xml_string = args[6];


String key_store_file = "C:/Working/Scapa3/com.scapatech.hyades.core/applications/com.scapatech.generic.http_1_1/certificates/doubleprotected.pk12";//$NON-NLS-1$
String key_store_type = "PKCS12";//$NON-NLS-1$
String key_store_password = "bananas";//$NON-NLS-1$
String private_key_alias = "banana";//$NON-NLS-1$
String private_key_password = "bananas";//$NON-NLS-1$
String certificate_alias = "banana";//$NON-NLS-1$
String xml_string = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
+"<soapenv:Envelope xmlns:soapenv=\""
  +"http://schemas.xmlsoap.org/soap/envelope/\" "
  +"xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" "
  +"xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
+"<soapenv:Body>"
  +"<ns1:getPrice soapenv:encodingStyle="
    +"\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:ns1=\"urn:quote\">"
   +"<symbol xsi:type=\"xsd:string\">IBM</symbol>"
  +"</ns1:getPrice>"
+"</soapenv:Body>"
+"<AppBodies><RegistrationRequest><Qwerty></Qwerty></RegistrationRequest></AppBodies>"
+"</soapenv:Envelope>";

String xml_string = "<PRSAcknowledge SchemaVersion=\"1.3\"><Code>10000</Code><Description>XML not well formed</Description><Details>String</Details></PRSAcknowledge>";//$NON-NLS-1$

		System.out.println(new StringBuffer().append("key_store_file[").append(key_store_file).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$
		System.out.println(new StringBuffer().append("key_store_type[").append(key_store_type).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$
		System.out.println(new StringBuffer().append("key_store_password[").append(key_store_password).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$
		System.out.println(new StringBuffer().append("private_key_alias[").append(private_key_alias).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$
		System.out.println(new StringBuffer().append("private_key_password[").append(private_key_password).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$
		System.out.println(new StringBuffer().append("certificate_alias[").append(certificate_alias).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$
		System.out.println(new StringBuffer().append("xml_string[").append(xml_string).append("]").toString());//$NON-NLS-1$ //$NON-NLS-2$

		String signed_xml = getXMLSignature(key_store_file,
											key_store_type,
											key_store_password,
											private_key_alias,
											private_key_password,
											certificate_alias,
											xml_string);
		//System.out.println(new StringBuffer().append("getXMLSignature() returned[").append(signed_xml).append("]").toString());

		//System.out.println("START main()");
	}*/

	public static final String getXMLSignature(String	key_store_file,
											   String	key_store_type,
											   String	key_store_password,
											   String	private_key_alias,
											   String	private_key_password,
											   String	certificate_alias,
											   String	xml_string)throws Throwable
	{
/*try{
System.out.println("getXMLSignature()");
key_store_file = "C:/Working/Scapa3/com.scapatech.hyades.core/applications/com.scapatech.generic.http_1_1/certificates/doubleprotected.pk12";
key_store_type = "PKCS12";
key_store_password = "bananas";
private_key_alias = "banana";
private_key_password = "bananas";
certificate_alias = "banana";
xml_string = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
+"<soapenv:Envelope xmlns:soapenv=\""
  +"http://schemas.xmlsoap.org/soap/envelope/\" "
  +"xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" "
  +"xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
+"<soapenv:Body>"
  +"<ns1:getPrice soapenv:encodingStyle="
    +"\"http://schemas.xmlsoap.org/soap/encoding/\" xmlns:ns1=\"urn:quote\">"
   +"<symbol xsi:type=\"xsd:string\">IBM</symbol>"
  +"</ns1:getPrice>"
+"</soapenv:Body>"
+"<AppBodies><RegistrationRequest><Qwerty></Qwerty></RegistrationRequest></AppBodies>"
+"</soapenv:Envelope>";*/


		org.apache.xml.security.Init.init();
		KeyStore ks = KeyStore.getInstance(key_store_type);
		FileInputStream fis = new FileInputStream(key_store_file);
		ks.load(fis, key_store_password.toCharArray());

//Enumeration aliases = ks.aliases();
//while(aliases.hasMoreElements())
//{
//	System.out.println("alias="+aliases.nextElement().toString());
//}

		PrivateKey privateKey = (PrivateKey) ks.getKey(private_key_alias, private_key_password.toCharArray());

		javax.xml.parsers.DocumentBuilderFactory dbf = javax.xml.parsers.DocumentBuilderFactory.newInstance();

//dbf.setNamespaceAware(true);
//dbf.setAttribute("http://xml.org/sax/features/namespaces", Boolean.TRUE);

		dbf.setCoalescing(true);
		dbf.setExpandEntityReferences(false);
		dbf.setIgnoringComments(false);
		dbf.setIgnoringElementContentWhitespace(true);
		dbf.setNamespaceAware(true);
		dbf.setValidating(false);

		javax.xml.parsers.DocumentBuilder db = dbf.newDocumentBuilder();
		db.setErrorHandler(new org.apache.xml.security.utils.IgnoreAllErrorHandler());
		org.w3c.dom.Document doc = db.parse(new InputSource(new StringReader(xml_string)));
		Element doc_ele = doc.getDocumentElement();

		ElementProxy.setDefaultPrefix(Constants.SignatureSpecNS, "");//$NON-NLS-1$
		XMLSignature sig = new XMLSignature(doc,"",XMLSignature.ALGO_ID_SIGNATURE_RSA);//$NON-NLS-1$
		Transforms transforms = new Transforms(doc);
		transforms.addTransform(Transforms.TRANSFORM_C14N_OMIT_COMMENTS);
		transforms.addTransform(Transforms.TRANSFORM_ENVELOPED_SIGNATURE);
		sig.addDocument("", transforms, org.apache.xml.security.utils.Constants.ALGO_ID_DIGEST_SHA1);//$NON-NLS-1$
		X509Certificate cert = (X509Certificate) ks.getCertificate(certificate_alias);

//if(cert == null)
//{
//	System.out.println("cert is null");
//}

//if(sig == null)
//{
//	System.out.println("sig is null");
//}

		Field f = ElementProxy.class.getDeclaredField("_doc");//$NON-NLS-1$
		f.setAccessible(true);
		Object obj = f.get(sig);
		X509Data x509_data = new X509Data((Document)obj);
//x509_data.getElement().setAttributeNS(Constants.SignatureSpecNS, "", "");


/***********************/
		x509_data.addIssuerSerial(cert.getIssuerDN().getName(), cert.getSerialNumber());
//x509_data.addIssuerSerial("C=GB, S=Scotland, L=Glasgow, O=Scottish Care Information (SCI), OU=SCI Prescriptions, CN=SCICA", cert.getSerialNumber());//$NON-NLS-1$
//Element x_is_ele = (Element)x509_data.getElement().getElementsByTagName("X509IssuerSerial").item(0);//$NON-NLS-1$
//Element x_sn_ele = (Element)x_is_ele.getElementsByTagName("X509SerialNumber").item(0);//$NON-NLS-1$
//x_sn_ele.replaceChild(doc.createTextNode("1B0D8358000300000A5F"), x_sn_ele.getFirstChild());//$NON-NLS-1$
/***********************/

		sig.getKeyInfo().add(x509_data);

//System.out.println("Starting to sign SOAP Request");

{
	Element signed_info_element = sig.getSignedInfo().getElement();
	NodeList list = signed_info_element.getChildNodes();

	//6, 4, 2, 0
	signed_info_element.removeChild(list.item(6));
	signed_info_element.removeChild(list.item(4));
	signed_info_element.removeChild(list.item(2));
	signed_info_element.removeChild(list.item(0));

	Element ref_element = (Element)signed_info_element.getElementsByTagName("Reference").item(0);//$NON-NLS-1$
	NodeList list_2 = ref_element.getChildNodes();

	//6, 4, 2, 0
	ref_element.removeChild(list_2.item(6));
	ref_element.removeChild(list_2.item(4));
	ref_element.removeChild(list_2.item(2));
	ref_element.removeChild(list_2.item(0));

	Element trans_element = (Element)ref_element.getElementsByTagName("Transforms").item(0);//$NON-NLS-1$
	NodeList list_3 = trans_element.getChildNodes();

	//4, 2, 0
	trans_element.removeChild(list_3.item(4));
	trans_element.removeChild(list_3.item(2));
	trans_element.removeChild(list_3.item(0));

	/*for(int a=0; a<list_3.getLength(); ++a)
	{
		Node node = list_3.item(a);

		if(node instanceof Text)
		{
			System.out.println("Text node at ["+a+"] value ["+node.getNodeValue()+"]");
		}
		else
		{
			System.out.println("Element node at ["+a+"]");
		}
	}*/
}

		sig.sign(privateKey);
		doc_ele.appendChild(sig.getElement());

{
	Element sig_value_ele = (Element)sig.getElement().getElementsByTagName("SignatureValue").item(0);//$NON-NLS-1$
	NodeList kids = sig_value_ele.getChildNodes();
	Node n = kids.item(0);
	String old_str = n.getNodeValue();
	StringBuffer new_str_buf = new StringBuffer();

	for(int a=0; a<old_str.length(); ++a)
	{
		if(old_str.charAt(a) != '\n')
		{
			new_str_buf.append(old_str.charAt(a));
		}
	}

	sig_value_ele.replaceChild(doc.createTextNode(new_str_buf.toString()), n);
}

//System.out.println("Finished signing");

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		BufferedOutputStream bos = new BufferedOutputStream(baos);
		XMLUtils.outputDOMc14nWithComments(doc, bos);
		bos.close();

//System.out.println("END");

		StringBuffer sb = new StringBuffer();
		//sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
		sb.append(baos.toString());

//System.out.println("111 XML ["+sb.toString()+"]");

		String encoded_str = encodeString(sb.toString());

//System.out.println(new StringBuffer().append("222 ENCODED XML[").append(encoded_str).append("]").toString());

/*try
{
	{
		org.apache.xml.security.signature.SignedInfo si = sig.getSignedInfo();
		Field f2 = org.apache.xml.security.signature.SignedInfo.class.getDeclaredField("_signatureAlgorithm");
		f2.setAccessible(true);
		Object obj2 = f2.get(si);
		Field f3 = org.apache.xml.security.algorithms.SignatureAlgorithm.class.getDeclaredField("_signatureAlgorithm");
		f3.setAccessible(true);
		Object obj3 = f3.get(obj2);
		System.out.println("obj3.getClass().getName() ["+obj3.getClass().getName()+"]");
	}
}
catch(Throwable thr)
{
	thr.printStackTrace();
}*/

		return (encoded_str);

/*}
catch(Throwable thr)
{
	thr.printStackTrace();
}
return ("XXXYYY");*/

	}

	private static final String encodeString(String str)throws Throwable
	{
		StringBuffer sb = new StringBuffer();
		char[] chars = str.toCharArray();
		//boolean ignore_it = false;

		for(int a=0; a<chars.length; ++a)
		{
			if(chars[a] == '<')
			{
				//ignore_it = false;
				sb.append("&lt;");//$NON-NLS-1$
			}
			else if(chars[a] == '>')
			{
				//ignore_it = true;
				sb.append("&gt;");//$NON-NLS-1$
			}
			/*else if(chars[a] == '\t')
			{
				if(!ignore_it)
				{
					sb.append(chars[a]);
				}
			}*/
			else if(chars[a] == '&')
			{
				sb.append("&amp;");//$NON-NLS-1$
			}
			/*else if(chars[a] == '\r')
			{
				if(!ignore_it)
				{
					sb.append(chars[a]);
				}
			}
			else if(chars[a] == '\n')
			{
				if(!ignore_it)
				{
					sb.append(chars[a]);
				}
			}*/
			else
			{
				sb.append(chars[a]);
			}
		}

		return (sb.toString());
	}
}