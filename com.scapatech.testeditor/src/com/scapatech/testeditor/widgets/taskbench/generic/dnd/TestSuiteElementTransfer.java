package com.scapatech.testeditor.widgets.taskbench.generic.dnd;

import org.eclipse.swt.dnd.TransferData;
import org.eclipse.swt.dnd.ByteArrayTransfer;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.DataOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import org.w3c.dom.Element;

public class TestSuiteElementTransfer extends ByteArrayTransfer
{
	private static final String USECASEELEMENT_NAME = "scapa_usecase_element_name";
	private static final int USECASEELEMENT_ID = registerType(USECASEELEMENT_NAME);
	
	private static TestSuiteElementTransfer _instance = new TestSuiteElementTransfer();

	private TestSuiteElementTransfer()
	{
		TestEditorPlugin.DBG.info("Starting a Test Suite Element Transfer");
	}

	public static TestSuiteElementTransfer getInstance()
	{
		return _instance;
	}
	
	public void javaToNative(Object object, TransferData transferData)
	{
		
		if (object == null || !(object instanceof Element[]))
			return;

		if (isSupportedType(transferData))
		{
			try
			{
				Element [] elements = (Element [])object;
				 
//				for (int i=0; i<elements.length; i++) System.out.println(elements[i]);
				
				ByteArrayOutputStream out = new ByteArrayOutputStream();
				DataOutputStream writeOut = new DataOutputStream(out);
				
				writeOut.writeInt(USECASEELEMENT_ID);
				
				for (int i=0; i<elements.length; i++)
				{
					String serialised = (new DocumentHelper()).convertDocumentToStringNoDTD(elements[i].getOwnerDocument());
					
					writeOut.writeInt(serialised.length());
					writeOut.writeBytes(serialised);
				}

				byte[] buffer = out.toByteArray();
				writeOut.close();

				super.javaToNative(buffer, transferData);
			}
			catch (IOException e)
			{
				TestEditorPlugin.DBG.error("Usecase Element Transfer caught an exception - " + e.getMessage());
				TestEditorPlugin.DBG.logVisibleError(e,"Usecase Element Transfer caught an exception",false);
			}
		}
	}

	public Object nativeToJava(TransferData transferData)
	{
		if (isSupportedType(transferData))
		{
			byte[] buffer = (byte[]) super.nativeToJava(transferData);
			if (buffer == null)
				return null;

			Element [] elementsArray = new Element[0];
			ArrayList elements = new ArrayList();
			
			try
			{
				ByteArrayInputStream in = new ByteArrayInputStream(buffer);
				DataInputStream readIn = new DataInputStream(in);

				if (readIn.readInt() == USECASEELEMENT_ID)
				{
					while (readIn.available() > 0)
					{
						byte[] text = new byte[readIn.readInt()];
						readIn.read(text);
						
						elements.add((new DocumentHelper()).fetchDocumentFromXMLContainer(new String(text), false).getDocumentElement());
					}
				}
				readIn.close();
				
				elementsArray = new Element[elements.size()];				
				for (int i=0; i<elements.size(); i++)
				{
					elementsArray[i] = (Element)elements.get(i);
				}
			}
			catch (IOException ex)
			{
				TestEditorPlugin.DBG.error("Usecase Element Transfer caught an exception - " + ex.getMessage());
				TestEditorPlugin.DBG.logVisibleError(ex,"Usecase Element Transfer caught an exception",false);				
				return null;
			}
			catch (DocumentHelperException e)
			{
				TestEditorPlugin.DBG.error("Usecase Element Transfer caught an exception - " + e.getMessage());
				TestEditorPlugin.DBG.logVisibleError(e,"Usecase Element Transfer caught an exception",false);
				return null;
			}
			
			return elementsArray;
		}

		return null;
	}
	
	protected String[] getTypeNames()
	{
		return new String[] {USECASEELEMENT_NAME};
	} 
	protected int[] getTypeIds()
	{
		return new int[] {USECASEELEMENT_ID};
	}
}
