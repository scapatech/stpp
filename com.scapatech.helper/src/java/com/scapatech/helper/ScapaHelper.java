package com.scapatech.helper;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.GZIPInputStream;

public final class ScapaHelper
{
	private ScapaHelper()
    {
    }		    	
	
	public static final String gunzip(byte[] str)throws Throwable
	{
		GZIPInputStream gin = new GZIPInputStream(new ByteArrayInputStream(str));
        int gz = -1;
        StringBuilder newSB = new StringBuilder();
 
        while((gz=gin.read()) != -1){
        	newSB.append((char)gz);
        }
 
        gin.close();
        
        return newSB.toString();
	}
	
	public static final String replace2(final String	buffy,
										final String	remove_string,
										final String	replacement,
										final int		case_insensitive)throws Throwable
	{
	    boolean b = false;
	    StringBuffer rtn = new StringBuffer();
	    Pattern p = null;
	    
	    if(case_insensitive != 0)
        {
			p = Pattern.compile(remove_string,
								(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
        }
	    else
        {
        	p = Pattern.compile(remove_string,
								Pattern.DOTALL);
        }
	    
	    Matcher m = p.matcher(buffy);
	    
	    while(m.find())
	    {
	        b = true;
	        m.appendReplacement(rtn,
								replacement);//$NON-NLS-1$
	    }
	    
	    if(b)
	    {
	    	m.appendTail(rtn);
	    }
	    else
	    {
	        rtn = new StringBuffer(buffy);
	    }
	    
	    return (rtn.toString());
	}
	
	public static final String removeString(final String	buffy,
											final String	remove_string,
											final int		case_insensitive)throws Throwable
	{
	    boolean b = false;
	    StringBuffer rtn = new StringBuffer();
	    Pattern p = null;
	    
	    if(case_insensitive != 0)
        {
			p = Pattern.compile(remove_string,
								(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
        }
	    else
        {
        	p = Pattern.compile(remove_string,
								Pattern.DOTALL);
        }
	    
	    Matcher m = p.matcher(buffy);
	    
	    while(m.find())
	    {
	        b = true;
	        m.appendReplacement(rtn,
								"");//$NON-NLS-1$
	    }
	    
	    if(b)
	    {
	    	m.appendTail(rtn);
	    }
	    else
	    {
	        rtn = new StringBuffer(buffy);
	    }
	    
	    return (rtn.toString());	    	    
	}			
	
	public static final String[] parseString(final String		search_string,
											 final String		start_reg_exp_string,
											 final String		end_reg_exp_string,
											 final int			case_insensitive)throws Throwable
	{	    	    
		StringBuffer s = new StringBuffer().append("(");//$NON-NLS-1$
		s.append(start_reg_exp_string);
		s.append(")(.*?)(");//$NON-NLS-1$
		s.append(end_reg_exp_string);
		s.append(")");//$NON-NLS-1$	
		
		Pattern p = null;
		
		if(case_insensitive != 0)
		{		    		    
			p = Pattern.compile(s.toString(),
								(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
		}
		else
		{		    		    
			p = Pattern.compile(s.toString(),
								Pattern.DOTALL);
		}
		
		Matcher m = p.matcher(search_string);
		ArrayList list = new ArrayList();
		
		while(m.find())
		{
		    list.add(m.group(2));		    		    		    
		}
		
		if(!(list.size() > 0))
		{		    		    
		    return (new String[0]);
		}				
		
		String[] rtn = new String[list.size()];
		
		for(int a=0; a<list.size(); a++)
		{		    		    
		    rtn[a] = (String)list.get(a);
		}
		
	    return (rtn);
	}
	
	public static final String[] parseString2(final String	search_string,
											  final String	reg_exp_string,
											  final int		group,
											  final int		case_insensitive)throws Throwable
	{	    	    	   	    
		Pattern p = null;				
		
		if(case_insensitive != 0)
		{
			p = Pattern.compile(reg_exp_string,
								(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
		}
		else
		{
			p = Pattern.compile(reg_exp_string,
								Pattern.DOTALL);
		}
		
		Matcher m = p.matcher(search_string);
		ArrayList list = new ArrayList();
		
		while(m.find())
		{		    		    
		    list.add(m.group(group));
		}
		
		if(!(list.size() > 0))
		{
		    return (new String[0]);
		}				
		
		String[] rtn = new String[list.size()];
		
		for(int a=0; a<list.size(); a++)
		{		    		    
		    rtn[a] = (String)list.get(a);		    		    
		}
		
	    return (rtn);
	}		
		
	public static final boolean compareURLs(String	u1,
											String	u2)throws Throwable
	{	    	    
		u1 = dropHost(u1);
		u2 = dropHost(u2);		
		
	    String reg_exp = "([^?=;&]*)=[^?=;&]*";//$NON-NLS-1$
	    Pattern p = Pattern.compile(reg_exp,
									(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
	    Matcher m1 = p.matcher(u1);
		ArrayList list1 = new ArrayList();
		
		while(m1.find())
		{			  
		    list1.add(m1.group(1));
		}
						
		Matcher m2 = p.matcher(u2);
		ArrayList list2 = new ArrayList();
		
		while(m2.find())
		{
		    list2.add(m2.group(1));
		}
		
		if((list1.size() > 0) && (list2.size() > 0))
		{
			if(list1.size() == list2.size())
			{
			    for(int a=0; a<list1.size(); a++)
			    {
			        if(!((String)list1.get(a)).equals(((String)list2.get(a))))
			        {
			            return (false);
			        }
			    }
			    
				return (true);
			}
		}
			
	    return (false);
	}
			
	public final static String dropHost(final String s)throws Throwable
	{
	    if(!s.toLowerCase().startsWith("http://") && !s.toLowerCase().startsWith("https://"))//$NON-NLS-1$ $NON-NLS-2$
	    {
	        return (s);
	    }
	    
	    String reg_exp = "http[s]?://[^/]*(.*)";//$NON-NLS-1$
	    Pattern p = Pattern.compile(reg_exp,
									(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
	    Matcher m1 = p.matcher(s);
	    m1.find();
		return (m1.group(1));
	}

	public final static String getHost(final String s)throws Throwable
	{
	    if(!s.toLowerCase().startsWith("http://") && !s.toLowerCase().startsWith("https://"))//$NON-NLS-1$ $NON-NLS-2$
	    {
	        return ("");
	    }
	    
	    return ((getHostObj(s)).getHost());
	}
	
	public final static String getPort(final String s)throws Throwable
	{	
	    if(!s.toLowerCase().startsWith("http://") && !s.toLowerCase().startsWith("https://"))//$NON-NLS-1$ $NON-NLS-2$
	    {
	        return ("");
	    }
	    
		return ((getHostObj(s)).getPort());
	}

	public final static Host getHostObj(final String s)throws Throwable
	{
	    if(!s.toLowerCase().startsWith("http://") && !s.toLowerCase().startsWith("https://"))//$NON-NLS-1$ $NON-NLS-2$
	    {
	        return (null);
	    }
	    
	    String reg_exp = "http[s]?://([^/]*).*";//$NON-NLS-1$
	    Pattern p = Pattern.compile(reg_exp,
									(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
	    Matcher m1 = p.matcher(s);
	    m1.find();	    
		return (new Host(s, m1.group(1)));
	}
	
	public static final class Host
	{
	    private String	m_host = null;
	    private String	m_port = null;
	    
	    private Host()
	    {
	    }
	    
	    public Host(final String s1,
					final String s2)throws Throwable
	    {	        
	        if(s2.indexOf(":") != -1)//$NON-NLS-1$
	        {
	            String reg_exp = "([^:]*):(.*)";//$NON-NLS-1$
			    Pattern p = Pattern.compile(reg_exp,
											(Pattern.CASE_INSENSITIVE | Pattern.DOTALL));
			    Matcher m1 = p.matcher(s2);
			    m1.find();
			    m_host = m1.group(1);
			    m_port = m1.group(2);
	        }
	        else
	        {
	        	m_host = s2;
	        	
	        	if(s1.indexOf("https://") != -1)//$NON-NLS-1$
	        	{
	        	    m_port = "443";//$NON-NLS-1$
	        	}
	        	else
	        	{
	        	    m_port = "80";//$NON-NLS-1$
	        	}
	        }
	    }
	    
	    public final String getHost()
	    {
	        return (m_host);
	    }
	    
	    public final String getPort()
	    {
	        return (m_port);
	    }
	}
}