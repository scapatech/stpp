package com.scapatech.web.ntlm;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public final class WebNtlmClient
{
	private WebNtlmClient()
	{
	}	

	public static final String doNtlmHttpRequest(final String		ntlm_domain,
												 final String		method,
												 final String		resource,
												 final String		host,
												 final String		port,
												 final String		body,
												 final boolean		debug,
												 final String		cookies,
												 final String		user_agent,
												 final String		referer,
												 final String		proxy_host,
												 final String		proxy_port,
												 final String		protocol)throws Throwable
	{
	    String rtn = "";
	    
	    if((proxy_host != null) && (proxy_port != null))
		{
		    if((proxy_host.length() > 0) && (proxy_port.length() > 0))
		    {
		        System.setProperty("http.proxySet",
								   "true");
		        System.setProperty("http.proxyHost",
						   		   proxy_host);
		        System.setProperty("http.proxyPort",
						   		   proxy_port);
		    }
		}
	    						
		System.setProperty("http.auth.ntlm.domain",
						   ntlm_domain);
		String url_string = new StringBuffer().append(protocol).append(host).append(":").append(port).append(resource).toString();
		URL url = new URL(url_string);
		HttpURLConnection.setFollowRedirects(true);
        HttpURLConnection connection = (HttpURLConnection)url.openConnection();		

        if(cookies != null)
        {
        	if(cookies.length() > 0)
        	{
        		connection.setRequestProperty("Cookie", cookies);
        	}
        }

        if(user_agent != null)
        {
        	if(user_agent.length() > 0)
        	{
        		connection.setRequestProperty("User-Agent", user_agent);
        	}
        }

        if(referer != null)
        {
        	if(referer.length() > 0)
        	{
        		connection.setRequestProperty("Referer", referer);
        	}
        }

		if(method.equalsIgnoreCase("POST"))
		{
			connection.setDoOutput(true);
			OutputStreamWriter wr = new OutputStreamWriter(connection.getOutputStream());
	        wr.write(body);
	        wr.flush();
	        wr.close();
		}

		BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
		String line = "";
		StringBuffer buffer = new StringBuffer();

		while((line = reader.readLine()) != null)
		{
			buffer.append(line);
			buffer.append("\r\n");
		}

		StringBuffer buffer2 = new StringBuffer();
		int n = 0;
		String key = connection.getHeaderFieldKey(n);
		String value = connection.getHeaderField(n);

		if(key == null)
		{
			++n;
		}

		while((key=connection.getHeaderFieldKey(n)) != null)
		{
			value = connection.getHeaderField(n);
			buffer2.append(key);
			buffer2.append(": ");
			buffer2.append(value);
			buffer2.append("\r\n");
			++n;
		}

		buffer2.append("\r\n");
		StringBuffer buffer3 = new StringBuffer();
		buffer3.append("[HTTP VERSION] ").append(connection.getResponseCode()).append(" ").append(connection.getResponseMessage()).append("\r\n");
		rtn = new StringBuffer().append(buffer3.toString()).append(buffer2.toString()).append(buffer.toString()).toString();
		
		if(debug)
		{
			System.out.println(rtn.toString());
		}

		reader.close();				
		return (rtn);
	}	
}