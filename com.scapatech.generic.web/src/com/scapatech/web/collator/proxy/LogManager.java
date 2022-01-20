package com.scapatech.web.collator.proxy;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.controller.mediator.collator.SniffShare;
import com.scapatech.controller.mediator.collator.SniffShareException;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.ScapaBoostException;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;
import com.scapatech.web.collator.WebInterceptByteArrayOutputStream;
import com.scapatech.web.collator.WebSniffShare;

public final class LogManager
{
	public static final String SCAPA_URLENC_START = "[SCAPA_URLENC]";
	public static final String SCAPA_URLENC_FINISH = "[/SCAPA_URLENC]";
	
	public static final String SCAPA_BASE64_START = "[SCAPA_BASE64]";
	public static final String SCAPA_BASE64_FINISH = "[/SCAPA_BASE64]";

	public static final String SCAPA_REDIRECT_START = "[SCAPA_REDIRECT]";
	public static final String SCAPA_REDIRECT_FINISH = "[/SCAPA_REDIRECT]";
	
	private static final String AFABCAFE = "AFABCAFE";
	
	private static final boolean FAKER = false;

	private static final boolean MARK_REDIRECTS = false;
	
	Logger logger;
	
	private boolean		running = false;
	private boolean 	capture = true;

	private SniffShare 	sniffShare = null;

	private boolean 	useProxy = false;
	private String 		proxyName = "";
	private String 		proxyPort = "";

	String []	removees = new String[0];
	String		debugDir;
	boolean		debugImages;
	boolean		captureBackchannelApi;
	boolean		autoUrlEncodeGETs;
	boolean		autoUrlEncodePOSTs;
	boolean		autoUrlEncodeCookies;
	boolean		autoUrlEncodeMinimal;
	boolean		gunzipResponses = true;

	ArrayList<WebRequest>				masterRequests;
	HashMap<WebRequest, WebResponse> 	masterResponses;
	HashMap<WebRequest, Integer>		masterIndices;
	
	HashMap<String, String>							masterCookies;
	HashMap<WebRequest, HashMap<String, String>>	masterRequestCookies;
	
	int	transactionCount;
	
	private HashMap <WebTransaction, Long> transactionTimestamps;
	
	ArrayList<Redirect> redirects = new ArrayList<Redirect>();
	
	public LogManager(Logger logger, boolean to_proxy, String proxy_name, String proxy_port, boolean log_http_requests_mode, String debugDir, String [] removees, boolean debugImages, boolean captureBackchannelApi, boolean autoUrlEncodeGETs, boolean autoUrlEncodePOSTs, boolean autoUrlEncodeCookies, boolean autoUrlEncodeMinimal, boolean gunzipResponses)
	{
		this.logger = logger;
		
		this.useProxy = to_proxy;
		this.proxyName = proxy_name;
		this.proxyPort = proxy_port;
		this.capture = log_http_requests_mode;
		this.debugDir = debugDir;
		this.removees = new String[0]; // turned off
		this.debugImages = debugImages;
		this.captureBackchannelApi = captureBackchannelApi;
		this.autoUrlEncodeGETs = autoUrlEncodeGETs;
		this.autoUrlEncodePOSTs = autoUrlEncodePOSTs;
		this.autoUrlEncodeCookies = autoUrlEncodeCookies;
		this.autoUrlEncodeMinimal = autoUrlEncodeMinimal;
		this.gunzipResponses = gunzipResponses;
		
		if (capture)
			sniffShare = new WebSniffShare();

		transactionTimestamps = new HashMap<WebTransaction, Long>();
	}
	
	public final synchronized void startup() throws WebCollatorException
	{
		if(capture)
		{
			try
			{
				sniffShare.startup();

				//
				//now write the "httpCreateClient" call.
				//
				WebInterceptByteArrayOutputStream ins = new WebInterceptByteArrayOutputStream();
				WebInterceptByteArrayOutputStream outs = new WebInterceptByteArrayOutputStream();

				//ins.

				//outs.
				outs.writeOpaque(AFABCAFE); //Http Client.

				//send the data.
				//logger.log(methodDesc, "Invoke SniffShare - " + "webCreateClient");
				int ident = this.sniffShare.serviceRequested("webCreateClient", "", (WebInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
				this.sniffShare.serviceResponded(ident, 0, (WebInterceptByteArrayOutputStream)outs);

				//some cleanup.
				ins.close();
				outs.close();

		        ins = new WebInterceptByteArrayOutputStream();
				outs = new WebInterceptByteArrayOutputStream();

				ins.writeOpaque(AFABCAFE);
				ins.writeInt(0);				
				ins.writeString("-1");
				ins.writeBoolean(true);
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
				ins.writeInt(0);
				
				ident = this.sniffShare.serviceRequested("webLogging", "", (WebInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
				this.sniffShare.serviceResponded(ident, 0, (WebInterceptByteArrayOutputStream)outs, 0);
				
				ins.close();
				outs.close();


				//
				//now write the "httpSetProxy" call.
				//
				if(this.useProxy)
				{
					WebInterceptByteArrayOutputStream ins2 = new WebInterceptByteArrayOutputStream();
					WebInterceptByteArrayOutputStream outs2 = new WebInterceptByteArrayOutputStream();

					//ins.
					ins2.writeOpaque(AFABCAFE); //Http Client.
					ins2.writeString(this.proxyName); //Proxy name.
					ins2.writeString(this.proxyPort); //Proxy port.

					//outs.

					//send the data.
					int ident2 = this.sniffShare.serviceRequested("webSetProxy", proxyName + ":" + proxyPort, (WebInterceptByteArrayOutputStream)ins2);//$NON-NLS-1$
					this.sniffShare.serviceResponded(ident2, 0, (WebInterceptByteArrayOutputStream)outs2);

					//some cleanup.
					ins2.close();
					outs2.close();
				}//if.
				
				masterCookies = new HashMap<String, String>();
				
				if (debugDir != null)
				{
					{
						WebInterceptByteArrayOutputStream ins2 = new WebInterceptByteArrayOutputStream();
						WebInterceptByteArrayOutputStream outs2 = new WebInterceptByteArrayOutputStream();

						//ins.
						ins2.writeOpaque(AFABCAFE); //Web Client.
						ins2.writeString(debugDir); //Debug Directory.

						//outs.

						//send the data.
						int ident2 = this.sniffShare.serviceRequested("webDebugDirectory", debugDir, (WebInterceptByteArrayOutputStream)ins2);//$NON-NLS-1$
						this.sniffShare.serviceResponded(ident2, 0, (WebInterceptByteArrayOutputStream)outs2);

						//some cleanup.
						ins2.close();
						outs2.close();
					}
					
					masterRequests = new ArrayList<WebRequest>();
					masterResponses = new HashMap<WebRequest, WebResponse>();
					masterRequestCookies = new HashMap<WebRequest, HashMap<String, String>>();
					masterIndices = new HashMap<WebRequest, Integer>();
					
					running = true;
					
					(new Thread(new ThreadGroup(MasterLogger.class.getSimpleName()), new MasterLogger())).start();
					
					if (FAKER)
						(new Thread(new ThreadGroup(Faker.class.getSimpleName()), new Faker(this, logger))).start();
				}
			}
			catch(IOException ioe)
			{
				throw (new WebCollatorException(ioe));
			}
			catch(SniffShareException sse)
			{
				throw (new WebCollatorException(sse));
			}
		}
	}
	
	/**
	 *	Log the HTTP request via sniffshare.
	 *
	 *	@param http_request					The HTTP request object.
	 *	@throws WebCollatorException		Error!
	 */
	public final synchronized void logHttpRequest(String methodDesc, Logger logger, final WebRequest http_request, final WebResponse httpResponse, final HashMap<String, String> map) throws WebCollatorException
	{
		methodDesc += "::" + getClass().getSimpleName() + ".logHttpRequest";
		
		if(capture)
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
		        boolean ssl_mode = http_request.isSecure();
		        ArrayList<WebHeader> headers_list = http_request.getHeaders();
		        WebHeader header_obj = null;

		        for(int a=0; (((int)a)<((int)headers_list.size())); ++a)
		        {
		        	header_obj = headers_list.get(a);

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
		        
				int myIndex = ++transactionCount;

				if (masterRequests != null && masterIndices != null)
				{
					masterRequests.add(http_request);
					
					masterIndices.put(http_request, new Integer(myIndex));
				}
				
				if (map.size() > 0)
				{
					HashMap<String, String> setCookies = new HashMap<String, String>();

					Iterator<String> itchy = map.keySet().iterator();
					
					while(itchy.hasNext())
					{					    
						String key = itchy.next();
						String val = map.get(key);
						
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
						String val = autoUrlEncodeCookies ? getDecodedQuery(methodDesc, logger, (String)map.get(key), null, false) : (String)map.get(key);
						
						WebInterceptByteArrayOutputStream insX = new WebInterceptByteArrayOutputStream();
						WebInterceptByteArrayOutputStream outsX = new WebInterceptByteArrayOutputStream();
						insX.writeOpaque(AFABCAFE);
						insX.writeString(host);
						insX.writeString("");
						insX.writeString(key);
						insX.writeString(val);
						insX.writeBoolean(autoUrlEncodeCookies);
						
						logger.log(methodDesc, "Invoke SniffShare - webSetCookie - " + host);
						int identX = sniffShare.serviceRequested("webSetCookie", host, (WebInterceptByteArrayOutputStream)insX, myIndex);
						sniffShare.serviceResponded(identX, 0, (WebInterceptByteArrayOutputStream)outsX, myIndex);
						
						insX.close();
						outsX.close();
						
						//System.out.println("Cookie Changed:[" + key + "][" + val + "]");
					}
				}
				
				Redirect redirect = MARK_REDIRECTS ? isRedirected(methodDesc, logger, http_request) : null;
				
		        String body = "";
		        
		        if (http_request.getWebBody().getLength() > 0)
		        	body = handleBinaryPostData(methodDesc, logger, http_request);

				if (method.trim().equalsIgnoreCase("GET") || method.trim().equalsIgnoreCase("POST") || method.trim().equalsIgnoreCase("PUT") || method.trim().equalsIgnoreCase("PATCH") || method.trim().equalsIgnoreCase("DELETE"))
				{
					String methodName = "web" + method.trim().toUpperCase();
					
			        WebInterceptByteArrayOutputStream ins = new WebInterceptByteArrayOutputStream();
					WebInterceptByteArrayOutputStream outs = new WebInterceptByteArrayOutputStream();
					
					String id = "" + pad(myIndex);
					
					String desc = id + (redirect == null ? "" : ("-Redirected-By-" + redirect.id));
					
					String marker = redirect == null ? "" : (SCAPA_REDIRECT_START + redirect.id + SCAPA_REDIRECT_FINISH);
					
					ins.writeOpaque(AFABCAFE);
					ins.writeString(desc);
					ins.writeString(marker + host);
					ins.writeString(marker + port);
					ins.writeString(version);
					ins.writeBoolean(ssl_mode);
					ins.writeString(headers);
					
					boolean captured = false;
					
					if (redirect == null && captureBackchannelApi && (resource.indexOf("/BackChannel") >= 0 || resource.indexOf("/CachedBackChannel") >= 0))
					{
						if (method.trim().equalsIgnoreCase("post"))
						{
							if (resource.endsWith("/BackChannel/") || (resource.endsWith("/CachedBackChannel/")))
							{
								try
								{
									SplitRemedyBackChannelContent splitContent = splitRemedyBackChannelContent(http_request.contentType.equalsIgnoreCase("text") ? body : URLDecoder.decode(body, http_request.contentCharset), "", true, true);
									
									if (splitContent.queryComponents.size() > 1)
									{
										methodName = "itsmBackChannelPOST";
										
										ins.writeString(resource);
										
										if (splitContent.extra != null)
										{
											methodName = "itsmBackChannelPOST_ExtraParams";
											
											ins.writeString(splitContent.extra);
										}
										
										for (int i=0; i<splitContent.queryComponents.size(); i++)
											ins.writeString(splitContent.queryComponents.get(i));
										
										captured = true;
									}
								}
								catch (Exception e)
								{
									methodName = "webPOST";
									logger.warning(methodDesc, "Unexpected problem parsing body string for itsmBackChannelPOST '" + pad(myIndex) + "' call. Call will be captured as " + methodName + ".", e);
								}
							}
						}
						else if (method.trim().equalsIgnoreCase("get"))
						{
							try
							{
								//ArrayList splitResource = splitRemedyBackChannelResource(URLDecoder.decode(resource, WebHelperIO.UTF8), "").queryComponents;
								
								//String hardy = "/arsys/BackChannel/?param=999/ExecuteService/1/223/issln212.ito.unisys.com19/SHR:OverviewConsole19/SHR:OverviewConsole0/13/1/9/30134370018/1/13/INITWINLOADED5/1/1/4854/73/9/3036736009/3036824009/3016041009/30160440010/100000286410/10000017679/3016029009/30160830010/100000176210/10000017609/30369540010/100000176110/10000017919/3015158009/3017219009/3028870009/3013461009/3036955009/3016130009/3016134009/3016087009/3017216009/3016045009/3028892009/3036825009/3017220009/3017212009/30368190010/100000175710/10000017569/30279640010/100000175910/10000017589/30283130010/100000175510/100000095110/10000017549/3013086009/30160840010/10000009579/30285990010/10000024619/3016046009/3016043009/30161370010/10000007209/3017217009/3036696009/3040809009/3016086009/3037713009/30161350010/10000040019/30285970010/100000005810/100000182510/10000042339/3015928009/3036953009/3028598009/3015160009/3016085009/3017218009/3016128009/3016082009/3016048009/30160420010/100000014110/10000017929/3015159009/30161320010/100000012910/10000042655/fq0_1&sToken=PZJA-KHS7-8X5F-RSSS-8Y0J-0LHI-Y2RJ-H66G";
								//SplitRemedyBackChannelContent splitResource = splitRemedyBackChannelResource(hardy, "");
								
								SplitRemedyBackChannelContent splitResource = splitRemedyBackChannelResource(URLDecoder.decode(resource, WebHelperIO.UTF8), "");
								
								methodName = "itsmBackChannelGET";
								
								ins.writeString(resource.substring(0, resource.indexOf("/?param=") + 1));
								
								if (splitResource.extra != null)
								{
									methodName = "itsmBackChannelGET_ExtraParams";
									
									ins.writeString(splitResource.extra);
								}

								if (splitResource.queryComponents.size() > 1)
								{
									for (int i=0; i<splitResource.queryComponents.size(); i++)
										ins.writeString(splitResource.queryComponents.get(i));
									
									captured = true;
								}
							}
							catch (Exception e)
							{
								methodName = "webGET";
								logger.warning(methodDesc,  "Unexpected problem parsing resource string for itsmBackChannelGET '" + pad(myIndex) + "' call. Call will be captured as " + methodName + ".", e);
							}
						}
						else
							logger.warning(methodDesc, "Possible capture of itsmBackChannel" + method.trim().toUpperCase() + "'" + pad(myIndex) + "' call detected, but not currently supported. Call will be captured as " + methodName + ".");
					}
					
					if (!captured)
					{
						if (method.trim().equalsIgnoreCase("GET") || method.trim().equalsIgnoreCase("DELETE"))
						{
							int queryStringSplitIndex = resource.indexOf('?');
							
							if (queryStringSplitIndex > 0 && queryStringSplitIndex < resource.length() - 1)
							{
								ins.writeString(marker + resource.substring(0, queryStringSplitIndex));
								
								if (autoUrlEncodeGETs && redirect == null)
									ins.writeString(getDecodedQuery(methodDesc, logger, resource.substring(queryStringSplitIndex + 1), null, true));
								else
									ins.writeString(marker + resource.substring(queryStringSplitIndex + 1));
							}
							else
							{
								ins.writeString(marker + resource);
								ins.writeString(marker + "");
							}
						}
						if (method.trim().equalsIgnoreCase("POST") || method.trim().equalsIgnoreCase("PUT") || method.trim().equalsIgnoreCase("PATCH"))
						{
							int queryStringSplitIndex = resource.indexOf('?');
							
							if (autoUrlEncodePOSTs && queryStringSplitIndex > 0 && queryStringSplitIndex < resource.length() - 1)
								ins.writeString(resource.substring(0, queryStringSplitIndex) + "?" + getDecodedQuery(methodDesc, logger, resource.substring(queryStringSplitIndex + 1), null, true));
							else
								ins.writeString(resource);
							
							
					    	String contentType = http_request.getHeaderValue("Content-Type");
					    	
					    	if (autoUrlEncodePOSTs && (contentType == null || contentType.toLowerCase().equalsIgnoreCase("application/x-www-form-urlencoded")))
					    		ins.writeString(decodeBody(methodDesc, logger, body, http_request));
					    	else
					    		ins.writeString(body);
						}
					}
					
					long startCallTime = transactionTimestamps.get(http_request).longValue();
					long stopCallTime = transactionTimestamps.get(httpResponse).longValue();
					transactionTimestamps.remove(http_request);
					transactionTimestamps.remove(httpResponse);
					
					String description = desc + ", " + host;
					
					logger.log(methodDesc, "Invoke SniffShare - " + methodName + " - " + description);
					
					int ident = ((WebSniffShare)sniffShare).serviceRequested(methodName, description, (WebInterceptByteArrayOutputStream)ins, myIndex, startCallTime);
					((WebSniffShare)sniffShare).serviceResponded(ident, 0, (WebInterceptByteArrayOutputStream)outs, myIndex, stopCallTime);
					
					ins.close();
					outs.close();
					
					if (MARK_REDIRECTS)
						handleRedirect(methodDesc, logger, http_request, httpResponse, myIndex, stopCallTime);
				}
			}
			catch(IOException ioe)
			{
				throw (new WebCollatorException(ioe));
			}
			catch(SniffShareException sse)
			{
				throw (new WebCollatorException(sse));
			}
		}
	}
	
	/*
	 * The purpose of this function is analyse a WebPost request, identify any binary
	 * data elements inside it's body and, if there are any, base64 encode those binary
	 * elements and mark them with special tokens so they can be base64 decoded
	 * (converted back to binary) by the wrapper at runtime. 
	 */
	String handleBinaryPostData(String methodDesc, Logger logger, WebRequest request)
	{
		methodDesc += ".handleBinaryPostData";
		
		String newBody = null;
    	String contentType = request.getHeaderValue("Content-Type");
    	
    	if (contentType != null)
    	{
    		String lcContentType = contentType.toLowerCase();
    		
    		if (!lcContentType.equalsIgnoreCase("application/x-www-form-urlencoded"))
    		{
        		if (lcContentType.startsWith("application/") && lcContentType.endsWith("octet-stream"))	// The whole request body is a single piece of binary data
	        	{
	        		try
	        		{
	        			String encoded = ScapaBoost.base64Encode(request.getWebBody().getBytes());

	        			StringBuffer buf = new StringBuffer();
	        			buf.append(SCAPA_BASE64_START);
	        			buf.append(encoded);
	        			buf.append(SCAPA_BASE64_FINISH);

	        			newBody = buf.toString();
	        		}
	        		catch (ScapaBoostException e)
	        		{
	        			logger.warning(methodDesc, "Unexpected problem base64-encoding request content.", e);
	        		}
	        	}
	        	else if (lcContentType.startsWith("multipart/form-data"))	// The request body is split into multiple parts (sub-bodies), each of which may contain binary data 
	        	{
	        		int index = lcContentType.indexOf("boundary=");
	        		
	        		if (index > 0)
	        		{
	        			String boundary = contentType.substring(index + 9);	// The boundary is the delimiter string separating the multiple parts

	        			// Strip any quotes around the boundary value
	        			while (boundary.charAt(0) == '\"')
	        				boundary = boundary.substring(1);
	        			while (boundary.charAt(boundary.length() - 1) == '\"')
	        				boundary = boundary.substring(0, boundary.length() - 1);
	        			
	        			boundary = "--" + boundary;	// The actual boundary delimiter always has two dash characters prefixed (see RFC1341 7.2.1)
	        			
	        			newBody = MultipartRequestContentHandler.processMultipartContent(methodDesc, logger, request.getWebBody().getBytes(), boundary);
	        		}
	        	}
    		}
    	}
    	
		return newBody == null ? request.getWebBody().getString() : newBody;
	}
	
	void handleRedirect(String methodDesc, Logger logger, WebRequest request, WebResponse response, int index, long time) throws IOException, SniffShareException
	{
		if (response.redirected())
		{
			WebHeader locationHeader = response.getHeader("Location");
			
			if (locationHeader != null)
			{
				String location = locationHeader.getValue();

				String logMsgPrefix = "Redirect detected";
				String redirectDesc = "Response's redirect Location (" + location + ")";
				
				try
				{
					String desc = "" + pad(index);
					
					Redirect redirect = new Redirect(desc, request, location);
					
					if (!redirects.contains(redirect))
					{
						redirects.add(redirect);
						
						logger.debug(methodDesc, logMsgPrefix + " - Cached " + redirectDesc + " as '" + redirect.uri + "'");
					}
					else
						logger.warning(methodDesc, logMsgPrefix + " - " + redirectDesc + " is already cached (as '" + redirect.uri + "')");
					
					
					// Capture the webRedirect call
					
					String marker = SCAPA_REDIRECT_START + desc + SCAPA_REDIRECT_FINISH;
					URI uri = redirect.uri;
					
					WebInterceptByteArrayOutputStream insX = new WebInterceptByteArrayOutputStream();
					WebInterceptByteArrayOutputStream outsX = new WebInterceptByteArrayOutputStream();
				
					insX.writeOpaque(AFABCAFE);
					insX.writeString(desc);
					insX.writeString(marker + (uri.getHost() == null ? "" : uri.getHost()));
					insX.writeString(marker + uri.getPort());
					//insX.writeBoolean(uri.getScheme() != null && uri.getScheme().equalsIgnoreCase("https"));
					insX.writeString(marker + (uri.getPath() == null ? "" : uri.getPath()));
					insX.writeString(marker + (uri.getQuery() == null ? "" : (uri.getQuery() + (uri.getFragment() == null ? "" : ("#" + uri.getFragment())))));

					logger.log(methodDesc, logMsgPrefix + " - Invoke SniffShare - webRedirect - " + desc + ", " + uri.getHost());
					int identX = ((WebSniffShare)sniffShare).serviceRequested("webRedirect", desc + ", " + uri.getHost(), (WebInterceptByteArrayOutputStream)insX, index, time);
					((WebSniffShare)sniffShare).serviceResponded(identX, 0, (WebInterceptByteArrayOutputStream)outsX, index, time);
					
					insX.close();
					outsX.close();
				}
				catch (URISyntaxException e)
				{
					logger.warning(methodDesc, logMsgPrefix + " - " + redirectDesc + " is not a valid URI");
				}
			}
		}
	}

	Redirect isRedirected(String methodDesc, Logger logger, WebRequest request)
	{
		Redirect redirect = null;
		
		for (int i=0; i<redirects.size() && redirect == null; i++)
		{
			if ((redirect = redirects.get(i)).matches(request))
			{
				logger.debug(methodDesc, "Redirect consumed - Request matches cached redirect '" + redirect.uri + "'");
				redirects.remove(redirect);
			}
			else
				redirect = null;
		}
		
		return redirect;
	}
	
	class Redirect
	{
		String id;
		URI uri;
		
		public Redirect(String id, WebRequest request, String location) throws URISyntaxException
		{
			this.id = id;
			uri = new URI(location);
			
			String redirScheme = uri.getScheme();
			String redirHost = uri.getHost();
			int redirPort = uri.getPort();
			String path = uri.getPath();
			String query = uri.getQuery();
			String fragment = uri.getFragment();
			 
			if (redirScheme == null)
				redirScheme = request.isSecure()?"https":"http";
			
			if (redirHost == null)
				redirHost = request.getHost();
			
			if (redirPort < 0)
				try
				{
					redirPort = Integer.parseInt(request.getPort());
					
					// Upgrade-Insecure-Requests is a header added by the Google Chrome browser.
					// Thought it might be a way for us to reliably infer a security upgrade when handling redirects, but really not sure....? 
					// If its browser-specific the we probably shouldn't be touching it.
					// Switched off for now.
					/*
					if (redirScheme.equalsIgnoreCase("http"))
					{
						WebHeader securityUpgradeHeader = request.getHeader("Upgrade-Insecure-Requests");
						
						if (securityUpgradeHeader != null && securityUpgradeHeader.getValue().equals("1"))
						{
							redirScheme = "https";
							redirPort = 443;
							
							logger.debug(methodDesc, logMsgPrefix + " - " + redirectDesc + " is non-secure, but upgrade to secure is inferred from Request header 'Upgrade-Insecure-Requests: 1'");
						}
					}
					*/
				}
				catch (NumberFormatException ignore){}
			
			uri = new URI(redirScheme, null, redirHost, redirPort, path, query, fragment);
		}
		
		public boolean matches(WebRequest request)
		{
			boolean match = false;
				
			if (request.isSecure() == uri.getScheme().equalsIgnoreCase("https"))
			{
				if (request.getHost().equalsIgnoreCase(uri.getHost()))
				{
					if (request.getPort().equals("" + uri.getPort()))
					{
						StringBuffer redirectResource = new StringBuffer(uri.getPath());
						
						if (uri.getQuery() != null)
						{
							redirectResource.append("?" + uri.getQuery());
							
							if (uri.getFragment() != null)
								redirectResource.append("#" + uri.getFragment());
						}
						
						if (request.method.getOriginalResource().equals(redirectResource.toString()))
							match = true;
					}
				}
			}

			return match;
		}
		
		public boolean equals(Object obj)
		{
			return obj != null && obj instanceof Redirect && ((Redirect)obj).id.equals(id) && ((Redirect)obj).uri.equals(uri);
		}
	}
	
	
	public synchronized void logHttpResponse(WebResponse response, WebRequest request, boolean success)
	{
		if (masterResponses != null)
			masterResponses.put(request, response);
	}
	
	public final synchronized void httpTransactionTimer(final WebTransaction webTransaction)
	{
		transactionTimestamps.put(webTransaction, new Long(System.currentTimeMillis()));
	}
	
	public final synchronized void logTimer(String methodDesc, Logger logger, String methodName, String timerName) throws WebCollatorException
	{
		try
		{
			WebInterceptByteArrayOutputStream ins2 = new WebInterceptByteArrayOutputStream();
			WebInterceptByteArrayOutputStream outs2 = new WebInterceptByteArrayOutputStream();

			//ins.
			ins2.writeOpaque(AFABCAFE); //Web Client.
			ins2.writeString(timerName); //Timer Name.

			//outs.

			//send the data.
			
			logger.log(methodDesc, "Invoke SniffShare - " + methodName + " - " + timerName);
			int ident2 = this.sniffShare.serviceRequested(methodName, timerName, (WebInterceptByteArrayOutputStream)ins2);//$NON-NLS-1$
			this.sniffShare.serviceResponded(ident2, 0, (WebInterceptByteArrayOutputStream)outs2);

			//some cleanup.
			ins2.close();
			outs2.close();
		}
		catch(Exception e)
		{
			throw new WebCollatorException(e.getMessage());
		}
	}
	
	class MasterLogger implements Runnable
	{
		OutputStreamWriter masterTrace;
		OutputStreamWriter plainTextTrace;
		OutputStreamWriter remedyBackChannelTrace;
		
		WebRequest lastMasterRequest, lastPlainTextRequest, lastRemedyBackChannelRequest;
		
		public void run()
		{
			String methodDesc = getClass().getSimpleName() + ".run";
			
			try
			{
				while(running)
				{
					processRequests(methodDesc); // while 'running' remains true, processRequests() will only process requests up to the earliest request which doesn't yet have a response
					Thread.sleep(1000);
				}
				processRequests(methodDesc); // when 'running' becomes false, processRequests() will process all outstanding requests
				
				if (masterTrace != null)
					masterTrace.close();
				
				if (plainTextTrace != null)
					plainTextTrace.close();
				
				if (remedyBackChannelTrace != null)
					remedyBackChannelTrace.close();
			}
			catch (Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception logging transactions to file", t);
			}
		}
		
		private void processRequests(String methodDesc)
		{
			methodDesc += ".processRequests";
			
			try
			{
				if (masterRequests.size() > 0)
				{
					WebRequest request = masterRequests.get(0);
					WebResponse response = masterResponses.get(request);
					int index = masterIndices.get(request).intValue();
					HashMap<String, String> cookies = masterRequestCookies.get(request);
					
					while (response != null || !running)
					{
						debugToMasterLog(methodDesc, response, request, index, cookies);
						
						synchronized(this)
						{
							masterResponses.remove(request);
							masterRequests.remove(request);
							masterIndices.remove(request);
							masterRequestCookies.remove(request);
						}
						
						response = null;
						
						if (masterRequests.size() > 0)
						{
							request = masterRequests.get(0);
							
							if (request != null)
							{
								response = masterResponses.get(request);
								
								if (response != null)
								{
									Integer tmp = masterIndices.get(request);
									if (tmp != null)
										index = tmp.intValue();
									else if (running)
										logger.warning(methodDesc, "Unexpected failure to retrieve next Request index from masterIndices hash - Current Request index is " + index);
									
									cookies = masterRequestCookies.get(request);
								}
							}
						}
					}
				}
			}
			catch(Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception logging transactions to file", t);
			}
		}
		
		public void debugToMasterLog(String methodDesc, WebResponse response, WebRequest request, int index, HashMap<String, String> cookies)
		{
			methodDesc += ".debugToMasterLog(" + index + ")";
			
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

				logRequest(methodDesc, request, response, index);	// Creates a pair of files for each request/response.
				
				logRequestToMasterLog(methodDesc, request, response, index);	// Creates a request/response record in the all_transactions log
				
				if (response != null && response.getHttpResponseLine().getStatus().equals("304"))
					return; // Ignore all 304s
				
				if (response != null && response.contentType.equalsIgnoreCase("text") && (response.contentSubType.equalsIgnoreCase("plain") || response.contentSubType.equalsIgnoreCase("html") || response.contentSubType.equalsIgnoreCase("xml")))
					logRequestToPlainTextLog(methodDesc, request, response, index);	// Creates a request/response record in the plain_text_transactions log
				
				if (request.getHttpMethod().getResource().indexOf("/BackChannel") >= 0 || request.getHttpMethod().getResource().indexOf("/CachedBackChannel") >= 0)
					logRequestToBackChannelLog(methodDesc, request, response, index, cookies);	// Creates a request/response record in the remedy_backchannel_transactions log
			}
			catch(Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception capturing transaction " + index + " to file", t);
			}
		}
		
		private void logRequest(String methodDesc, WebRequest request, WebResponse response, int index)
		{
			methodDesc += ".logRequest";
			
			try
			{
				OutputStreamWriter log = getUTF8Writer(new File(getTransactionLogFilePath(debugDir, request, index)), false);
				
				logLine("--> " + request.getDisplayString(), log);
				
				logLine(request.getHttpMethod().getMethod() + " " + request.getHttpMethod().getResource(), log);
				logLine("", log);
				
				ArrayList<WebHeader> headers = request.getHeaders();
				if (headers.size() > 0)
				{
					for (int i=0; i<headers.size(); i++)
					{
						WebHeader header = headers.get(i);
						logLine(header.getName() + ": " + header.getValue(), log);
					}
					logLine("", log);
				}

				WebBody body = request.getWebBody();
				if (body.getLength() > 0)
				{
					logLine("Body:" + body.getString(), log);
					logLine("", log);
				}
				
				logLine("", log);

				if (response != null)
				{
					logLine("<-- " + response.getDisplayString(), log);
					logLine("", log);
					
					logLine(response.getHTTPStatusString(), log);
					logLine("", log);
					
					headers = response.getHeaders();
					if (headers != null && headers.size() > 0)
					{
						for (int i=0; i<headers.size(); i++)
						{
							WebHeader header = (WebHeader)headers.get(i);
							logLine(header.getName() + ": " + header.getValue(), log);
						}
						logLine("", log);
					}
					
					WebBody webBody = response.getWebBody();
					
					if (webBody != null)
					{
						if (webBody.getLength() > 0)
						{	
							if (debugImages || !response.isImage())
							{
								String extension = response.contentSubType;	// String [] type = getContentType(response);
								
								OutputStreamWriter result = getUTF8Writer(new File(getTransactionResultFilePath(debugDir, request, index, extension)), false);
								result.write(webBody.getString());
								result.close();
								
								logLine("Body: " + getTransactionResultFileName(request, index, extension), log);
							}
							else
								logLine("Body: not logged ('Debug Images' = false)", log);
						}
						else
							logLine("Body: empty", log);
					}
					else
						logLine("Body: none", log);
					
			
					/*
					if (response.getTrailerString() != null && response.getTrailerString().length() > 0)
					{
						trace("Trailer:" + response.getTrailerString(), log);
						trace("", log);
					}
					*/
				}
				else
				{
					logLine("<-- Response not available. Capture was terminated before a response was received.", log);
					logLine("", log);
				}
				
				log.close();
			}
			catch(Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception capturing transaction " + index + " into dedicated request/response log files", t);
			}
		}
		
		private void logLine(String str, OutputStreamWriter writer)
		{
			try
			{
				writer.write(str);
				writer.write("\r\n");
				writer.flush();
			}
			catch(Throwable t)
			{
				t.printStackTrace();
			}
		}
		
		private void logRequestToMasterLog(String methodDesc, WebRequest request, WebResponse response, int index)
		{
			methodDesc += ".logRequestToMasterLog";
			
			try
			{
				if (request != null)
				{	
					if (masterTrace == null)
					{
						//masterTrace = getLogStream(new File(debugDir + "\\00000_1_all_transactions.txt"), true);
						masterTrace = getUTF8Writer(new File(debugDir + "\\00000_1_all_transactions.txt"), true);
					}
					
					if (lastMasterRequest == null || !request.getHost().equalsIgnoreCase(lastMasterRequest.getHost()))
					{
						logLine("Server:[" + request.getHost() + "]", masterTrace);
						logLine("", masterTrace);
					}
					lastMasterRequest = request;
					
					logLine(getTransactionLogFileName(request, index), masterTrace);
					
					if (request.hasData())
					{
						String resource = URLDecoder.decode(request.getHttpMethod().getResource(), WebHelperIO.UTF8);
	
						logLine(request.getHttpMethod().getMethod() + " " + resource, masterTrace);
							
						if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
							logLine("Request Body:[" + decodeBody(methodDesc, logger, request.getWebBody().getString(), request) + "]", masterTrace);
					}
					else
						logLine("Request incomplete. Capture was terminated before the request was fully formed.", masterTrace);
					
					if (response != null)
					{
						if (response.getHeader("Content-Type") == null)
							logLine("Response Status:[" + response.getHTTPStatusString() + "]", masterTrace);
						else
							logLine("Response Status:[" + response.getHTTPStatusString() + "]; Content-Type:[" + response.getHeader("Content-Type").getValue() + "]", masterTrace);
												
						if (response.redirected())
							logLine("Response Header:[" + response.getHeader("Location").getName() + ": " + response.getHeader("Location").getValue() + "]", masterTrace);
					}
					else
						logLine("Response not available. Capture was terminated before a response was received.", masterTrace);
						
					logLine("", masterTrace);
				}
			}
			catch(Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception capturing summary of transaction " + index + " into master overview log file", t);
			}
		}

		private void logRequestToPlainTextLog(String methodDesc, WebRequest request, WebResponse response, int index)
		{
			methodDesc += ".logRequestToPlainTextLog";
			
			try
			{
				if (request != null)
				{	
					if (plainTextTrace == null)
					{
						//plainTextTrace = getLogStream(new File(debugDir + "\\00000_2_all_plaintext_transactions.txt"), true);
						plainTextTrace = getUTF8Writer(new File(debugDir + "\\00000_2_all_plaintext_transactions.txt"), true);
					}
					
					if (lastPlainTextRequest == null || !request.getHost().equalsIgnoreCase(lastPlainTextRequest.getHost()))
					{
						logLine("Server:[" + request.getHost() + "]", plainTextTrace);
						logLine("", plainTextTrace);
					}
					lastPlainTextRequest = request;
					
					logLine(pad(index), plainTextTrace);
					
					String resource = URLDecoder.decode(request.getHttpMethod().getResource(), WebHelperIO.UTF8);
					
					logLine(request.getHttpMethod().getMethod() + " " + resource, plainTextTrace);
					
					if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
						logLine("Request Body:[" + decodeBody(methodDesc, logger, request.getWebBody().getString(), request) + "]", plainTextTrace);
					
					if (response != null)
					{
						logLine("Response Status:[" + response.getHTTPStatusString() + "]", plainTextTrace);
						
						if (response.redirected())
							logLine("Response Header:[" + response.getHeader("Location").getName() + ": " + response.getHeader("Location").getValue() + "]", plainTextTrace);
					}
					else
						logLine("Response not available. Capture was terminated before a response was received.", plainTextTrace);
						
					logLine("", plainTextTrace);
				}
			}
			catch(Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception capturing summary of transaction " + index + " into plaintext overview log file", t);
			}
		}

		private void logRequestToBackChannelLog(String methodDesc, WebRequest request, WebResponse response, int index, HashMap<String, String> cookies)
		{
			methodDesc += ".logRequestToBackChannelLog";
			
			try
			{
				if (request != null)
				{	
					if (remedyBackChannelTrace == null)
					{
						//remedyBackChannelTrace = getLogStream(new File(debugDir + "\\00000_3_all_remedy_backchannel_transactions.txt"), true);
						remedyBackChannelTrace = getUTF8Writer(new File(debugDir + "\\00000_3_all_remedy_backchannel_transactions.txt"), true);
					}
					
					if (lastRemedyBackChannelRequest == null || !request.getHost().equalsIgnoreCase(lastRemedyBackChannelRequest.getHost()))
					{
						logLine("Server:[" + request.getHost() + "]", remedyBackChannelTrace);
						logLine("", remedyBackChannelTrace);
					}
					lastRemedyBackChannelRequest = request;
					
					if (cookies != null && cookies.size() > 0)
					{
						Iterator<String> itchy = cookies.keySet().iterator();
						
						while(itchy.hasNext())
						{					    
							String key = itchy.next();
							String val = cookies.get(key);
							
							logLine("Cookie:[" + key + "=" + URLDecoder.decode(val, WebHelperIO.UTF8) + "]", remedyBackChannelTrace);
						}
						
						logLine("", remedyBackChannelTrace);
					}
					
					logLine(pad(index), remedyBackChannelTrace);
					
					String resource = URLDecoder.decode(request.getHttpMethod().getResource(), WebHelperIO.UTF8);
					
					//resource = "/RemedyOnDemandDemo/BackChannel/?param=283/GetEntryList/7/onbmc-s13/HPD:Help Desk18/Best Practice View7/onbmc-s19/AST:BusinessService0/29/4\1\\99\303497300\1\400129200\13/1/9/30349730035/1/30/RE005056B551A0uulgSwonj7IAVJAB5/1/1/45/1/1/01/01/21/379/7/9/2400010029/2400010039/2000000039/2000000049/2000000059/2000000209/400129200";
					//resource = "/RemedyOnDemandDemo/BackChannel/?param=407/GetEntryList/7/onbmc-s13/HPD:Help Desk18/Best Practice View7/onbmc-s22/HPD:CFG-Prioritization0/150/1\1\1\2\4\1\1\1000000001\\99\1000000001\4\1\1\1000000001\2\4\10\\- Global -\4\1\1\1000000163\\99\1000000163\4\1\1\1000000162\\99\1000000162\4\1\1\7\2\6\1\41/3/10/100000000110/100000016310/100000016243/3/1/ 22/4000 4-Minor/Localized10/4000 4-Low11/3/1/41/61/611/3/1/01/01/01/01/21/328/2/10/100000016910/1000000164";
					//resource = "/RemedyOnDemandDemo/BackChannel/?param=70/GetFieldDefaults/7/onbmc-s25/SRS:ServiceRequestConsole13/1/9/301550900";
					
					if (resource.indexOf("/BackChannel") >= 0 || resource.indexOf("/CachedBackChannel") >= 0)
					{
						logLine(request.getHttpMethod().getMethod(), remedyBackChannelTrace);
						
						SplitRemedyBackChannelContent splitContent = null;
						
						if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
						{
							if (!resource.endsWith("/BackChannel/") && !resource.endsWith("/CachedBackChannel/"))
							{
								splitContent = splitRemedyBackChannelResource(resource, "NULL");
								
								logLine(getBackChannelMultiLineString(splitContent.queryComponents, "\r\n"), remedyBackChannelTrace);
								
								if (splitContent.extra != null)
									logLine("ExtraParams:[" + splitContent.extra + "]", remedyBackChannelTrace);
							}
								
							splitContent = splitRemedyBackChannelContent(decodeBody(methodDesc, logger, request.getWebBody().getString(), request), "NULL", true, true);
									
							logLine(getBackChannelMultiLineString(splitContent.queryComponents, "\r\n"), remedyBackChannelTrace);
							
							if (splitContent.extra != null)
								logLine("ExtraParams:[" + splitContent.extra + "]", remedyBackChannelTrace);
						}
						else
						{
							splitContent = splitRemedyBackChannelResource(resource, "NULL");
							
							logLine(getBackChannelMultiLineString(splitContent.queryComponents, "\r\n"), remedyBackChannelTrace);
							
							if (splitContent.extra != null)
								logLine("ExtraParams:[" + splitContent.extra + "]", remedyBackChannelTrace);
						}
					}
					else
					{
						logLine(request.getHttpMethod().getMethod() + " " + resource, remedyBackChannelTrace);

						if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
							logLine("Request Body:[" + decodeBody(methodDesc, logger, request.getWebBody().getString(), request) + "]", remedyBackChannelTrace);
					}
						
					if (response != null)
					{
						logLine("Response Status:[" + response.getHTTPStatusString() + "]", remedyBackChannelTrace);
						
						if (response.redirected())
							logLine("Response Location:[" + response.getHeader("Location").getValue() + "]", remedyBackChannelTrace);
						
						if (resource.indexOf("/BackChannel") >= 0 || resource.indexOf("/CachedBackChannel") >= 0)
						{
							//boolean chunked = response.getHeader("Transfer-Encoding") != null && response.getHeader("Transfer-Encoding").getValue().indexOf("chunked") != -1;
							//boolean gzipped = gunzipResponses && response.getHeader("Content-Encoding") != null && response.getHeader("Content-Encoding").getValue().indexOf("gzip") != -1;
							
							//byte [] bodyBytes = response.getWebBody().resolve(chunked, gzipped);
							
							String body = response.getWebBody().getString();

							/*
							String body = response.getHttpBody();
							
							if(gunzipResponses && response.getHeader("Content-Encoding") != null && response.getHeader("Content-Encoding").getValue().indexOf("gzip") != -1){
								 GZIPInputStream gin = new GZIPInputStream(new ByteArrayInputStream(body.getBytes("ISO-8859-1")));
                                 int gz = -1;
                                 StringBuilder newSB = new StringBuilder();
 
                                 while((gz=gin.read()) != -1){
                                 	newSB.append((char)gz);
                                 }
 
                                 gin.close();
                                 body = newSB.toString();
                                 newSB = null;
                            }
                            */
							
							
							//WebCache body = response.getWebBody();
							
							
							String responseBody = decodeBody(methodDesc, logger, body, response);
							String requestBody = request.getWebBody().getString();
							
							boolean getTableEntryList = false;
							if (request.getHttpMethod().getMethod().equalsIgnoreCase("post"))
								getTableEntryList = requestBody.indexOf("/GetTableEntryList/") >= 0 || requestBody.indexOf("/GetQBETableEntryList/") >= 0;
							else
								getTableEntryList = resource.indexOf("/GetTableEntryList/") >= 0 || requestBody.indexOf("/GetQBETableEntryList/") >= 0;
								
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
									logLine("Response Summary:[empty result set]", remedyBackChannelTrace);
									done = true;
								}
								else
								{
									String resultSectionMarker = "],r:[";
									
									myIndex = responseBody.indexOf(resultSectionMarker);
									
									if (myIndex >= 0)
									{
										logLine("Response Body :[" + responseBody.substring(0, myIndex + 2), remedyBackChannelTrace);
										responseBody = responseBody.substring(myIndex + 2);
										
										myIndex = responseBody.indexOf("{i:\"");
										
										while(myIndex >= 0)
										{
											if (myIndex == 0)
												myIndex = responseBody.indexOf("{i:\"", 1);
											else
											{
												logLine(responseBody.substring(0, myIndex), remedyBackChannelTrace);
											
												responseBody = responseBody.substring(myIndex);
										
												myIndex = responseBody.indexOf("{i:\"");
											}
										}
										
										myIndex = responseBody.indexOf("],idmap:{");
										
										if (myIndex > 0)
										{
											logLine(responseBody.substring(0, myIndex + 2), remedyBackChannelTrace);
											responseBody = responseBody.substring(myIndex + 2);
											
											myIndex = responseBody.indexOf("},q:\"");
											
											if (myIndex > 0)
											{
												logLine(responseBody.substring(0, myIndex + 2), remedyBackChannelTrace);
												responseBody = responseBody.substring(myIndex + 2);
												
												logLine(responseBody + "]", remedyBackChannelTrace);
												
												done = true;
											}
										}
										
										if (!done)
											logLine(responseBody + "]", remedyBackChannelTrace);
									}
									else
										logLine("Response Body :[" + responseBody + "]", remedyBackChannelTrace);
								}
								
								if (!done)
									logLine("Response Summary:[Error: failed to parse response body]", remedyBackChannelTrace);
							}
							else
								logLine("Response Body:[" + responseBody + "]", remedyBackChannelTrace);
						}
					}
					else
						logLine("Response not available. Capture was terminated before a response was received.", remedyBackChannelTrace);
						
					logLine("", remedyBackChannelTrace);
				}
			}
			catch(Throwable t)
			{
				logger.warning(methodDesc, "Unexpected exception capturing transaction " + index + " into ITSM-BackChannel overview log file", t);
			}
		}
	}
	
	private OutputStream getLogStream(File file, boolean append) throws WebCollatorException
	{
		try
		{
			if (!file.getParentFile().exists())
				if(!file.getParentFile().mkdirs())
					throw new WebCollatorException("Failed to create directory:[" + file.getPath() + "]");
		
			return new FileOutputStream(file, append);
		}
		catch (Exception e)
		{
			throw new WebCollatorException(e.getClass().getName() + " (" + e.getMessage() + ")");
		}
	}
	
	private OutputStreamWriter getUTF8Writer(File file, boolean append) throws WebCollatorException
	{
		try
		{
			return new OutputStreamWriter(getLogStream(file, append), WebHelperIO.UTF8);
		}
		catch (UnsupportedEncodingException e)
		{
			throw new WebCollatorException(e.getClass().getName() + " (" + e.getMessage() + ")");
		}
	}

	public String getTransactionLogFilePath(String parent, WebTransaction transaction, int index)
	{
		return parent + "\\" + getTransactionLogFileName(transaction, index);
	}
	
	public String getTransactionResultFilePath(String parent, WebTransaction transaction, int index, String extension)
	{
		return parent + "\\" + getTransactionResultFileName(transaction, index, extension);
	}

	private String getTransactionLogFileName(WebTransaction transaction, int index)
	{
		return pad(index) + "_C" + pad(transaction.getConnectionId()) + "_T" + pad(transaction.getTransactionId()) + "_" + transaction.getHost() + "_http.txt";
		//return pad(index) + "_con_" + transaction.getConnectionNumber() + "_trn_" + transaction.getTransactionNumber() + "_http.txt";
	}
	
	private String getTransactionResultFileName(WebTransaction transaction, int index, String extension)
	{
		return pad(index) + "_C" + pad(transaction.getConnectionId()) + "_T" + pad(transaction.getTransactionId()) + "_" + transaction.getHost() + "_result." + extension + ".txt" ;
		//return pad(index) + "_con_" + transaction.getConnectionNumber() + "_trn_" + transaction.getTransactionNumber() + "_result." + extension;
	}

	private String decodeBody(String methodDesc, Logger logger, String body, WebTransaction transaction)
	{
		methodDesc += ".decodeBody";
		
		String result = body;
		
		try
		{
			if (transaction.contentSubType.equalsIgnoreCase("x-www-form-urlencoded"))
			{
				if (transaction instanceof WebResponse)
					result = URLDecoder.decode(body, transaction.contentCharset);
				else
					result = getDecodedQuery(methodDesc, logger, body, transaction.contentCharset, true); 
			}
		}
		catch (Throwable t)
		{
			logger.warning(methodDesc, "Unexpected exception url-decoding (charset " + transaction.contentCharset + ") " + transaction.getTypeDesc() + " body:[" + body + "]", t);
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
	
	private SplitRemedyBackChannelContent splitRemedyBackChannelResource(String resource, String nullString)
	{
		String [] split = resource.split("/?param=");
		
		if (split.length == 2)
			return splitRemedyBackChannelContent(split[1], nullString, true, true);

		SplitRemedyBackChannelContent result = new SplitRemedyBackChannelContent();
		result.queryComponents.add(resource);
		return result;
	}
	
	/*
	 * Special (hacky) little data-carrier class to quickly handle situation where backchannel resource
	 * contains additional parameters (name-value pairs) beyond the usual, single, backchannel query parameter itself.  
	 */
	class SplitRemedyBackChannelContent
	{
		public ArrayList<String> queryComponents = new ArrayList<String>();
		public String extra = null;
		public boolean isList = false;
	}
	
	public void test(String content)
	{
		SplitRemedyBackChannelContent split = splitRemedyBackChannelContent(content, "", true, true);
		
		for (int i=0; i<split.queryComponents.size(); i++)
			System.out.println(split.queryComponents.get(i));
	}
	
	public SplitRemedyBackChannelContent splitRemedyBackChannelContent(String content, String nullString, boolean firstSplit, boolean recurse)
	{
		SplitRemedyBackChannelContent result = new SplitRemedyBackChannelContent();
		
		boolean firstSplitDone = false;

		String  [] split = content.split("/", 2);
		
		if (split.length == 2)
		{
			try
			{
				// Strip any extra parameters off the main string before passing it into the main splitting loop 
				int size = Integer.parseInt(split[0]);
				
				if (size < split[1].length() && firstSplit)
				{
					result.extra = split[1].substring(size);
					split[1] = split[1].substring(0, size);
				}
				
				while (split.length == 2)	// main splitting loop
				{
					String splitee = split[1];
					
					try
					{
						size = Integer.parseInt(split[0]);
						
						if (size != splitee.length())
						{
							if (size == 0)
								result.queryComponents.add(nullString);
							else
							{
								addQueryComponent(splitee.substring(0, size), nullString, result, recurse);//result.queryComponents.add(splitee.substring(0, size));
								splitee = splitee.substring(size);
							}
						}
						else
						{
							if (!firstSplitDone && firstSplit)
								firstSplitDone = true;
							else
							{
								addQueryComponent(split[1], nullString, result, recurse);
								splitee= "";
							}
						}
					}
					catch (NumberFormatException e)
					{
						addQueryComponent(split[0], nullString, result, recurse);
					}
					catch (Throwable t)
					{
						result.queryComponents.clear();
						addQueryComponent(content, nullString, result, recurse);
						splitee = "";
					}
					
					split = splitee.split("/", 2);
				}
			}
			catch (NumberFormatException e)
			{	
				addQueryComponent(split[0], nullString, result, recurse);
			}
		}
		
		return result;
	}
	
	void addQueryComponent(String content, String nullString, SplitRemedyBackChannelContent result, boolean recurse)
	{
		if (recurse)
		{	//
			// Is it a list?
			//
			SplitRemedyBackChannelContent splitContent = splitRemedyBackChannelList(content, nullString);
			
			if (splitContent.isList)
			{
				if (result.queryComponents.size() > 0 && result.queryComponents.get(result.queryComponents.size() - 1).equals("GetBulkTableEntryList"))
				{
					result.queryComponents.add("[SCAPA_ITSM_BACKCHANNEL_LIST_" + splitContent.queryComponents.size() + "]");
					
					for (int i=0; i<splitContent.queryComponents.size(); i++)
					{
						SplitRemedyBackChannelContent queryContent = splitRemedyBackChannelContent((String)splitContent.queryComponents.get(i), nullString, true, recurse);
						
						if (queryContent.queryComponents.size() > 0)
						{
							result.queryComponents.add("[SCAPA_ITSM_BACKCHANNEL_QUERY_" + queryContent.queryComponents.size() + "]");
							
							for (int j=0; j<queryContent.queryComponents.size(); j++)
								addQueryComponent((String)queryContent.queryComponents.get(j), nullString, result, recurse);
						}
						else
							result.queryComponents.add(content);
					}
				}
				else
				{
					result.queryComponents.add("[SCAPALIST]");
					
					StringBuffer buf = new StringBuffer();
					for (int i=0; i<splitContent.queryComponents.size(); i++)
						buf.append((i==0?"[SCAPALISTITEM]":"") + (String)splitContent.queryComponents.get(i) + "[SCAPALISTITEM]");
					
					result.queryComponents.add(buf.toString());
				}
			}
			else
				result.queryComponents.add(content);
		}
		else
			result.queryComponents.add(content);
	}
	
	private SplitRemedyBackChannelContent splitRemedyBackChannelList(String content, String nullString)
	{
		SplitRemedyBackChannelContent result = new SplitRemedyBackChannelContent();
		
		String  [] split = content.split("/", 2);
		
		if (split.length == 2)
		{
			try
			{
				int listSize = Integer.parseInt(split[0]);
				
				SplitRemedyBackChannelContent listMembers = splitRemedyBackChannelContent(split[1], nullString, false, false);
				
				if (listSize == listMembers.queryComponents.size())
				{
					listMembers.isList = true;
				
					result = listMembers;
				}
			}
			catch (NumberFormatException e){}
		}
		
		return result;
	}
	
	String getBackChannelMultiLineString(ArrayList<String> source, String lineSplitter)
	{
		StringBuffer result = new StringBuffer();
		
		if (source != null)
			for (int i=0; i<source.size(); i++)
				result.append((i==0 ? "" : lineSplitter) + source.get(i));
		
		return result.toString();		
	}
	
	String getDecodedResource(String methodDesc, Logger logger, String resource, boolean delimit)
	{
		try
		{
			Matcher matcher = Pattern.compile("^(([^:/?#]+):)?(//([^/?#]*))?([^?#]*)(\\?([^#]*))?(#(.*))?", (Pattern.CASE_INSENSITIVE | Pattern.DOTALL)).matcher(resource);	// Use regexp to parse resource uri string into its fundamental components
				
			if (matcher.find() && matcher.groupCount() == 9)
			{
				StringBuffer result = new StringBuffer();
				
				String scheme		= matcher.group(2);
				String authority	= matcher.group(4);
				String path			= matcher.group(5);
				String query		= getDecodedQuery(methodDesc, logger, matcher.group(7), null, true);
				String fragment		= matcher.group(9);
				
				if (scheme != null && scheme.length() > 0)
					result.append(scheme + "://");
				
				if (authority != null && authority.length() > 0)
					result.append(authority);
				
				if (path != null && path.length() > 0)
					result.append(path);
				
				if (query != null && query.length() > 0)
					result.append("?" + query);
				
				if (fragment != null && fragment.length() > 0)
					result.append("#" + fragment);
				
				return result.toString();
			}
		}
		catch (Exception e)
		{
			logger.warning(methodDesc, "Unexpected exception parsing/decoding Request resource:[" + resource + "]", e);
		}
		
		return resource;
	}
	
	String getDecodedQuery(String methodDesc, Logger logger, String query, String charset, boolean delimit)
	{
		methodDesc += ".getDecodedQuery";
		
		try
		{
			if (charset == null || charset.length() == 0)
				charset = WebHelperIO.UTF8;

			if (query != null && query.length() > 0)
			{
				StringBuffer decodedQuery = new StringBuffer();
				
				Matcher matcher = Pattern.compile("&?([^=]*)=([^&;]*)", (Pattern.CASE_INSENSITIVE | Pattern.DOTALL)).matcher(query);	// Use regexp to parse query string into name value pairs
				
				while (matcher.find() && matcher.groupCount() == 2)
				{
					String name = matcher.group(1);
					String value = matcher.group(2);
					String decodedValue = URLDecoder.decode(value, charset);
					
					if (decodedQuery.length() != 0)
						decodedQuery.append("&");
					
					decodedQuery.append(name + "=");
					
					if (value.equals(decodedValue) && autoUrlEncodeMinimal)
						decodedQuery.append(value);
					else
					{
						if (delimit)
							decodedQuery.append(SCAPA_URLENC_START);
						
						decodedQuery.append(decodedValue);
						
						if (delimit)
							decodedQuery.append(SCAPA_URLENC_FINISH);
					}
				}
				
				if (decodedQuery.length() == 0 || !matcher.hitEnd())
				{
					// Pattern match failed...process the entire query string
					
					String decodedValue = URLDecoder.decode(query, charset);
					
					if (query.equals(decodedValue) && autoUrlEncodeMinimal)
						decodedQuery.append(query);
					else
					{
						if (delimit)
							decodedQuery.append(SCAPA_URLENC_START);
						
						decodedQuery.append(decodedValue);
						
						if (delimit)
							decodedQuery.append(SCAPA_URLENC_FINISH);
					}
				}
				
				return decodedQuery.toString();
			}
		}
		catch (Exception e)
		{
			logger.warning(methodDesc, "Unexpected exception url-decoding (charset " + charset + ") Request query:[" + query + "]", e);
		}

		return query;
	}
	
	public boolean isRunning()
	{
		return running;
	}
	
	public final synchronized void cleanup()throws WebCollatorException
	{
		if(capture)
		{
			try
			{
				running = false;
				
				// Wait for logging thread to log all outstanding requests 
				while(masterRequests != null && masterRequests.size() > 0)
					try {Thread.sleep(123);} catch (Exception ignore){}
			
				WebInterceptByteArrayOutputStream ins = new WebInterceptByteArrayOutputStream();
				WebInterceptByteArrayOutputStream outs = new WebInterceptByteArrayOutputStream();

				ins.writeOpaque(AFABCAFE); //Http Client.

				if (sniffShare != null)
				{
					int ident = sniffShare.serviceRequested("webEmptyCookieJar", "", (WebInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
					sniffShare.serviceResponded(ident, 0, (WebInterceptByteArrayOutputStream)outs);
	
					ins.close();
					outs.close();
					
					ins = new WebInterceptByteArrayOutputStream();
					outs = new WebInterceptByteArrayOutputStream();
	
					ins.writeOpaque(AFABCAFE); //Http Client.
	
					ident = sniffShare.serviceRequested("webCloseKeepAliveSockets", "", (WebInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
					sniffShare.serviceResponded(ident, 0, (WebInterceptByteArrayOutputStream)outs);
	
					ins.close();
					outs.close();
					
					ins = new WebInterceptByteArrayOutputStream();
					outs = new WebInterceptByteArrayOutputStream();
	
					ins.writeOpaque(AFABCAFE); //Http Client.
	
					outs.writeOpaque("00000000");//Http Client. //$NON-NLS-1$
	
					ident = sniffShare.serviceRequested("webDestroyClient", "", (WebInterceptByteArrayOutputStream)ins);//$NON-NLS-1$
					sniffShare.serviceResponded(ident, 0, (WebInterceptByteArrayOutputStream)outs);
	
					ins.close();
					outs.close();
	
					sniffShare.cleanup();
				}
			}
			catch(IOException ioe)
			{
				throw (new WebCollatorException(ioe));
			}
			catch(SniffShareException sse)
			{
				throw (new WebCollatorException(sse));
			}
		}
		
		sniffShare = null;
	}
}