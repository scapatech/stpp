package com.scapatech.web.collator.proxy;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import com.scapatech.web.collator.WebCollatorException;

public class FakeRequest extends WebRequest
{
	public static int index = 0;
	
	public FakeRequest() throws WebCollatorException
	{
		super(null, null, 0, 0, null, false, null);
		
		host = Faker.ME;
		port = "23";
		method = new WebMethod("PATCH http://www.bbc.co.uk HTTP_1_1");
		
		//addHeader(new WebHeader("Content-Type", "application/octet-stream"));
		addHeader(new WebHeader("Content-Type", "multipart/form-data; boundary=----WebKitFormBoundarywMKedAyaZOC1xQBr"));
		
		setHttpBody(getFakeBody());
	}
	
	private String getFakeBody()
	{
		//File f = new File("C:\\Program Files (x86)\\Scapa Platform\\scapatools\\eclipse\\plugins\\com.scapatech.hyades.core_3.3.2\\runtime\\engine.exe");
		File f = new File("C:\\Temp\\body" + (index > 0 ? ("" + index) : "") + ".txt");
		index++;
		
		if (index == 3)
			index = 0;
		
		StringBuffer sb = new StringBuffer();
		
        try 
        {
            FileInputStream fin = new FileInputStream(f);
            
            byte[] data = new byte[16384];
            int read = 0;
            while (read != -1)
            {
                read = fin.read(data);
                
                for (int i = 0; i < read; i++) 
                    sb.append((char)data[i]);
            }
        }
        catch (IOException e) 
        {
        	e.printStackTrace();
        }
        
        return sb.toString();
	}
}
