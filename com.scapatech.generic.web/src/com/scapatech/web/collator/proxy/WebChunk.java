package com.scapatech.web.collator.proxy;

import com.scapatech.web.collator.WebCollatorException;

public final class WebChunk
{
	private int			m_int_size = 0;
	private String		m_string_size = null;	
	private String		m_string_chunk = null;	
	private String		m_complete_chunk = null;
	
	private WebChunk()
	{
	}
	
	public WebChunk(String string_size,
					 String string_chunk)throws WebCollatorException
	{
		m_string_size = string_size;
		m_string_chunk = string_chunk;						
		
		try
		{
			m_int_size = Integer.parseInt(m_string_size,
										  16);
		}
		catch(Throwable thr)
		{
			throw (new WebCollatorException(thr));
		}
		
		StringBuffer temp_buffer = new StringBuffer();
		temp_buffer.append(m_string_size);
		temp_buffer.append("\r\n");//$NON-NLS-1$
		
		if(m_int_size != 0)
		{
			temp_buffer.append(m_string_chunk);
			temp_buffer.append("\r\n");//$NON-NLS-1$
		}
		
		m_complete_chunk = temp_buffer.toString();
	}
	
	public final int getIntSize()
	{
		return (m_int_size);
	}
	
	public final String getStringSize()
	{
		return (m_string_size);
	}
	
	public final String getChunkBody()
	{
		return (m_string_chunk);
	}
	
	public final String getCompleteChunk()
	{
		return (m_complete_chunk);
	}
	
	public final void setIntSize(int int_size)
	{
		m_int_size = int_size;
	}
	
	public final void setStringSize(String string_size)
	{
		m_string_size = string_size;
	}
	
	public final void setChunkBody(String string_chunk)
	{
		m_string_chunk = string_chunk;
	}
	
	public final void setCompleteChunk(String complete_chunk)
	{
		m_complete_chunk = complete_chunk;
	}
}