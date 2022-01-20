package com.scapatech.web.mediator;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;

import com.scapatech.controller.mediator.TestComponentMediatorAdapter;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.utils.Utilities;
import com.scapatech.web.collator.proxy.WebHelperCertificates;
import com.scapatech.web.collator.proxy.WebHelperProcess;

public final class CertificateBossMediator extends TestComponentMediatorAdapter
{					
	public CertificateBossMediator()
	{
	}
							
	public final void transformTestComponent(TEMTestComponent tc) throws TEMInvalidTestException
	{
		try
		{
			File file = writeStringsToTempFile();
			WebHelperProcess hp = new WebHelperProcess(null);
			hp.runJavaInExternalProcess(CertificateBossFrame.class.getName(), (new String[]{"true"}));//$NON-NLS-1$	        	        								
			
			if(!file.delete())
			{
				StringBuffer sb = new StringBuffer();
				sb.append("Unable to delete temp file [");//$NON-NLS-1$
				sb.append((file.toURI()).toURL().toString());
				sb.append("].");//$NON-NLS-1$
			}
		}
		catch(Throwable thr)
		{						
			if(thr instanceof TEMInvalidTestException)
			{
				throw ((TEMInvalidTestException)thr);
			}
			else
			{
				throw (new TEMInvalidTestException(thr.getMessage()));
			}
		}
	}
	
	private final File writeStringsToTempFile()throws Throwable
	{
		try
		{
			File file = new File(Utilities.stdPath("applications\\" + WebHelperCertificates.CONNECTOR_NAME + "\\http_strings.temp"));//$NON-NLS-1$
			BufferedWriter bw = new BufferedWriter(new FileWriter(file, false));
			
			String[] array1 = {CertificateBossFrame.m_S1, CertificateBossFrame.m_S2, CertificateBossFrame.m_S3,
							   CertificateBossFrame.m_S4, CertificateBossFrame.m_S6, CertificateBossFrame.m_S7,
							   CertificateBossFrame.m_S8, CertificateBossFrame.m_S9, CertificateBossFrame.m_S10,
							   CertificateBossFrame.m_S11, CertificateBossFrame.m_S12, CertificateBossFrame.m_S13,
							   CertificateBossFrame.m_S14, CertificateBossFrame.m_S15, CertificateBossFrame.m_S16,
							   CertificateBossFrame.m_S17, CertificateBossFrame.m_S18, CertificateBossFrame.m_S19,
							   CertificateBossFrame.m_S20, CertificateBossFrame.m_S21, CertificateBossFrame.m_S22,
							   CertificateBossFrame.m_S23, CertificateBossFrame.m_S24, CertificateBossFrame.m_S26,
							   CertificateBossFrame.m_S27, CertificateBossFrame.m_S28, CertificateBossFrame.m_S29,
							   CertificateBossFrame.m_S30, CertificateBossFrame.m_S31, CertificateBossFrame.m_S32,
							   CertificateBossFrame.m_S33, CertificateBossFrame.m_S34, CertificateBossFrame.m_S35,
							   CertificateBossFrame.m_S36, CertificateBossFrame.m_S37, CertificateBossFrame.m_S37,
							   CertificateBossFrame.m_S38, CertificateBossFrame.m_S39, CertificateBossFrame.m_S40};
			
			for(int a=0; a<array1.length; ++a)
			{
				bw.write(new StringBuffer().append(array1[a]).append("=").append(WebMediatorPresentationStrings.get(array1[a])).toString());//$NON-NLS-1$
				bw.newLine();			
				bw.flush();
			}
			
			bw.close();
			return (file);
		}
		catch(Throwable thr)
		{
			throw (thr);
		}		
	}
}