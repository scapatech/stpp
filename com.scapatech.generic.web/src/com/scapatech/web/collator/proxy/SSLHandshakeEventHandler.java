package com.scapatech.web.collator.proxy;

import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;

import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public final class SSLHandshakeEventHandler implements HandshakeCompletedListener
{
	Logger logger;
	KeyBoss keyBoss;
	String connectionDesc;

	public SSLHandshakeEventHandler(Logger logger, KeyBoss keyBoss, String connectionDesc) throws WebCollatorException
	{
		this.logger = logger;
		this.keyBoss = keyBoss;
		this.connectionDesc = connectionDesc;
	}

	public final void handshakeCompleted(HandshakeCompletedEvent hce)
	{
		String methodDesc = getClass().getSimpleName() + ".handshakeCompleted";
				
		logger.verbose(methodDesc, "SSL handshake completed (" + connectionDesc + ")");

		if(keyBoss != null && keyBoss.getLocked())
			keyBoss.removeLock(logger, methodDesc);
	}
}