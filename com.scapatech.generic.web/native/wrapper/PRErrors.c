#include "PRErrors.h"

void displayPRError(SE_HANDLE*		handle, 
					char*			function)
{
	int		errorIndex;
	char	message[1024];

	PRErrorCode  errorNumber = PR_GetError();
	errorIndex = getError(errorNumber);

	sprintf(message, 
			"displayPRError(): Error (%d) in function [%s]: [%s].\n",
			errorTable[errorIndex].errNum, 
			function, 
			errorTable[errorIndex].errString);

	printf(message);
	
	SE_Printf(handle, message);
}

char *getPRErrorMessage(int prerr)
{
	int errorIndex = getError(prerr);
	
	if (errorIndex >= 0)
		return errorTable[errorIndex].errString;
	else
		return NULL;
}


void displayErrors()
{
	int i;

	for(i=0; i<firstNull; i++)
	{
		printf("Error [%d]\t[%s].\n", 
			   errorTable[i].errNum, 
			   errorTable[i].errString);
	}
}

void	addError( PRErrorCode errNum, 
				  char * errString )
{
	char * errorString;

  	//
	// Check that there is space to create this.  There always should be
	// 
	if ( firstNull == NUMBER_OF_ERRORS )
	{
		printf( "Error, cannot add any more errors into the error information table\n" );
		return;
	}

	errorString = (char *) malloc( strlen( errString ) + 1 );
	if ( errorString == NULL )
	{
		printf( "Unable to allocate memory for error string information, ignoring...\n" );
		return;
	}

	sprintf( errorString, errString );

	errorTable[ firstNull ].errString = errorString;
	errorTable[ firstNull ].errNum = errNum;

	firstNull++;
}


/**
 * Returns the index in the errorTable which contains the given error number
 */
int getError( PRErrorCode errNum ) 
{
    PRInt32 low  = 0;
    PRInt32 high = NUMBER_OF_ERRORS;
    PRInt32 i;
    PRErrorCode num;
    static int initDone;

    //
	// make sure table is in ascending order.
    // binary search depends on it.
    //
	PRErrorCode lastNum = (PRInt32)0x80000000;
    for ( i = 0; i <= high; i++ ) 
	{
		num = errorTable[ i ].errNum;
		if (num <= lastNum) 
		{
	    	printf( "sequence error in error table at item %d\n"
						"error %d (%s)\n"
						"should come after \n"
						"error %d (%s)\n",
					i, 
					lastNum, 
					errorTable[ i-1 ].errString, 
					num, 
					errorTable[ i ].errString);
		}
	lastNum = num;
	}

    //
	// Do binary search of table
	//
    while (low + 1 < high) 
	{
    	i = (low + high) / 2;
		num = errorTable[ i ].errNum;
		if (errNum == num) 
		{
			return i;
		}
        if ( errNum < num )
		{
			high = i;
		}
		else 
		{
		    low = i;
	    }
	}

	if ( errNum == errorTable[ low ].errNum)
	{
    	return low;
	}
	if ( errNum == errorTable[ high ].errNum )
	{
    	return high;
	}

	return -1;

}


void		setupErrors()
{
	firstNull = 0;

	//
	// code needed here to create the correct array size
	//
	errorTable = ( errorInformation *) calloc( NUMBER_OF_ERRORS, sizeof( errorInformation) );


	//
	// BEGIN SSLerrs messages
	//
	addError( SSL_ERROR_EXPORT_ONLY_SERVER,	
			  "Unable to communicate securely.  Peer does not support high-grade encryption." );

	addError( SSL_ERROR_US_ONLY_SERVER,				
			  "Unable to communicate securely.  Peer requires high-grade encryption which is not supported.");

	addError( SSL_ERROR_NO_CYPHER_OVERLAP,			
			  "Cannot communicate securely with peer: no common encryption algorithm(s).");

	addError( SSL_ERROR_NO_CERTIFICATE,				
			  "Unable to find the certificate or key necessary for authentication.");

	addError( SSL_ERROR_BAD_CERTIFICATE,
			  "Unable to communicate securely with peer: peers's certificate was rejected.");

	//
	// unused						(SSL_ERROR_BASE + 5),
	//

	addError( SSL_ERROR_BAD_CLIENT,				
			  "The server has encountered bad data from the client.");

	addError( SSL_ERROR_BAD_SERVER,				
			  "The client has encountered bad data from the server.");

	addError( SSL_ERROR_UNSUPPORTED_CERTIFICATE_TYPE,		
			  "Unsupported certificate type.");

	addError( SSL_ERROR_UNSUPPORTED_VERSION,			
			  "Peer using unsupported version of security protocol.");

	//
	// unused						(SSL_ERROR_BASE + 10),
	//

	addError( SSL_ERROR_WRONG_CERTIFICATE,			
			  "Client authentication failed: private key in key database does not match public key in certificate database.");

	addError( SSL_ERROR_BAD_CERT_DOMAIN,				
			  "Unable to communicate securely with peer: requested domain name does not match the server's certificate.");

	//
	// SSL_ERROR_POST_WARNING				(SSL_ERROR_BASE + 13),
	//   defined in sslerr.h
	//

	addError( SSL_ERROR_SSL2_DISABLED,				
			  "Peer only supports SSL version 2, which is locally disabled.");


	addError( SSL_ERROR_BAD_MAC_READ,				
			  "SSL received a record with an incorrect Message Authentication Code.");

	addError( SSL_ERROR_BAD_MAC_ALERT,				
			  "SSL peer reports incorrect Message Authentication Code.");

	addError( SSL_ERROR_BAD_CERT_ALERT,				
			  "SSL peer cannot verify your certificate.");

	addError( SSL_ERROR_REVOKED_CERT_ALERT,			
			  "SSL peer rejected your certificate as revoked.");

	addError( SSL_ERROR_EXPIRED_CERT_ALERT,			
			  "SSL peer rejected your certificate as expired.");

	addError( SSL_ERROR_SSL_DISABLED,				
			  "Cannot connect: SSL is disabled.");

	addError( SSL_ERROR_FORTEZZA_PQG,				
			  "Cannot connect: SSL peer is in another FORTEZZA domain.");

	addError( SSL_ERROR_UNKNOWN_CIPHER_SUITE, 
			  "An unknown SSL cipher suite has been requested.");

	addError( SSL_ERROR_NO_CIPHERS_SUPPORTED,
			  "No cipher suites are present and enabled in this program.");

	addError( SSL_ERROR_BAD_BLOCK_PADDING, 
			  "SSL received a record with bad block padding.");

	addError( SSL_ERROR_RX_RECORD_TOO_LONG, 
			  "SSL received a record that exceeded the maximum permissible length.");

	addError( SSL_ERROR_TX_RECORD_TOO_LONG, 
			  "SSL attempted to send a record that exceeded the maximum permissible length.");

	//
	// Received a malformed (too long or short or invalid content) SSL handshake.
	//
	addError( SSL_ERROR_RX_MALFORMED_HELLO_REQUEST, 
			  "SSL received a malformed Hello Request handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_CLIENT_HELLO, 
			  "SSL received a malformed Client Hello handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_SERVER_HELLO, 
			  "SSL received a malformed Server Hello handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_CERTIFICATE , 
			  "SSL received a malformed Certificate handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_SERVER_KEY_EXCH, 
			  "SSL received a malformed Server Key Exchange handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_CERT_REQUEST, 
			  "SSL received a malformed Certificate Request handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_HELLO_DONE, 
			  "SSL received a malformed Server Hello Done handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_CERT_VERIFY, 
			  "SSL received a malformed Certificate Verify handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_CLIENT_KEY_EXCH, 
			  "SSL received a malformed Client Key Exchange handshake message.");

	addError( SSL_ERROR_RX_MALFORMED_FINISHED, 
			  "SSL received a malformed Finished handshake message.");

	//
	// Received a malformed (too long or short) SSL record.
	//
	addError( SSL_ERROR_RX_MALFORMED_CHANGE_CIPHER, 
			  "SSL received a malformed Change Cipher Spec record.");

	addError( SSL_ERROR_RX_MALFORMED_ALERT, 
			  "SSL received a malformed Alert record.");

	addError( SSL_ERROR_RX_MALFORMED_HANDSHAKE, 
			  "SSL received a malformed Handshake record.");

	addError( SSL_ERROR_RX_MALFORMED_APPLICATION_DATA, 
			  "SSL received a malformed Application Data record.");

	//
	// Received an SSL handshake that was inappropriate for the state we're in.
	// E.g. Server received message from server, or wrong state in state machine.
	//
	addError( SSL_ERROR_RX_UNEXPECTED_HELLO_REQUEST, 
			  "SSL received an unexpected Hello Request handshake message.");

	addError( SSL_ERROR_RX_UNEXPECTED_CLIENT_HELLO, 
			  "SSL received an unexpected Client Hello handshake message.");

	addError( SSL_ERROR_RX_UNEXPECTED_SERVER_HELLO, 
			  "SSL received an unexpected Server Hello handshake message.");

	addError( SSL_ERROR_RX_UNEXPECTED_CERTIFICATE, 
			  "SSL received an unexpected Certificate handshake message.");

	addError( SSL_ERROR_RX_UNEXPECTED_FINISHED, 
			  "SSL received an unexpected Finished handshake message.");

	//
	// Received an SSL record that was inappropriate for the state we're in.
	//
	addError( SSL_ERROR_RX_UNEXPECTED_CHANGE_CIPHER, 
			  "SSL received an unexpected Change Cipher Spec record.");

	addError( SSL_ERROR_RX_UNEXPECTED_ALERT, 
			  "SSL received an unexpected Alert record.");

	addError( SSL_ERROR_RX_UNEXPECTED_HANDSHAKE, 
			  "SSL received an unexpected Handshake record.");

	addError( SSL_ERROR_RX_UNEXPECTED_APPLICATION_DATA, 
			  "SSL received an unexpected Application Data record.");

	//
	// Received record/message with unknown discriminant.
	//
	addError( SSL_ERROR_RX_UNKNOWN_RECORD_TYPE, 
			  "SSL received a record with an unknown content type.");

	addError( SSL_ERROR_RX_UNKNOWN_HANDSHAKE, 
			  "SSL received a handshake message with an unknown message type.");

	addError( SSL_ERROR_RX_UNKNOWN_ALERT, 
			  "SSL received an alert record with an unknown alert description.");

	//
	// Received an alert reporting what we did wrong.  (more alerts above)
	//
	addError( SSL_ERROR_CLOSE_NOTIFY_ALERT, 
			  "SSL peer has closed this connection.");

	addError( SSL_ERROR_HANDSHAKE_UNEXPECTED_ALERT, 
			  "SSL peer was not expecting a handshake message it received.");

	addError( SSL_ERROR_DECOMPRESSION_FAILURE_ALERT, 
			  "SSL peer was unable to succesfully decompress an SSL record it received.");

	addError( SSL_ERROR_HANDSHAKE_FAILURE_ALERT, 
			  "SSL peer was unable to negotiate an acceptable set of security parameters.");

	addError( SSL_ERROR_ILLEGAL_PARAMETER_ALERT, 
			  "SSL peer rejected a handshake message for unacceptable content.");

	addError( SSL_ERROR_UNSUPPORTED_CERT_ALERT, 
			  "SSL peer does not support certificates of the type it received.");

	addError( SSL_ERROR_CERTIFICATE_UNKNOWN_ALERT, 
			  "SSL peer had some unspecified issue with the certificate it received.");

	addError( SSL_ERROR_GENERATE_RANDOM_FAILURE, 
			  "SSL experienced a failure of its random number generator.");

	addError( SSL_ERROR_SIGN_HASHES_FAILURE, 
			  "Unable to digitally sign data required to verify your certificate.");

	addError( SSL_ERROR_EXTRACT_PUBLIC_KEY_FAILURE, 
			  "SSL was unable to extract the public key from the peer's certificate.");

	addError( SSL_ERROR_SERVER_KEY_EXCHANGE_FAILURE, 
			  "Unspecified failure while processing SSL Server Key Exchange handshake.");

	addError( SSL_ERROR_CLIENT_KEY_EXCHANGE_FAILURE, 
			  "Unspecified failure while processing SSL Client Key Exchange handshake.");

	addError( SSL_ERROR_ENCRYPTION_FAILURE, 
			  "Bulk data encryption algorithm failed in selected cipher suite.");

	addError( SSL_ERROR_DECRYPTION_FAILURE, 
			  "Bulk data decryption algorithm failed in selected cipher suite.");

	addError( SSL_ERROR_SOCKET_WRITE_FAILURE, 
			  "Attempt to write encrypted data to underlying socket failed.");

	addError( SSL_ERROR_MD5_DIGEST_FAILURE, 
			  "MD5 digest function failed.");

	addError( SSL_ERROR_SHA_DIGEST_FAILURE, 
			  "SHA-1 digest function failed.");

	addError( SSL_ERROR_MAC_COMPUTATION_FAILURE, 
			  "MAC computation failed.");

	addError( SSL_ERROR_SYM_KEY_CONTEXT_FAILURE, 
			  "Failure to create Symmetric Key context.");

	addError( SSL_ERROR_SYM_KEY_UNWRAP_FAILURE, 
			  "Failure to unwrap the Symmetric key in Client Key Exchange message.");

	addError( SSL_ERROR_PUB_KEY_SIZE_LIMIT_EXCEEDED, 
			  "SSL Server attempted to use domestic-grade public key with export cipher suite.");

	addError( SSL_ERROR_IV_PARAM_FAILURE, 
			  "PKCS11 code failed to translate an IV into a param.");

	addError( SSL_ERROR_INIT_CIPHER_SUITE_FAILURE, 
			  "Failed to initialize the selected cipher suite.");

	addError( SSL_ERROR_SESSION_KEY_GEN_FAILURE, 
			  "Client failed to generate session keys for SSL session.");

	addError( SSL_ERROR_NO_SERVER_KEY_FOR_ALG, 
			  "Server has no key for the attempted key exchange algorithm.");

	addError( SSL_ERROR_TOKEN_INSERTION_REMOVAL, 
			  "PKCS#11 token was inserted or removed while operation was in progress.");

	addError( SSL_ERROR_TOKEN_SLOT_NOT_FOUND, 
			  "No PKCS#11 token could be found to do a required operation.");

	addError( SSL_ERROR_NO_COMPRESSION_OVERLAP, 
			  "Cannot communicate securely with peer: no common compression algorithm(s).");

	addError( SSL_ERROR_HANDSHAKE_NOT_COMPLETED, 
			  "Cannot initiate another SSL handshake until current handshake is complete.");

	addError( SSL_ERROR_BAD_HANDSHAKE_HASH_VALUE, 
			  "Received incorrect handshakes hash values from peer.");

	addError( SSL_ERROR_CERT_KEA_MISMATCH, 
			  "The certificate provided cannot be used with the selected key exchange algorithm.");

	addError( SSL_ERROR_NO_TRUSTED_SSL_CLIENT_CA, 
			  "No certificate authority is trusted for SSL client authentication.");

	addError( SSL_ERROR_SESSION_NOT_FOUND, 
			  "Client's SSL session ID not found in server's session cache.");

	addError( SSL_ERROR_DECRYPTION_FAILED_ALERT, 
			  "Peer was unable to decrypt an SSL record it received.");

	addError( SSL_ERROR_RECORD_OVERFLOW_ALERT, 
			  "Peer received an SSL record that was longer than is permitted.");

	addError( SSL_ERROR_UNKNOWN_CA_ALERT, 
			  "Peer does not recognize and trust the CA that issued your certificate.");

	addError( SSL_ERROR_ACCESS_DENIED_ALERT, 
			  "Peer received a valid certificate, but access was denied.");

	addError( SSL_ERROR_DECODE_ERROR_ALERT, 
			  "Peer could not decode an SSL handshake message.");

	addError( SSL_ERROR_DECRYPT_ERROR_ALERT, 
			  "Peer reports failure of signature verification or key exchange.");

	addError( SSL_ERROR_EXPORT_RESTRICTION_ALERT, 
			  "Peer reports negotiation not in compliance with export regulations.");

	addError( SSL_ERROR_PROTOCOL_VERSION_ALERT, 
			  "Peer reports incompatible or unsupported protocol version.");

	addError( SSL_ERROR_INSUFFICIENT_SECURITY_ALERT, 
			  "Server requires ciphers more secure than those supported by client.");

	addError( SSL_ERROR_INTERNAL_ERROR_ALERT, 
			  "Peer reports it experienced an internal error.");

	addError( SSL_ERROR_USER_CANCELED_ALERT, 
			  "Peer user canceled handshake.");

	addError( SSL_ERROR_NO_RENEGOTIATION_ALERT, 
			  "Peer does not permit renegotiation of SSL security parameters.");

	//
	// END SSLerrs messages
	//

	//
	// BEGIN SECerrs
	//
	addError( SEC_ERROR_IO,				
			  "An I/O error occurred during security authorization.");

	addError( SEC_ERROR_LIBRARY_FAILURE,			
			  "security library failure.");

	addError( SEC_ERROR_BAD_DATA,				
			  "security library: received bad data.");

	addError( SEC_ERROR_OUTPUT_LEN,			
			  "security library: output length error.");

	addError( SEC_ERROR_INPUT_LEN,			
			  "security library has experienced an input length error.");

	addError( SEC_ERROR_INVALID_ARGS,			
			  "security library: invalid arguments.");

	addError( SEC_ERROR_INVALID_ALGORITHM,		
			  "security library: invalid algorithm.");

	addError( SEC_ERROR_INVALID_AVA,			
			  "security library: invalid AVA.");

	addError( SEC_ERROR_INVALID_TIME,			
			  "Improperly formatted time string.");

	addError( SEC_ERROR_BAD_DER,				
			  "security library: improperly formatted DER-encoded message.");

	addError( SEC_ERROR_BAD_SIGNATURE,			
			  "Peer's certificate has an invalid signature.");

	addError( SEC_ERROR_EXPIRED_CERTIFICATE,		
			  "Peer's Certificate has expired.");

	addError( SEC_ERROR_REVOKED_CERTIFICATE,		
			  "Peer's Certificate has been revoked.");

	addError( SEC_ERROR_UNKNOWN_ISSUER,			
			  "Peer's Certificate issuer is not recognized.");

	addError( SEC_ERROR_BAD_KEY,				
			  "Peer's public key is invalid.");

	addError( SEC_ERROR_BAD_PASSWORD,			
			  "The security password entered is incorrect.");

	addError( SEC_ERROR_RETRY_PASSWORD,			
			  "New password entered incorrectly.  Please try again.");

	addError( SEC_ERROR_NO_NODELOCK,			
			  "security library: no nodelock.");

	addError( SEC_ERROR_BAD_DATABASE,			
			  "security library: bad database.");

	addError( SEC_ERROR_NO_MEMORY,			
			  "security library: memory allocation failure.");

	addError( SEC_ERROR_UNTRUSTED_ISSUER,			
			  "Peer's certificate issuer has been marked as not trusted by the user.");

	addError( SEC_ERROR_UNTRUSTED_CERT,			
			  "Peer's certificate has been marked as not trusted by the user. OCSP response contains out-of-date information.");

	addError( SEC_ERROR_DUPLICATE_CERT,			
			  "Certificate already exists in your database.");

	addError( SEC_ERROR_DUPLICATE_CERT_NAME,		
			  "Downloaded certificate's name duplicates one already in your database.");

	addError( SEC_ERROR_ADDING_CERT,			
			  "Error adding certificate to database.");

	addError( SEC_ERROR_FILING_KEY,			
			  "Error refiling the key for this certificate.");

	addError( SEC_ERROR_NO_KEY,				
			  "The private key for this certificate cannot be found in key database");

	addError( SEC_ERROR_CERT_VALID,			
			  "This certificate is valid.");

	addError( SEC_ERROR_CERT_NOT_VALID,			
			  "This certificate is not valid.");

	addError( SEC_ERROR_CERT_NO_RESPONSE,			
			  "Cert Library: No Response");

	addError( SEC_ERROR_EXPIRED_ISSUER_CERTIFICATE,	
			  "The certificate issuer's certificate has expired.  Check your system date and time.");

	addError( SEC_ERROR_CRL_EXPIRED,			
			  "The CRL for the certificate's issuer has expired.  Update it or check your system data and time.");

	addError( SEC_ERROR_CRL_BAD_SIGNATURE,		
			  "The CRL for the certificate's issuer has an invalid signature.");

	addError( SEC_ERROR_CRL_INVALID,			
			  "New CRL has an invalid format.");

	addError( SEC_ERROR_EXTENSION_VALUE_INVALID,		
			  "Certificate extension value is invalid.");

	addError( SEC_ERROR_EXTENSION_NOT_FOUND,		
			  "Certificate extension not found.");

	addError( SEC_ERROR_CA_CERT_INVALID,			
			  "Issuer certificate is invalid.");
   
	addError( SEC_ERROR_PATH_LEN_CONSTRAINT_INVALID,	
			  "Certificate path length constraint is invalid.");

	addError( SEC_ERROR_CERT_USAGES_INVALID,		
			  "Certificate usages field is invalid.");

	addError( SEC_INTERNAL_ONLY,				
			  "**Internal ONLY module**");

	addError( SEC_ERROR_INVALID_KEY,			
			  "The key does not support the requested operation.");

	addError( SEC_ERROR_UNKNOWN_CRITICAL_EXTENSION,	
			  "Certificate contains unknown critical extension.");

	addError( SEC_ERROR_OLD_CRL,				
			  "New CRL is not later than the current one.");

	addError( SEC_ERROR_NO_EMAIL_CERT,			
			  "Not encrypted or signed: you do not yet have an email certificate.");

	addError( SEC_ERROR_NO_RECIPIENT_CERTS_QUERY,		
			  "Not encrypted: you do not have certificates for each of the recipients.");

	addError( SEC_ERROR_NOT_A_RECIPIENT,			
			  "Cannot decrypt: you are not a recipient, or matching certificate and private key not found.");

	addError( SEC_ERROR_PKCS7_KEYALG_MISMATCH,		
			  "Cannot decrypt: key encryption algorithm does not match your certificate.");

	addError( SEC_ERROR_PKCS7_BAD_SIGNATURE,		
			  "Signature verification failed: no signer found, too many signers found, or improper or corrupted data.");

	addError( SEC_ERROR_UNSUPPORTED_KEYALG,		
			  "Unsupported or unknown key algorithm.");

	addError( SEC_ERROR_DECRYPTION_DISALLOWED,		
			  "Cannot decrypt: encrypted using a disallowed algorithm or key size.");

	//
	// Fortezza Alerts
	//
	addError( XP_SEC_FORTEZZA_BAD_CARD,			
			  "Fortezza card has not been properly initialized. Please remove it and return it to your issuer.");

	addError( XP_SEC_FORTEZZA_NO_CARD,			
			  "No Fortezza cards Found");

	addError( XP_SEC_FORTEZZA_NONE_SELECTED,		
			  "No Fortezza card selected");

	addError( XP_SEC_FORTEZZA_MORE_INFO,			
			  "Please select a personality to get more info on");

	addError( XP_SEC_FORTEZZA_PERSON_NOT_FOUND,		
			  "Personality not found");

	addError( XP_SEC_FORTEZZA_NO_MORE_INFO,		
			  "No more information on that Personality");

	addError( XP_SEC_FORTEZZA_BAD_PIN,			
			  "Invalid Pin");

	addError( XP_SEC_FORTEZZA_PERSON_ERROR,		
			  "Couldn't initialize Fortezza personalities.");
	//
	// end fortezza alerts
	//

	addError( SEC_ERROR_NO_KRL,				
			  "No KRL for this site's certificate has been found.");

	addError( SEC_ERROR_KRL_EXPIRED,			
			  "The KRL for this site's certificate has expired.");

	addError( SEC_ERROR_KRL_BAD_SIGNATURE,		
			  "The KRL for this site's certificate has an invalid signature.");

	addError( SEC_ERROR_REVOKED_KEY,			
			  "The key for this site's certificate has been revoked.");

	addError( SEC_ERROR_KRL_INVALID,			
			  "New KRL has an invalid format.");

	addError( SEC_ERROR_NEED_RANDOM,			
			  "security library: need random data.");

	addError( SEC_ERROR_NO_MODULE,			
			  "security library: no security module can perform the requested operation.");

	addError( SEC_ERROR_NO_TOKEN,				
			  "The security card or token does not exist, needs to be initialized, or has been removed.");

	addError( SEC_ERROR_READ_ONLY,			
			  "security library: read-only database.");

	addError( SEC_ERROR_NO_SLOT_SELECTED,			
			  "No slot or token was selected.");

	addError( SEC_ERROR_CERT_NICKNAME_COLLISION,		
			  "A certificate with the same nickname already exists.");

	addError( SEC_ERROR_KEY_NICKNAME_COLLISION,		
			  "A key with the same nickname already exists.");

	addError( SEC_ERROR_SAFE_NOT_CREATED,			
			  "error while creating safe object");

	addError( SEC_ERROR_BAGGAGE_NOT_CREATED,		
			  "error while creating baggage object");

	addError( XP_JAVA_REMOVE_PRINCIPAL_ERROR,		
			  "Couldn't remove the principal");

	addError( XP_JAVA_DELETE_PRIVILEGE_ERROR,		
			  "Couldn't delete the privilege");

	addError( XP_JAVA_CERT_NOT_EXISTS_ERROR,		
			  "This principal doesn't have a certificate");

	addError( SEC_ERROR_BAD_EXPORT_ALGORITHM,		
			  "Required algorithm is not allowed.");

	addError( SEC_ERROR_EXPORTING_CERTIFICATES,		
			  "Error attempting to export certificates.");

	addError( SEC_ERROR_IMPORTING_CERTIFICATES,		
			  "Error attempting to import certificates.");

	addError( SEC_ERROR_PKCS12_DECODING_PFX,		
			  "Unable to import.  Decoding error.  File not valid.");

	addError( SEC_ERROR_PKCS12_INVALID_MAC,		
			  "Unable to import.  Invalid MAC.  Incorrect password or corrupt file.");

	addError( SEC_ERROR_PKCS12_UNSUPPORTED_MAC_ALGORITHM,	
			  "Unable to import.  MAC algorithm not supported.");

	addError( SEC_ERROR_PKCS12_UNSUPPORTED_TRANSPORT_MODE,
			  "Unable to import.  Only password integrity and privacy modes supported.");

	addError( SEC_ERROR_PKCS12_CORRUPT_PFX_STRUCTURE,	
			  "Unable to import.  File structure is corrupt.");

	addError( SEC_ERROR_PKCS12_UNSUPPORTED_PBE_ALGORITHM, 
			  "Unable to import.  Encryption algorithm not supported.");

	addError( SEC_ERROR_PKCS12_UNSUPPORTED_VERSION,	
			  "Unable to import.  File version not supported.");

	addError( SEC_ERROR_PKCS12_PRIVACY_PASSWORD_INCORRECT,
			  "Unable to import.  Incorrect privacy password.");

	addError( SEC_ERROR_PKCS12_CERT_COLLISION,		
			  "Unable to import.  Same nickname already exists in database.");

	addError( SEC_ERROR_USER_CANCELLED,			
			  "The user pressed cancel.");

	addError( SEC_ERROR_PKCS12_DUPLICATE_DATA,		
			  "Not imported, already in database.");

	addError( SEC_ERROR_MESSAGE_SEND_ABORTED,		
			  "Message not sent.");

	addError( SEC_ERROR_INADEQUATE_KEY_USAGE,		
			  "Certificate key usage inadequate for attempted operation.");

	addError( SEC_ERROR_INADEQUATE_CERT_TYPE,		
			  "Certificate type not approved for application.");

	addError( SEC_ERROR_CERT_ADDR_MISMATCH,		
			  "Address in signing certificate does not match address in message headers.");

	addError( SEC_ERROR_PKCS12_UNABLE_TO_IMPORT_KEY,	
			  "Unable to import.  Error attempting to import private key.");

	addError( SEC_ERROR_PKCS12_IMPORTING_CERT_CHAIN,	
			  "Unable to import.  Error attempting to import certificate chain.");

	addError( SEC_ERROR_PKCS12_UNABLE_TO_LOCATE_OBJECT_BY_NAME, 
			  "Unable to export.  Unable to locate certificate or key by nickname.");

	addError( SEC_ERROR_PKCS12_UNABLE_TO_EXPORT_KEY,	
			  "Unable to export.  Private Key could not be located and exported.");

	addError( SEC_ERROR_PKCS12_UNABLE_TO_WRITE, 		
			  "Unable to export.  Unable to write the export file.");

	addError( SEC_ERROR_PKCS12_UNABLE_TO_READ,		
			  "Unable to import.  Unable to read the import file.");

	addError( SEC_ERROR_PKCS12_KEY_DATABASE_NOT_INITIALIZED, 
			  "Unable to export.  Key database corrupt or deleted.");

	addError( SEC_ERROR_KEYGEN_FAIL,			
			  "Unable to generate public/private key pair.");

	addError( SEC_ERROR_INVALID_PASSWORD,			
			  "Password entered is invalid.  Please pick a different one.");

	addError( SEC_ERROR_RETRY_OLD_PASSWORD,		
			  "Old password entered incorrectly.  Please try again.");
	
	addError( SEC_ERROR_BAD_NICKNAME,			
			  "Certificate nickname already in use.");

	addError( SEC_ERROR_NOT_FORTEZZA_ISSUER,       	
			  "Peer FORTEZZA chain has a non-FORTEZZA Certificate.");

	//
	// addError( SEC_ERROR_UNKNOWN, 			
	//		  (SEC_ERROR_BASE + 105), 
	//

	addError( SEC_ERROR_JS_INVALID_MODULE_NAME, 		
			  "Invalid module name.");

	addError( SEC_ERROR_JS_INVALID_DLL, 			
			  "Invalid module path/filename");

	addError( SEC_ERROR_JS_ADD_MOD_FAILURE, 		
			  "Unable to add module");

	addError( SEC_ERROR_JS_DEL_MOD_FAILURE, 		
			  "Unable to delete module");

	addError( SEC_ERROR_OLD_KRL,	     			
			  "New KRL is not later than the current one.");
 
	addError( SEC_ERROR_CKL_CONFLICT,	     		
			  "New CKL has different issuer than current CKL.  Delete current CKL.");

	addError( SEC_ERROR_CERT_NOT_IN_NAME_SPACE, 		
			  "The Certifying Authority for this certificate is not permitted to issue a certificate wuth this name.");

	addError( SEC_ERROR_KRL_NOT_YET_VALID,		
			  "The key revocation list for this certificate is not yet valid.");

	addError( SEC_ERROR_CRL_NOT_YET_VALID,		
			  "The certificate revocation list for this certificate is not yet valid.");

	addError( SEC_ERROR_UNKNOWN_CERT,			
			  "The requested certificate could not be found.");

	addError( SEC_ERROR_UNKNOWN_SIGNER,			
			  "The signer's certificate could not be found.");

	addError( SEC_ERROR_CERT_BAD_ACCESS_LOCATION,		
			  "The location for the certificate status server has invalid format.");

	addError( SEC_ERROR_OCSP_UNKNOWN_RESPONSE_TYPE,	
			  "The OCSP response cannot be fully decoded; it is of an unknown type.");

	addError( SEC_ERROR_OCSP_BAD_HTTP_RESPONSE,		
			  "The OCSP server returned unexpected/invalid HTTP data.");

	addError( SEC_ERROR_OCSP_MALFORMED_REQUEST,		
			  "The OCSP server found the request to be corrupted or improperly formed.");

	addError( SEC_ERROR_OCSP_SERVER_ERROR,		
			  "The OCSP server experienced an internal error.");

	addError( SEC_ERROR_OCSP_TRY_SERVER_LATER,		
			  "The OCSP server suggests trying again later.");

	addError( SEC_ERROR_OCSP_REQUEST_NEEDS_SIG,		
			  "The OCSP server requires a signature on this request.");

	addError( SEC_ERROR_OCSP_UNAUTHORIZED_REQUEST,	
			  "The OCSP server has refused this request as unauthorized.");

	addError( SEC_ERROR_OCSP_UNKNOWN_RESPONSE_STATUS,	
			  "The OCSP server returned an unrecognizable status.");

	addError( SEC_ERROR_OCSP_UNKNOWN_CERT,		
			  "The OCSP server has no status for the certificate.");

	addError( SEC_ERROR_OCSP_NOT_ENABLED,			
			  "You must enable OCSP before performing this operation.");

	addError( SEC_ERROR_OCSP_NO_DEFAULT_RESPONDER,	
			  "You must set the OCSP default responder before performing this operation.");

	addError( SEC_ERROR_OCSP_MALFORMED_RESPONSE,		
			  "The response from the OCSP server was corrupted or improperly formed.");

	addError( SEC_ERROR_OCSP_UNAUTHORIZED_RESPONSE,	
			  "The signer of the OCSP response is not authorized to give status for this certificate.");

	addError( SEC_ERROR_OCSP_FUTURE_RESPONSE,		
			  "The OCSP response is not yet valid (contains a date in the future).");

	addError( SEC_ERROR_OCSP_OLD_RESPONSE,		
			  "The OCSP response contains out-of-date information.");

	//
	// END SECerrors
	//

	//
	// BEGIN nspr errors
	//
	addError( PR_OUT_OF_MEMORY_ERROR, 	
				   "Memory allocation attempt failed." );

	addError( PR_BAD_DESCRIPTOR_ERROR, 	
					"Invalid file descriptor." );

	addError( PR_WOULD_BLOCK_ERROR, 	
					"The operation would have blocked." );

	addError( PR_ACCESS_FAULT_ERROR, 	
					"Invalid memory address argument." );

	addError( PR_INVALID_METHOD_ERROR, 	
					"Invalid function for file type." );

	addError( PR_ILLEGAL_ACCESS_ERROR, 	
					"Invalid memory address argument." );

	addError( PR_UNKNOWN_ERROR, 		
					"Some unknown error has occurred." );

	addError( PR_PENDING_INTERRUPT_ERROR,
					"Operation interrupted by another thread." );

	addError( PR_NOT_IMPLEMENTED_ERROR, 	
					"function not implemented." );

	addError( PR_IO_ERROR, 		
					"I/O function error." );

	addError( PR_IO_TIMEOUT_ERROR, 	
					"I/O operation timed out." );

	addError( PR_IO_PENDING_ERROR, 	
					"I/O operation on busy file descriptor." );

	addError( PR_DIRECTORY_OPEN_ERROR, 	
					"The directory could not be opened." );

	addError( PR_INVALID_ARGUMENT_ERROR, 
					"Invalid function argument." );

	addError( PR_ADDRESS_NOT_AVAILABLE_ERROR, 
					"Network address not available (in use?)." );

	addError( PR_ADDRESS_NOT_SUPPORTED_ERROR, 
					"Network address type not supported." );

	addError( PR_IS_CONNECTED_ERROR, 	
					"Already connected." );

	addError( PR_BAD_ADDRESS_ERROR, 	
					"Network address is invalid." );

	addError( PR_ADDRESS_IN_USE_ERROR, 	
					"Local Network address is in use." );

	addError( PR_CONNECT_REFUSED_ERROR, 	
					"Connection refused by peer." );

	addError( PR_NETWORK_UNREACHABLE_ERROR, 
					"Network address is presently unreachable." );

	addError( PR_CONNECT_TIMEOUT_ERROR, 	
					"Connection attempt timed out." );

	addError( PR_NOT_CONNECTED_ERROR, 	
					"Network file descriptor is not connected." );

	addError( PR_LOAD_LIBRARY_ERROR, 	
					"Failure to load dynamic library." );

	addError( PR_UNLOAD_LIBRARY_ERROR, 	
					"Failure to unload dynamic library." );

	addError( PR_FIND_SYMBOL_ERROR, 	
					"Symbol not found in any of the loaded dynamic libraries." );

	addError( PR_INSUFFICIENT_RESOURCES_ERROR, 
					"Insufficient system resources." );

	addError( PR_DIRECTORY_LOOKUP_ERROR, 	
					"A directory lookup on a network address has failed." );

	addError( PR_TPD_RANGE_ERROR, 		
					"Attempt to access a TPD key that is out of range." );

	addError( PR_PROC_DESC_TABLE_FULL_ERROR, 
					"Process open FD table is full." );

	addError( PR_SYS_DESC_TABLE_FULL_ERROR, 
					"System open FD table is full." );

	addError( PR_NOT_SOCKET_ERROR, 	
					"Network operation attempted on non-network file descriptor." );

	addError( PR_NOT_TCP_SOCKET_ERROR, 	
					"TCP-specific function attempted on a non-TCP file descriptor." );

	addError( PR_SOCKET_ADDRESS_IS_BOUND_ERROR, 
					"TCP file descriptor is already bound." );

	addError( PR_NO_ACCESS_RIGHTS_ERROR, 
					"Access Denied." );

	addError( PR_OPERATION_NOT_SUPPORTED_ERROR, 
					"The requested operation is not supported by the platform." );

	addError( PR_PROTOCOL_NOT_SUPPORTED_ERROR, 
					"The host operating system does not support the protocol requested." );

	addError( PR_REMOTE_FILE_ERROR, 	
					"Access to the remote file has been severed." );

	addError( PR_BUFFER_OVERFLOW_ERROR, 	
					"The value requested is too large to be stored in the data buffer provided." );

	addError( PR_CONNECT_RESET_ERROR, 	
					"TCP connection reset by peer." );

	addError( PR_RANGE_ERROR, 		
					"Unused." );

	addError( PR_DEADLOCK_ERROR, 	
					"The operation would have deadlocked." );

	addError( PR_FILE_IS_LOCKED_ERROR, 	
					"The file is already locked." );

	addError( PR_FILE_TOO_BIG_ERROR, 	
					"Write would result in file larger than the system allows." );

	addError( PR_NO_DEVICE_SPACE_ERROR, 	
					"The device for storing the file is full." );

	addError( PR_PIPE_ERROR, 	
					"Unused." );

	addError( PR_NO_SEEK_DEVICE_ERROR, 	
					"Unused." );

	addError( PR_IS_DIRECTORY_ERROR, 	
					"Cannot perform a normal file operation on a directory." );

	addError( PR_LOOP_ERROR, 		
					"Symbolic link loop." );

	addError( PR_NAME_TOO_LONG_ERROR, 	
					"File name is too long." );

	addError( PR_FILE_NOT_FOUND_ERROR, 	
					"File not found." );

	addError( PR_NOT_DIRECTORY_ERROR, 	
					"Cannot perform directory operation on a normal file." );

	addError( PR_READ_ONLY_FILESYSTEM_ERROR, 
					"Cannot write to a read-only file system." );

	addError( PR_DIRECTORY_NOT_EMPTY_ERROR, 
					"Cannot delete a directory that is not empty." );

	addError( PR_FILESYSTEM_MOUNTED_ERROR, 
					"Cannot delete or rename a file object while the file system is busy." );

	addError( PR_NOT_SAME_DEVICE_ERROR, 	
					"Cannot rename a file to a file system on another device." );

	addError( PR_DIRECTORY_CORRUPTED_ERROR, 
					"The directory object in the file system is corrupted." );

	addError( PR_FILE_EXISTS_ERROR, 	
					"Cannot create or rename a filename that already exists." );

	addError( PR_MAX_DIRECTORY_ENTRIES_ERROR, 
					"Directory is full.  No additional filenames may be added." );

	addError( PR_INVALID_DEVICE_STATE_ERROR, 
					"The required device was in an invalid state." );

	addError( PR_DEVICE_IS_LOCKED_ERROR, 
					"The device is locked." );

	addError( PR_NO_MORE_FILES_ERROR, 	
				"No more entries in the directory." );

	addError( PR_END_OF_FILE_ERROR, 	
				"Encountered end of file." );

	addError( PR_FILE_SEEK_ERROR, 	
				"Seek error." );

	addError( PR_FILE_IS_BUSY_ERROR, 	
				"The file is busy." );

	addError( PR_IN_PROGRESS_ERROR,
				"Operation is still in progress (probably a non-blocking connect)." );

	addError( PR_ALREADY_INITIATED_ERROR,
				"Operation has already been initiated (probably a non-blocking connect)." );

	
#ifdef PR_GROUP_EMPTY_ERROR
	addError( PR_GROUP_EMPTY_ERROR, 	
					"The wait group is empty." );
#endif

#ifdef PR_INVALID_STATE_ERROR
	addError( PR_INVALID_STATE_ERROR, 	
					"Object state improper for request." );
#endif

	addError( PR_MAX_ERROR, 		
			   "Placeholder for the end of the list" );

	//
	// END nspr errors
	//
}

