package com.scapatech.utils;

public class SQLUtils
{
	public static String getSQLClause(String lhs, String [] rhs)
	{
		StringBuffer clause = new StringBuffer(lhs);

		if (rhs.length == 1)
			clause.append("=" + rhs[0]);
		else
		{
			clause.append(" IN (");
			for (int i=0; i<rhs.length; i++)
				clause.append((i==0?"":",") + rhs[i]);
			clause.append(")");
		}
		clause.append("\n");
		
		return clause.toString();
	}
}
