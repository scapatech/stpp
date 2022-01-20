package com.scapatech.web.collator.proxy;

import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.ScapaBoostException;
import com.scapatech.utils.logger.Logger;
import com.scapatech.web.collator.WebCollatorException;

public class MultipartRequestContentHandler
{
	/*
	 * Accepts the raw byte array of a captured request body (of type multipart/form-data), and identifies
	 * any binary data within any of its parts, and base64 encodes those sections of binary data.
	 */
	public static String processMultipartContent(String methodDesc, Logger logger, byte [] requestContent, String boundary)
	{
		methodDesc += ".processMultipartContent";
		
		StringBuffer result = new StringBuffer();
		
		int partCount = 0;
		byte [] boundaryBytes = boundary.getBytes();
		
		// We step through the parts by searching for the part boundary string
		
		int boundaryStart = indexOf(requestContent, boundaryBytes, 0);	// byte-array search for next part boundary
		
		// The first boundary should always be at the very start of the requestContent (i.e. index 0), but we'll
		// allow for the possibility of a preamble.
		if (boundaryStart > 0)
			result.append(new String(subArray(requestContent, 0, boundaryStart)));
		
		while (boundaryStart >= 0)	// This is our main loop for cycling through the parts 
		{
			int boundaryFinish = indexOf(requestContent, boundaryBytes, boundaryStart + boundaryBytes.length);
			
			if (boundaryFinish >= 0)
			{
				// We now know the start and finish indices of the part (within the main byte array)
				
				boolean base64Encode = false;	// The big question is; should we base64 encode the part's content.
				
				partCount++;
				//System.out.print("Part#" + partCount + " = " + boundaryStart + "->" + boundaryFinish);
				
				// First, separate out the part's headers
				int headersStartIndex = boundaryStart + boundaryBytes.length + 2;	// The extra 2 is for the CRLF that should separate the boundary marker and the part's headers.
				int headersEndIndex = indexOf(requestContent, "\r\n\r\n".getBytes(), boundaryStart + boundaryBytes.length); 	// The end of the part's headers should be marked by a double CRLF

				if (headersEndIndex > headersStartIndex)	// It's possible the part has no headers, so check
				{
					// Parse the part's headers for Content-Type: application/octet-stream
					
					String headers = new String(subArray(requestContent, headersStartIndex, headersEndIndex));
					String [] headersArray = headers.split("\r\n");
	
					for (int i=0; i<headersArray.length && !base64Encode; i++)	// Look through the part's headers for it's Content-Type
					{
						try
						{
							WebHeader header = new WebHeader(headersArray[i]);
	
							if (header.getName().equalsIgnoreCase("Content-Type"))
							{
								String contentType = header.getValue();
								
								base64Encode = contentType.startsWith("application/") && contentType.endsWith("octet-stream");
							}
						}
						catch (WebCollatorException e)
						{
							logger.warning(methodDesc, "Unexpected problem parsing part " + partCount + " in multipart/form-data POST-type body. Failed to parse Header:[" + headersArray[i] + "]", e);
						}
					}
				}
				
				byte [] data = subArray(requestContent, headersEndIndex + 4, boundaryFinish - 2);	// The part's data should be everything after the double CRLF that marks the end of the headers, and before the next boundary marker (minus 2 chars for the CRLF that separates part's).
				//System.out.println("Data:[" + new String(data) + "]");
				
				result.append(new String(subArray(requestContent, boundaryStart, headersEndIndex + 4))); // Add everything up to the start of the part's data to our result string.
				
				// Next we append the part's data (base64 encoded or not) to our result string.
				if (base64Encode)
				{
					try
					{
						String base64Encoded = ScapaBoost.base64Encode(data);
						
						result.append(LogManager.SCAPA_BASE64_START);
						result.append(base64Encoded);
						result.append(LogManager.SCAPA_BASE64_FINISH);
					}
					catch (ScapaBoostException e)
					{
						logger.warning(methodDesc, "Unexpected problem base64-encoding part " + partCount + " in multipart/form-data request body.", e);
						result.append(new String(data));
					}
				}
				else
					result.append(new String(data));
				
				result.append("\r\n"); 	// And finally a CRLF marks the part's end in our result string. 
			}
			else
				result.append(new String(subArray(requestContent, boundaryStart, requestContent.length)));	// Here we append the 'tail' of body (there are no more parts to process).
			
			boundaryStart = boundaryFinish;
		}
		
		return result.toString();
	}
	
	private static int indexOf(byte [] mainArray, byte [] subArray, int start)
	{
		int i = start;
		int j = 0;
		
		boolean foundMatch = false;
		
		while (!foundMatch && i < mainArray.length)
		{
			j=0;
			
			while (j < subArray.length && i < mainArray.length && mainArray[i] == subArray[j])
			{
				i++;
				j++;
			}
			
			foundMatch = j == subArray.length;
			
			if (!foundMatch)
				i++;
		}
		
		return foundMatch ? i-subArray.length : -1;
	}
	
	private static byte [] subArray(byte [] bytes, int start, int finish)
	{
		int size = finish - start;
		
		byte [] result = new byte[finish - start];
		
		for (int i = 0; i<size; i++)
			result[i] = bytes[start + i];
		
		return result;
	}
}
