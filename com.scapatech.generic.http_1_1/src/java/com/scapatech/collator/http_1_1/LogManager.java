package com.scapatech.collator.http_1_1;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.controller.mediator.collator.SniffShareException;

public final class LogManager
{
	private boolean					running = false;
	private boolean 				m_log_http_requests_mode = true;

	private SniffShare 				m_sniff_share = null;

	private boolean 				m_forward_to_proxy = false;
	private String 					m_proxy_name = "";//$NON-NLS-1$
	private String 					m_proxy_port = "";//$NON-NLS-1$

	private static final String 	m_client_handle = "AFABCAFE";//$NON-NLS-1$
	private static final String 	m_oracle_forms_client_handle = "BABABABA";//$NON-NLS-1$

	private ArrayList 				m_empty_object_list = null;
	private ArrayList 				m_keys_list = null;

	private String					m_http_request_handle = null;
	private String					m_http_response_handle = null;

	private boolean					m_oracle_forms_logging = false;
	
	public int						transactionCount;
	
	String							debugDir;
	String []						removees;
	boolean							debugImages;
	boolean							captureLegacyApi;
	ArrayList						masterRequests;
	HashMap							masterResponses;
	HashMap							masterIndices;
	HashMap							masterRequestCookies;
	
	HashMap							masterCookies;
	
	/**
	 *	Empty constructor.
	 *
	 *	@param to_proxy		Are all requests to be sent to a proxy.
	 *	@param proxy_name	The name of the proxy.
	 *	@param proxy_port	The port of the proxy.
	 */
	public LogManager(boolean 		to_proxy,
					  String 		proxy_name,
					  String 		proxy_port,
					  boolean		log_http_requests_mode,
					  String 		debugDir,
					  String []		removees,
					  boolean		debugImages,
					  boolean		captureLegacyApi)
	{
		this.m_forward_to_proxy = to_proxy;
		this.m_proxy_name = proxy_name;
		this.m_proxy_port = proxy_port;
		m_log_http_requests_mode = log_http_requests_mode;
		this.debugDir = debugDir;
		this.removees = new String[0];	// Functionality to not log specified resource types is turned off 
		//this.removees = removees;
		this.debugImages = debugImages;
		this.captureLegacyApi = captureLegacyApi;

		if(m_log_http_requests_mode)
		{
			m_sniff_share = (SniffShare)new HTTPSniffShare();
		}

		this.m_empty_object_list = new ArrayList();
		this.m_keys_list = new ArrayList();

		m_http_request_handle = getKey();
		m_http_response_handle = getKey();
		
	}//constructor.

	public LogManager(boolean 		to_proxy,
					  String 		proxy_name,
					  String 		proxy_port,
					  boolean		log_http_requests_mode,
					  String		debugDir,
					  String []		removees,
					  boolean		debugImages,
					  boolean		captureLegacyApi,
					  SniffShare	sniffy)
	{
		this(to_proxy, proxy_name, proxy_port, log_http_requests_mode, debugDir, removees, debugImages, captureLegacyApi);

		m_sniff_share = sniffy;
		m_oracle_forms_logging = true;
	}

	/**
	 *	This function will generate a unique 8 byte string key.
	 *
	 *	@return key		A unique 8 byte string key.
	 */
	private final synchronized String getKey()
	{
		for(;;)
		{
			//create an empty object that will be used to create a unique
			//handle string.

			Object temp_obj = new Object();

			this.m_empty_object_list.add(temp_obj);

			//need a unique 8 byte string.
			StringBuffer key = new StringBuffer((Integer.toHexString(System.identityHashCode(temp_obj))).toUpperCase());

	        if( ((int)key.length()) <= ((int)8) )
	        {
	        	//need to make it 8 bytes long
	        	//so make it up.
	            key.append("ABCDEF01");//$NON-NLS-1$
	        }//if.

	        key = new StringBuffer(key.substring(0, 8));

	        //check the key is unique.
	        if(!this.m_keys_list.contains(key.toString()))
	        {
	        	//yes. unique key.

	        	//add to list.
	        	this.m_keys_list.add(key.toString());

	        	//return it.
	        	return (key.toString());
	        }//if.

	        //no!! key is not unique. this should not happen.
	        //try again.
		}//for.

	}//function.


	/**
	 *	Setup the connection to sniffshare.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final synchronized void startup()throws HttpCollatorException
	{
		if(m_log_http_requests_mode)
		{
			try
			{
				if(!m_oracle_forms_logging)
				{
					m_sniff_share.startup();
				}

				//
				//now write the "httpCreateClient" call.
				//
				HTTPInterceptByteArrayOutputStream ins = new HTTPInterceptByteArrayOutputStream();
				HTTPInterceptByteArrayOutputStream outs = new HTTPInterceptByteArrayOutputStream();

				//ins.

				//outs.
				outs.writeOpaque(this.m_client_handle); //Http Client.

				//send the data.
				int ident = this.m_sniff_share.serviceRequested("httpCreateClient", "", (HTTPInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
				this.m_sniff_share.serviceResponded(ident, 0, (HTTPInterceptByteArrayOutputStream)outs);

				//some cleanup.
				ins.close();
				outs.close();

				//Now write the "httpSetErrorReportingLevel" Scapa API call.
				HTTPInterceptByteArrayOutputStream ins_4 = new HTTPInterceptByteArrayOutputStream();
				HTTPInterceptByteArrayOutputStream outs_4 = new HTTPInterceptByteArrayOutputStream();

				//ins.
				ins_4.writeOpaque(m_client_handle); //Http Client.
				ins_4.writeInt(0);//Error reporting level.

				//outs.

				//send the data.
				int ident_4 = m_sniff_share.serviceRequested("httpSetErrorReportingLevel", "", //$NON-NLS-1$
															 (HTTPInterceptByteArrayOutputStream)ins_4);
				m_sniff_share.serviceResponded(ident_4,
											   0,
											   (HTTPInterceptByteArrayOutputStream)outs_4);

				//some cleanup.
				ins_4.close();
				outs_4.close();
				
				
		        ins = new HTTPInterceptByteArrayOutputStream();
				outs = new HTTPInterceptByteArrayOutputStream();

				ins.writeOpaque(m_client_handle);
				ins.writeString("-1");
				ins.writeBoolean(false);
				ins.writeString("");
				ins.writeBoolean(false);
				ins.writeBoolean(false);
				ins.writeBoolean(false);
				ins.writeBoolean(true);
				ins.writeBoolean(false);
				ins.writeBoolean(true);
				ins.writeBoolean(false);
				ins.writeInt(256);
				
				ident = this.m_sniff_share.serviceRequested("httpSetErrorReportingDetail", "", (HTTPInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
				this.m_sniff_share.serviceResponded(ident, 0, (HTTPInterceptByteArrayOutputStream)outs, 0);
				
				ins.close();
				outs.close();


				//
				//now write the "httpSetProxy" call.
				//
				if(this.m_forward_to_proxy)
				{
					HTTPInterceptByteArrayOutputStream ins2 = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs2 = new HTTPInterceptByteArrayOutputStream();

					//ins.
					ins2.writeOpaque(this.m_client_handle); //Http Client.
					ins2.writeString(this.m_proxy_name); //Proxy name.
					ins2.writeString(this.m_proxy_port); //Proxy port.

					//outs.

					//send the data.
					int ident2 = this.m_sniff_share.serviceRequested("httpSetProxy", "", (HTTPInterceptByteArrayOutputStream)ins2);//$NON-NLS-1$
					this.m_sniff_share.serviceResponded(ident2, 0, (HTTPInterceptByteArrayOutputStream)outs2);

					//some cleanup.
					ins2.close();
					outs2.close();
				}//if.

				if(m_oracle_forms_logging)
				{
				//////////
					HTTPInterceptByteArrayOutputStream ins_5 = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs_5 = new HTTPInterceptByteArrayOutputStream();
					ins_5.writeOpaque(m_oracle_forms_client_handle);
					ins_5.writeBoolean(true);
					int ident_5 = m_sniff_share.serviceRequested("endMainLoopOnFirstFailOF", "", //$NON-NLS-1$
															  	 (HTTPInterceptByteArrayOutputStream)ins_5);
					m_sniff_share.serviceResponded(ident_5,
												  0,
												  (HTTPInterceptByteArrayOutputStream)outs_5);
					ins_5.close();
					outs_5.close();
				//////////

					//
					//now write the "startLoop" call.
					//
					HTTPInterceptByteArrayOutputStream ins_3 = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs_3 = new HTTPInterceptByteArrayOutputStream();

					//ins.

					//Oracle Forms Client.
					ins_3.writeOpaque(m_oracle_forms_client_handle);

					//outs.

					//send the data.
					int ident_3 = m_sniff_share.serviceRequested("startOracleFormsLoop", "", //$NON-NLS-1$
															  	(HTTPInterceptByteArrayOutputStream)ins_3);
					m_sniff_share.serviceResponded(ident_3,
												  0,
												  (HTTPInterceptByteArrayOutputStream)outs_3);

					//some cleanup.
					ins_3.close();
					outs_3.close();
				}
				
				masterCookies = new HashMap();
				
				if (debugDir != null)
				{
					masterRequests = new ArrayList();
					masterResponses = new HashMap();
					masterRequestCookies = new HashMap();
					masterIndices = new HashMap();
					
					running = true;
					
					(new Thread(new MasterLogger())).start();
				}
			}
			catch(IOException ioe)
			{
				throw (new HttpCollatorException(ioe));
			}
			catch(SniffShareException sse)
			{
				throw (new HttpCollatorException(sse));
			}
		}
	}


	/**
	 *	Cleanup the connection to sniffshare.
	 *
	 *	@throws HttpCollatorException		Error!
	 */
	public final synchronized void cleanup()throws HttpCollatorException
	{
		if(m_log_http_requests_mode)
		{
			try
			{
				running = false;
				
				// Wait for logging thread to log all outstanding requests 
				while(masterRequests != null && masterRequests.size() > 0)
				{
					try
					{
						Thread.sleep(500);
					}
					catch (Exception e){}
				}
					
				if (captureLegacyApi)
			    {
			        // Write the 'httpCleanup' call.
					HTTPInterceptByteArrayOutputStream ins = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs = new HTTPInterceptByteArrayOutputStream();
	
					// Ins.
					ins.writeOpaque(m_client_handle); //Http Client.
	
					// Outs.					
	
					// Send the data.
					int ident = m_sniff_share.serviceRequested("httpCleanup", "", (HTTPInterceptByteArrayOutputStream)ins); //$NON-NLS-1$
					m_sniff_share.serviceResponded(ident, 0, (HTTPInterceptByteArrayOutputStream)outs);
	
					// Some cleanup.
					ins.close();
					outs.close();
			    }
			    
				//write the "httpDestroyClient" call.
				HTTPInterceptByteArrayOutputStream ins = new HTTPInterceptByteArrayOutputStream();
				HTTPInterceptByteArrayOutputStream outs = new HTTPInterceptByteArrayOutputStream();

				//ins.
				ins.writeOpaque(this.m_client_handle); //Http Client.

				//outs.
				outs.writeOpaque("00000000");//Http Client. //$NON-NLS-1$

				//send the data.
				int ident = this.m_sniff_share.serviceRequested("httpDestroyClient", "", (HTTPInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
				this.m_sniff_share.serviceResponded(ident, 0, (HTTPInterceptByteArrayOutputStream)outs);

				//some cleanup.
				ins.close();
				outs.close();

				m_sniff_share.cleanup();
			}
			catch(IOException ioe)
			{
				throw (new HttpCollatorException(ioe));
			}
			catch(SniffShareException sse)
			{
				throw (new HttpCollatorException(sse));
			}
		}
		
		m_sniff_share = null;

	}//function.


	/**
	 *	Log the HTTP request via sniffshare.
	 *
	 *	@param http_request					The HTTP request object.
	 *	@throws HttpCollatorException		Error!
	 */
	public final synchronized void logHttpRequest(final HttpRequest http_request, final HashMap	map) throws HttpCollatorException
	{
		if(m_log_http_requests_mode)
		{
			try
			{
				//
				//write the "httpCreateRequest" call.
				//

				//prepare the data to write.

		        //generate a key.
		        String host = http_request.getHost();
		        String port = http_request.getPort();
		        String method = http_request.getHttpMethod().getMethod();
		        String resource = http_request.getHttpMethod().getOriginalResource();
		        String version = http_request.getHttpMethod().getHttpVersion();
		        String headers = "";//$NON-NLS-1$
		        StringBuffer cookies = new StringBuffer();
		        boolean ssl_mode = http_request.getSSLMode();
		        ArrayList headers_list = http_request.getHeaders();
		        HttpHeader header_obj = null;
	//	        boolean unclassified_binary_data_body = false;

		        for(int a=0; (((int)a)<((int)headers_list.size())); ++a)
		        {
		        	header_obj = (HttpHeader)headers_list.get(a);

		        	if(header_obj.getOriginalName().equalsIgnoreCase("Cookie"))//$NON-NLS-1$
		        	{
		        		cookies.append(header_obj.getOriginalValue());

		        		//remove whitespace at end of cookie string.
			        	while(cookies.toString().endsWith(" "))//$NON-NLS-1$
			        	{
			        		//drop the "".
			        		cookies = new StringBuffer(cookies.substring(0, (cookies.length()-1)));
			        	}//while.

				        //if it ends with ","
			        	if(cookies.toString().endsWith(","))//$NON-NLS-1$
			        	{
			        		//drop the ",".
			        		cookies = new StringBuffer(cookies.substring(0, (cookies.length()-1)));
			        	}//if.

		        		if(!cookies.toString().endsWith(";"))//$NON-NLS-1$
				        {
				        	//add "; " to end of cookie string.
				        	cookies.append("; ");//$NON-NLS-1$
				        }//if.
		        	}
		        	else
		        	{
		        		//place in "headers argument".
		        		headers += header_obj.getName()+": "+header_obj.getValue()+"\r\n";//$NON-NLS-1$ //$NON-NLS-2$
		        	}//if/else.
		        }//for.

		        //tidy up the cookies argument.
		        if(cookies.toString().endsWith("; "))//$NON-NLS-1$
		        {
		        	//drop the '; ' from the end of the cookies string.
		        	cookies = new StringBuffer(cookies.substring(0, (cookies.length()-2)));
		        }//if.
		        //drop any whitespace at the end of the string.
		        while(cookies.toString().endsWith(" "))//$NON-NLS-1$
		        {
		        	//drop the whitespace.
		        	cookies = new StringBuffer(cookies.substring(0, (cookies.length()-1)));
		        }//while.
		        //drop the ',' or ';'.
		        if(cookies.toString().endsWith(",") || cookies.toString().endsWith(";"))//$NON-NLS-1$ //$NON-NLS-2$
		        {
		        	//drop the ',' or ';'.
		        	cookies = new StringBuffer(cookies.substring(0, (cookies.length()-1)));
		        }//if.

		        String body = http_request.getHttpBody().getBody();
	/*
		        if(body != null)
		        {
					if(body.length() > 0)
					{
				        if(unclassified_binary_data_body)
				        {
				        	StringBuffer buffy = new StringBuffer();

				        	buffy.append("__BINARY_DATA__");

				        	for(int a=0; a<body.length(); ++a)
				        	{
				        		int num = (int)body.charAt(a);

				        		buffy.append(String.valueOf(num));

				        		if( (a+1) < (body.length()) )
				        		{
				        			buffy.append("*");
				        		}
				        	}

				        	body = buffy.toString();
				        }
					}
		        }
	*/
				int myIndex = ++transactionCount;

				if (masterRequests != null && masterIndices != null)
				{
					masterRequests.add(http_request);
					
					masterIndices.put(http_request, new Integer(myIndex));
				}
				
				if (map.size() > 0)
				{
					HashMap setCookies = new HashMap();

					Iterator itchy = map.keySet().iterator();
					
					while(itchy.hasNext())
					{					    
						String key = (String)itchy.next();
						String val = (String)map.get(key);
						
						if(masterCookies.get(key) == null)
						{
							masterCookies.put(key, val);
							setCookies.put(key, val);
						}
						else
						{
							if (!masterCookies.get(key).equals(map.get(key)))
							{
								masterCookies.remove(key);
								masterCookies.put(key, val);
								setCookies.put(key, val);
							}
						}
					}
					
					if (setCookies.size() > 0 && masterRequestCookies != null)
						masterRequestCookies.put(http_request, setCookies);
					
					itchy = setCookies.keySet().iterator();
					
					while (itchy.hasNext())
					{
						String key = (String)itchy.next();
						String val = (String)map.get(key);
						
						HTTPInterceptByteArrayOutputStream insX = new HTTPInterceptByteArrayOutputStream();
						HTTPInterceptByteArrayOutputStream outsX = new HTTPInterceptByteArrayOutputStream();
						insX.writeOpaque(m_client_handle);
						insX.writeString(host);
						insX.writeString("");
						insX.writeString(key);
						insX.writeString(val);
						int identX = m_sniff_share.serviceRequested("httpSetCookie", host, (HTTPInterceptByteArrayOutputStream)insX, myIndex);
						m_sniff_share.serviceResponded(identX, 0, (HTTPInterceptByteArrayOutputStream)outsX, myIndex);
						
						insX.close();
						outsX.close();
						
						//System.out.println("Cookie Changed:[" + key + "][" + val + "]");
					}
				}
				
				if (!captureLegacyApi && (method.trim().equalsIgnoreCase("GET") || method.trim().equalsIgnoreCase("POST")))
				{
			        HTTPInterceptByteArrayOutputStream ins = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs = new HTTPInterceptByteArrayOutputStream();

					String desc = "" + pad(myIndex);
					ins.writeOpaque(m_client_handle);
					ins.writeString(desc);
					ins.writeString(host);
					ins.writeString(port);
					ins.writeString(resource);
					ins.writeString(headers);
					if (method.trim().equalsIgnoreCase("POST"))
						ins.writeString(body);
					ins.writeString(version);
					ins.writeBoolean(ssl_mode);
					
					//outs.writeOpaque(m_http_response_handle);
					
					int ident = this.m_sniff_share.serviceRequested(method.trim().equalsIgnoreCase("GET") ? "httpGET" : "httpPOST", desc + ", " + host, (HTTPInterceptByteArrayOutputStream)ins, myIndex);//$NON-NLS-1$
					this.m_sniff_share.serviceResponded(ident, 0, (HTTPInterceptByteArrayOutputStream)outs, 0);
					
					ins.close();
					outs.close();
				}
				else
				{
			        HTTPInterceptByteArrayOutputStream ins = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs = new HTTPInterceptByteArrayOutputStream();
	
					//ins.
					ins.writeOpaque(this.m_client_handle); //Http Client.
					ins.writeString(host); //Host name.
					ins.writeString(port); //Port number.
					ins.writeString(method); //Method.
					ins.writeString(resource); //Resource.
					//ins.writeString(cookies.toString()); //Cookies.
					ins.writeString(""); // Cookies
					ins.writeString(headers); //Headers.
					ins.writeString(body); //Content.
					ins.writeString(version); //Http version.
	
					//outs.
					outs.writeOpaque(m_http_request_handle);//Http request.
					
					int ident = this.m_sniff_share.serviceRequested("httpCreateRequest", host, (HTTPInterceptByteArrayOutputStream)ins, myIndex);//$NON-NLS-1$
					this.m_sniff_share.serviceResponded(ident, 0, (HTTPInterceptByteArrayOutputStream)outs, myIndex);
					
					//some cleanup.
					ins.close();
					outs.close();
					
					/////////////////////////////////////////
					/*
					if(map.size() > 0)
					{
						Iterator itchy = map.keySet().iterator();
						String key = null;
						
						while(itchy.hasNext())
						{					    
							key = (String)itchy.next();												
							HTTPInterceptByteArrayOutputStream insX = new HTTPInterceptByteArrayOutputStream();
							HTTPInterceptByteArrayOutputStream outsX = new HTTPInterceptByteArrayOutputStream();
							insX.writeOpaque(m_http_request_handle);
							insX.writeString(key);
							insX.writeString(((String)map.get(key)));
							int identX = m_sniff_share.serviceRequested("httpAddManualCookie",//$NON-NLS-1$
																	   (HTTPInterceptByteArrayOutputStream)insX, myIndex);
							m_sniff_share.serviceResponded(identX,
														   0,
														   (HTTPInterceptByteArrayOutputStream)outsX, myIndex);
							insX.close();
							outsX.close();
						}
					}
					*/
					/////////////////////////////////////////
	
					//
					//write the "httpRunRequest" call.
					//
					HTTPInterceptByteArrayOutputStream ins_2 = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs_2 = new HTTPInterceptByteArrayOutputStream();
	
					//ins.
					ins_2.writeOpaque(m_http_request_handle); //Http request.
					ins_2.writeBoolean(ssl_mode); //Use SSL.
	
					//send the data.
					int ident_2 = this.m_sniff_share.serviceRequested("httpRunRequest", host, (HTTPInterceptByteArrayOutputStream)ins_2, myIndex);//$NON-NLS-1$
					this.m_sniff_share.serviceResponded(ident_2, 0, (HTTPInterceptByteArrayOutputStream)outs_2, myIndex);
	
					//some cleanup.
					ins_2.close();
					outs_2.close();
	
	
					//
					//write the "httpDestroyRequest" call.
					//
					HTTPInterceptByteArrayOutputStream ins_3 = new HTTPInterceptByteArrayOutputStream();
					HTTPInterceptByteArrayOutputStream outs_3 = new HTTPInterceptByteArrayOutputStream();
	
					//ins.
					ins_3.writeOpaque(m_http_request_handle); //Http request.
	
					//outs.
					outs_3.writeOpaque("00000000"); //Http Client. //$NON-NLS-1$
	
					//send the data.
					int ident_3 = this.m_sniff_share.serviceRequested("httpDestroyRequest", host, (HTTPInterceptByteArrayOutputStream)ins_3, myIndex);//$NON-NLS-1$
					this.m_sniff_share.serviceResponded(ident_3, 0, (HTTPInterceptByteArrayOutputStream)outs_3, myIndex);
	
					//some cleanup.
					ins_3.close();
					outs_3.close();
				}
			}
			catch(IOException ioe)
			{
				throw (new HttpCollatorException(ioe));
			}
			catch(SniffShareException sse)
			{
				throw (new HttpCollatorException(sse));
			}
		}
	}
	
	public synchronized void logHttpResponse(HttpResponse response, HttpRequest request, boolean success)
	{
		if (masterResponses != null)
			masterResponses.put(request, response);
	}
	
	class MasterLogger implements Runnable
	{
		OutputStream masterTrace;
		OutputStream plainTextTrace;
		OutputStream remedyBackChannelTrace;
		
		HttpRequest lastMasterRequest, lastPlainTextRequest, lastRemedyBackChannelRequest;
		
		public void run()
		{
			try
			{
				while(running)
				{
					processRequests(); // while 'running' remains true, processRequests() will only process requests up to the earliest request which doesn't yet have a response
					Thread.sleep(1000);
				}
				processRequests(); // when 'running' becomes false, processRequests() will process all outstanding requests
				
				if (masterTrace != null)
					masterTrace.close();
				
				if (plainTextTrace != null)
					plainTextTrace.close();
				
				if (remedyBackChannelTrace != null)
					remedyBackChannelTrace.close();
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		private void processRequests()
		{
			try
			{
				HttpRequest request = (HttpRequest)masterRequests.get(0);
				HttpResponse response = (HttpResponse)masterResponses.get(request);
				int index = ((Integer)masterIndices.get(request)).intValue();
				HashMap cookies = (HashMap)masterRequestCookies.get(request);
				
				while (response != null || !running)
				{
					debugToMasterLog(response, request, index, cookies);
					
					synchronized(this)
					{
						masterResponses.remove(request);
						masterRequests.remove(request);
						masterIndices.remove(request);
						masterRequestCookies.remove(request);
					}
					
					request = (HttpRequest)masterRequests.get(0);
					response = (HttpResponse)masterResponses.get(request);
					index = ((Integer)masterIndices.get(request)).intValue();
					cookies = (HashMap)masterRequestCookies.get(request);
				}
			}
			catch(Throwable t){}
		}
		
		public void debugToMasterLog(HttpResponse response, HttpRequest request, int index, HashMap cookies)
		{
			try
			{
				if (removees.length > 0)
				{
					String resource = request.getHttpMethod().getResource();
					
					int qIndex = request.getHttpMethod().getResource().indexOf("?");
					if (qIndex > 0)
						resource = resource.substring(0, qIndex);
	
					for (int i=0; i<removees.length; i++)
						if (resource.endsWith(removees[i]))
							return;
				}

				logRequest(request, response, index);	// Creates a pair of files for each request/response.
				
				logRequestToMasterLog(request, response, index);	// Creates a request/response record in the all_transactions log
				
				if (response != null && response.getHttpResponseLine().getStatus().equals("304"))
					return; // Ignore all 304s
				
				if (response != null && response.getHeader("Content-Type") != null)
				{
					if (response.getHeader("Content-Type") != null)
					{
						String value = response.getHeader("Content-Type").getValue();
						
						if (value != null && (value.startsWith("text/plain") || value.startsWith("text/html")))
							logRequestToRemedyLog(request, response, index);	// Creates a request/response record in the plain_text_transactions log
					}
				}
				
				if (request.getHttpMethod().getResource().contains("/BackChannel"))
					logRequestToBackChannelLog(request, response, index, cookies);	// Creates a request/response record in the remedy_backchannel_transactions log
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		private void logRequest(HttpRequest request, HttpResponse response, int index)
		{
			try
			{
				OutputStream log = new FileOutputStream(new File(getTransactionLogFilePath(debugDir, request, index)), false);
				
				trace(request.getDisplayString(), log);
				
				trace(request.getHttpMethod().getMethod() + " " + request.getHttpMethod().getResource(), log);
				trace("", log);
				
				ArrayList headers = request.getHeaders();
				if (headers.size() > 0)
				{
					for (int i=0; i<headers.size(); i++)
					{
						HttpHeader header = (HttpHeader)headers.get(i);
						trace(header.getName() + ": " + header.getValue(), log);
					}
					trace("", log);
				}
				
				if (request.getHttpBody().getBody().length() > 0)
				{
					trace("Body:" + request.getHttpBody().getBody(), log);
					trace("", log);
				}
				
				trace("", log);

				if (response != null)
				{
					trace(response.getDisplayString(), log);
					
					trace(response.getHTTPStatusString(), log);
					trace("", log);
					
					headers = response.getHeaders();
					if (headers != null && headers.size() > 0)
					{
						for (int i=0; i<headers.size(); i++)
						{
							HttpHeader header = (HttpHeader)headers.get(i);
							trace(header.getName() + ": " + header.getValue(), log);
						}
						trace("", log);
					}
					
					if (response.getHttpBody() != null)
					{
						String body = response.getHttpBody().getBody();
						
						if (body != null && body.length() > 0)
						{
							boolean isImage = false;
							
							if (response.getHeader("Content-Type") != null)
							{
								String value = response.getHeader("Content-Type").getValue();
								
								if (value != null && value.startsWith("image/"))
									isImage = true;
							}
							
							if (debugImages || !isImage)
							{
								String [] type = getContentType(response);
								
								OutputStream result = new FileOutputStream(new File(getTransactionResultFilePath(debugDir, request, index, type[1])), false);
								result.write(body.getBytes());
								result.close();
								
								trace("Body: " + getTransactionResultFileName(request, index, type[1]), log);
							}
							else
								trace("Body: not logged ('Debug Images' = false)", log);
						}
						else
							trace("Body: empty", log);
					}
					else
						trace("Body: none", log);
					
			
					if (response.getTrailerString() != null && response.getTrailerString().length() > 0)
					{
						trace("Trailer:" + response.getTrailerString(), log);
						trace("", log);
					}
				}
				else
				{
					trace("<-- Response not available. Capture was terminated before a response was received.", log);
					trace("", log);
				}
				
				log.close();
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		private void logResponse(HttpResponse response, int index)
		{
			try
			{
				OutputStream responseLog = new FileOutputStream(new File(getTransactionLogFilePath(debugDir, response, index)), false);
				
				trace(response.getDisplayString(), responseLog);
				trace(response.getHTTPResponseString(), responseLog);
				trace(true ? response.getBS() : response.getHttpBody().getBody() + "]", responseLog);
				trace(true ? response.getTS() : response.getTrailerString() + "]", responseLog);
				
				responseLog.close();
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		private void trace(String str, OutputStream stream)
		{
			try
			{
				stream.write((str + "\r\n").getBytes());
				stream.flush();
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		private void logRequestToMasterLog(HttpRequest request, HttpResponse response, int index)
		{
			try
			{
				if (request != null)
				{	
					if (masterTrace == null)
						masterTrace = new FileOutputStream(new File(debugDir + "\\00000_1_all_transactions.txt"), true);
					
					if (lastMasterRequest == null || !request.getHost().equalsIgnoreCase(lastMasterRequest.getHost()))
					{
						trace("Server:[" + request.getHost() + "]", masterTrace);
						trace("", masterTrace);
					}
					lastMasterRequest = request;
					
					trace(getTransactionLogFileName(request, index), masterTrace);
					
					String resource = URLDecoder.decode(request.getHttpMethod().getResource(), "UTF-8");

					trace(request.getHttpMethod().getMethod() + " " + resource, masterTrace);
						
					if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
						trace("Request Body:[" + decode(request.getHttpBody().getBody(), request) + "]", masterTrace);
					
					if (response != null)
					{
						if (response.getHeader("Content-Type") == null)
							trace("Response Status:[" + response.getHTTPStatusString() + "]", masterTrace);
						else
							trace("Response Status:[" + response.getHTTPStatusString() + "]; Content-Type:[" + response.getHeader("Content-Type").getValue() + "]", masterTrace);
												
						if (response.redirected())
							trace("Response Header:[" + response.getHeader("Location").getName() + ": " + response.getHeader("Location").getValue() + "]", masterTrace);
					}
					else
						trace("Response not available. Capture was terminated before a response was received.", masterTrace);
						
					trace("", masterTrace);
				}
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		}

		private void logRequestToRemedyLog(HttpRequest request, HttpResponse response, int index)
		{
			try
			{
				if (request != null)
				{	
					if (plainTextTrace == null)
						plainTextTrace = new FileOutputStream(new File(debugDir + "\\00000_2_all_plaintext_transactions.txt"), true);					
					
					if (lastPlainTextRequest == null || !request.getHost().equalsIgnoreCase(lastPlainTextRequest.getHost()))
					{
						trace("Server:[" + request.getHost() + "]", plainTextTrace);
						trace("", plainTextTrace);
					}
					lastPlainTextRequest = request;
					
					trace(pad(index), plainTextTrace);
					
					String resource = URLDecoder.decode(request.getHttpMethod().getResource(), "UTF-8");
					
					trace(request.getHttpMethod().getMethod() + " " + resource, plainTextTrace);
					
					if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
						trace("Request Body:[" + decode(request.getHttpBody().getBody(), request) + "]", plainTextTrace);
					
					if (response != null)
					{
						trace("Response Status:[" + response.getHTTPStatusString() + "]", plainTextTrace);
						
						if (response.redirected())
							trace("Response Header:[" + response.getHeader("Location").getName() + ": " + response.getHeader("Location").getValue() + "]", plainTextTrace);
					}
					else
						trace("Response not available. Capture was terminated before a response was received.", plainTextTrace);
						
					trace("", plainTextTrace);
				}
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		
		}

		private void logRequestToBackChannelLog(HttpRequest request, HttpResponse response, int index, HashMap cookies)
		{
			try
			{
				if (request != null)
				{	
					if (remedyBackChannelTrace == null)
						remedyBackChannelTrace = new FileOutputStream(new File(debugDir + "\\00000_3_all_remedy_backchannel_transactions.txt"), true);
					
					if (lastRemedyBackChannelRequest == null || !request.getHost().equalsIgnoreCase(lastRemedyBackChannelRequest.getHost()))
					{
						trace("Server:[" + request.getHost() + "]", remedyBackChannelTrace);
						trace("", remedyBackChannelTrace);
					}
					lastRemedyBackChannelRequest = request;
					
					if (cookies != null && cookies.size() > 0)
					{
						Iterator itchy = cookies.keySet().iterator();
						
						while(itchy.hasNext())
						{					    
							String key = (String)itchy.next();
							String val = (String)cookies.get(key);
							
							trace("Cookie:[" + key + "=" + URLDecoder.decode(val, "UTF-8") + "]", remedyBackChannelTrace);
						}
						
						trace("", remedyBackChannelTrace);
					}
					
					trace(pad(index), remedyBackChannelTrace);
					
					String resource = URLDecoder.decode(request.getHttpMethod().getResource(), "UTF-8");
					
					//resource = "/RemedyOnDemandDemo/BackChannel/?param=283/GetEntryList/7/onbmc-s13/HPD:Help Desk18/Best Practice View7/onbmc-s19/AST:BusinessService0/29/4\1\\99\303497300\1\400129200\13/1/9/30349730035/1/30/RE005056B551A0uulgSwonj7IAVJAB5/1/1/45/1/1/01/01/21/379/7/9/2400010029/2400010039/2000000039/2000000049/2000000059/2000000209/400129200";
					//resource = "/RemedyOnDemandDemo/BackChannel/?param=407/GetEntryList/7/onbmc-s13/HPD:Help Desk18/Best Practice View7/onbmc-s22/HPD:CFG-Prioritization0/150/1\1\1\2\4\1\1\1000000001\\99\1000000001\4\1\1\1000000001\2\4\10\\- Global -\4\1\1\1000000163\\99\1000000163\4\1\1\1000000162\\99\1000000162\4\1\1\7\2\6\1\41/3/10/100000000110/100000016310/100000016243/3/1/ 22/4000 4-Minor/Localized10/4000 4-Low11/3/1/41/61/611/3/1/01/01/01/01/21/328/2/10/100000016910/1000000164";
					//resource = "/RemedyOnDemandDemo/BackChannel/?param=70/GetFieldDefaults/7/onbmc-s25/SRS:ServiceRequestConsole13/1/9/301550900";
					
					if (resource.indexOf("/BackChannel") >= 0)
					{
						trace(request.getHttpMethod().getMethod(), remedyBackChannelTrace);
						
						if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
						{
							if (!resource.endsWith("/BackChannel/"))
								trace(splitRemedyBackChannelResource(resource, "\r\n"), remedyBackChannelTrace);
								
							trace(splitRemedyBackChannelRequestString(decode(request.getHttpBody().getBody(), request), "\r\n"), remedyBackChannelTrace);
						}
						else
						{
							trace(splitRemedyBackChannelResource(resource, "\r\n"), remedyBackChannelTrace);
						}
					}
					else
					{
						trace(request.getHttpMethod().getMethod() + " " + resource, remedyBackChannelTrace);

						if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
							trace("Request Body:[" + decode(request.getHttpBody().getBody(), request) + "]", remedyBackChannelTrace);
					}
						
					if (response != null)
					{
						trace("Response Status:[" + response.getHTTPStatusString() + "]", remedyBackChannelTrace);
						
						if (response.redirected())
							trace("Response Location:[" + response.getHeader("Location").getValue() + "]", remedyBackChannelTrace);
						
						if (resource.indexOf("/BackChannel") >= 0)
						{
							String responseBody = decode(response.getHttpBody().getBody(), response);
							
							boolean getTableEntryList = false;
							if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
								getTableEntryList = request.getHttpBody().getBody().indexOf("/GetTableEntryList/") >= 0 || request.getHttpBody().getBody().indexOf("/GetQBETableEntryList/") >= 0;
							else
								getTableEntryList = resource.indexOf("/GetTableEntryList/") >= 0 || request.getHttpBody().getBody().indexOf("/GetQBETableEntryList/") >= 0;
								
							if (getTableEntryList)
							{
								/*
								boolean done = false;
								
								int myIndex = responseBody.indexOf(",idmap:{");
								
								if (myIndex >= 0)
								{
									responseBody = responseBody.substring(myIndex + 1);
									
									myIndex = responseBody.indexOf("},");
									
									if (myIndex >= 0)
									{
										String idmap = responseBody.substring(0, myIndex + 1);
										
										String remainder = responseBody.substring(myIndex + 1);
										
										myIndex = remainder.indexOf(",n:");
										
										if (myIndex >= 0)
										{
											remainder = remainder.substring(myIndex + 1);
											
											myIndex = remainder.indexOf(",");
											
											if (myIndex >= 0)
											{
												String countString = remainder.substring(0, myIndex);
											
												trace("Response Summary:[" + countString + ", " + idmap + "]", remedyBackChannelTrace);
												
												done = true;
											}
										}
									}
								}
								
								if (!done)
									trace("Response Summary:[Error: failed to parse response body]", remedyBackChannelTrace);
								*/

								boolean done = false;
								
								String emptyResultMarker = "],r:[]";
								
								int myIndex = responseBody.indexOf(emptyResultMarker);
								
								if (myIndex >= 0)
								{
									trace("Response Summary:[empty result set]", remedyBackChannelTrace);
									done = true;
								}
								else
								{
									String resultSectionMarker = "],r:[";
									
									myIndex = responseBody.indexOf(resultSectionMarker);
									
									if (myIndex >= 0)
									{
										trace("Response Body :[" + responseBody.substring(0, myIndex + 2), remedyBackChannelTrace);
										responseBody = responseBody.substring(myIndex + 2);
										
										myIndex = responseBody.indexOf("{i:\"");
										
										while(myIndex >= 0)
										{
											if (myIndex == 0)
												myIndex = responseBody.indexOf("{i:\"", 1);
											else
											{
												trace(responseBody.substring(0, myIndex), remedyBackChannelTrace);
											
												responseBody = responseBody.substring(myIndex);
										
												myIndex = responseBody.indexOf("{i:\"");
											}
										}
										
										myIndex = responseBody.indexOf("],idmap:{");
										
										if (myIndex > 0)
										{
											trace(responseBody.substring(0, myIndex + 2), remedyBackChannelTrace);
											responseBody = responseBody.substring(myIndex + 2);
											
											myIndex = responseBody.indexOf("},q:\"");
											
											if (myIndex > 0)
											{
												trace(responseBody.substring(0, myIndex + 2), remedyBackChannelTrace);
												responseBody = responseBody.substring(myIndex + 2);
												
												trace(responseBody + "]", remedyBackChannelTrace);
												
												done = true;
											}
										}
										
										if (!done)
											trace(responseBody + "]", remedyBackChannelTrace);
									}
									else
										trace("Response Body :[" + responseBody + "]", remedyBackChannelTrace);
								}
								
								if (!done)
									trace("Response Summary:[Error: failed to parse response body]", remedyBackChannelTrace);
							}
							else
								trace("Response Body:[" + responseBody + "]", remedyBackChannelTrace);
						}
					}
					else
						trace("Response not available. Capture was terminated before a response was received.", remedyBackChannelTrace);
						
					trace("", remedyBackChannelTrace);
				}
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
			
		}
	}
	
	public String getTransactionLogFilePath(String parent, HttpTransaction transaction, int index)
	{
		return parent + "\\" + getTransactionLogFileName(transaction, index);
	}
	
	public String getTransactionResultFilePath(String parent, HttpTransaction transaction, int index, String extension)
	{
		return parent + "\\" + getTransactionResultFileName(transaction, index, extension);
	}

	private String getTransactionLogFileName(HttpTransaction transaction, int index)
	{
		return pad(index) + "_C" + pad(transaction.getConnectionNumber()) + "_T" + pad(transaction.getTransactionNumber()) + "_" + transaction.getHost() + "_http.txt";
		//return pad(index) + "_con_" + transaction.getConnectionNumber() + "_trn_" + transaction.getTransactionNumber() + "_http.txt";
	}
	
	private String getTransactionResultFileName(HttpTransaction transaction, int index, String extension)
	{
		return pad(index) + "_C" + pad(transaction.getConnectionNumber()) + "_T" + pad(transaction.getTransactionNumber()) + "_" + transaction.getHost() + "_result." + extension + ".txt" ;
		//return pad(index) + "_con_" + transaction.getConnectionNumber() + "_trn_" + transaction.getTransactionNumber() + "_result." + extension;
	}

	private String decode(String part, HttpTransaction transaction)
	{
		String result = part;
		
		try
		{
			String [] type = getContentType(transaction);
			
			if (type[1].equalsIgnoreCase("x-www-form-urlencoded"))
			{
				try
				{
					result = URLDecoder.decode(part, type[2]);
				}
				catch (Throwable t)
				{
					System.out.println("HTTP Capture Debug Logging Error: URLDecoder Failure\nString:[" + part + "]\ncharset:[" + type[2] + "]\nException:[" + t.getMessage() + "]");
				}
			}
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
		
		return result;
	}
	
	private String[] getContentType(HttpTransaction transaction)
	{
		String [] result = new String[]{"text", "plain", "UTF-8"};
		
		String contentType = transaction.getHeader("Content-Type").getValue();
		
		if (contentType != null && contentType.trim().length() > 0)
		{
			int splitIndex = contentType.indexOf('/');
			
			if (splitIndex >= 0)
			{
				String type = contentType.substring(0, splitIndex).trim();
				contentType = contentType.substring(splitIndex + 1).trim();
				
				String charset = "UTF-8";
				String subType = contentType;
				
				splitIndex = contentType.indexOf(';');
				
				if (splitIndex >= 0)
				{
					subType = contentType.substring(0, splitIndex).trim();
					
					contentType = contentType.substring(splitIndex + 1).trim();
					
					splitIndex = charset.indexOf("charset=");
					
					if (splitIndex >= 0)
						charset = contentType.substring(splitIndex + "charset=".length()).trim();
				}
				
				result[0] = type;
				result[1] = subType;
				result[2] = charset;
			}
		}
		
		return result;
	}
	
	private String pad(long paddy)
	{
		String padStr = "" + paddy;
		while (padStr.length() < 5)
			padStr = "0" + padStr;
		
		return padStr;
	}
	
	private String splitRemedyBackChannelResource(String resource, String lineSplitter)
	{
		String [] split = resource.split("/?param=");
		
		if (split.length == 2)
			return splitRemedyBackChannelRequestString(split[1], lineSplitter);
		
		return resource;
	}

	private String splitRemedyBackChannelRequestString(String backChannelRequest, String lineSplitter)
	{
		StringBuffer result = new StringBuffer();
		String  [] split = backChannelRequest.split("/", 2);
		
		while (split.length == 2)
		{
			String splitee = split[1];
			
			try
			{
				int size = Integer.parseInt(split[0]);
				
				if (size != splitee.length())
				{
					if (size == 0)
					{
						result.append(lineSplitter + "NULL");
					}
					else
					{
						result.append(lineSplitter + splitee.substring(0, size));
						splitee = splitee.substring(size);
					}
				}
			}
			catch (NumberFormatException e)
			{
				result.append(split[0]);
			}
			catch (Throwable t)
			{
				result.append(split[0] + "/" + split[1]);
				
				result.append(lineSplitter + "Scapa Error parsing BackChannel request: " + t.getClass().getName() + " - " + t.getMessage());
				
				splitee = "";
			}
			split = splitee.split("/", 2);
		}
		
		return result.toString();
	}
}