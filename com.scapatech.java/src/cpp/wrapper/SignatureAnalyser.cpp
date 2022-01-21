#include "SignatureAnalyser.h"
#include <vector>
#include <stdio.h>

using namespace std;

SignatureAnalyser::SignatureAnalyser()
{

}

SignatureAnalyser::~SignatureAnalyser()
{

}

/**
 * This function takes the standard JNI signature format for objects.  For instance 
 * (Z)V means a function taking a boolean (Z) as its only argument and returning void.
 * 
 */
void SignatureAnalyser::analyseSignature( char * signature )
{
	int inObject = 0;
	int inArray = 0;

	//
	// Get rid of anything currently stored in the array
	//
	signatures.clear();

	//
	// The format we are expecting to see is 
	//
	for ( int i=0; ; i++ )
	{
		char c = signature[ i ];

		if ( c == '(' )
		{
			//
			// We are starting the area we are interested in.  We just go on to the
			// next value
			//
			// Flick off the object switch, just in case it's been set
			//
			inObject = 0;

		}
		else if ( c == ')' )
		{
			//
			// We are finishing the input parameters area, so we can just finish
			//
			break;
		}
		if ( ( inObject ) && ( c != ';' ) )
		{
			//
			// We're inside a class name and don't need to write anything
			//
		}
		else if ( c == ';' )
		{
			//
			// We're at the end of the class name.  Next time we'll be interested again
			//
			inObject = 0;

			if ( inArray )
			{
				inArray = 0;
			}
		}
		else if ( c == 'L' )
		{
			//
			// Object		L
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_OBJECT );
			}

			//
			// That this is an object is all we're really interested in, but flicking the
			// switch means we will be ignoring the rest of the class name
			//
			inObject = 1;

		}
		else if ( c == 'Z' )
		{
			//
			// boolean      Z
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_BOOLEAN );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'B' )
		{
			//
			// byte         B
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_BYTE );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'C' )
		{
			//
			// char         C
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_CHAR );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'D' )
		{
			//
			// double       D
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_DOUBLE );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'F' )
		{
			//
			// float        F
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_FLOAT );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'I' )
		{
			//
			// int          I
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_INT );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'J' )
		{
			//
			// long         J
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_LONG );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'L' )
		{
			//
			// object       L
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_OBJECT );
				inObject = 1;
			}
		}
		else if ( c == 'S' )
		{
			//
			// short        S
			//
			if ( !inArray )
			{
				signatures.push_back( JAVA_SHORT );
			}
			else
			{
				inArray = 0;
			}
		}
		else if ( c == 'V' )
		{
			//
			// void         V
			//
			// Don't believe we can get here, but we just ignore it and it'll be fine
			//
		}
		else if ( c == '[' )
		{
			//
			// array        [
			//
			// An array is an object
			//
			signatures.push_back( JAVA_OBJECT );
			inArray = 1;
		}
		else
		{

		}
	}
}

vector< int >		SignatureAnalyser::getItems()
{
	return signatures;
}

/**
 * Gets the number of items found in the last analysed signature
 */
int		SignatureAnalyser::getItemsSize()
{
	return signatures.size();
}

/**
 * Gets the numth item stored in the breakdown of the signature.  Returns -1 if 
 * num is out of bounds
 */
int		SignatureAnalyser::getItem( int num )
{
	if ( ( num < signatures.size() ) && ( num >= 0 ) )
	{
		return signatures[ num ];
	}
	else
	{
		return -1;
	}
}

void	SignatureAnalyser::printSignature()
{
	printf( "Balanquo printing signature\n" );

	for ( int i=0; i<signatures.size(); i++ )
	{
		int num = signatures[ i ];

		char str[  13 ];
		if ( num == JAVA_BOOLEAN )
		{
			strcpy( str, "JAVA_BOOLEAN" );
		}
		else if ( num == JAVA_BYTE )
		{
			strcpy( str, "JAVA_BYTE" );
		}
		else if ( num == JAVA_CHAR )
		{
			strcpy( str, "JAVA_CHAR" );
		}
		else if ( num == JAVA_DOUBLE )
		{
			strcpy( str, "JAVA_DOUBLE" );
		}
		else if ( num == JAVA_FLOAT )
		{
			strcpy( str, "JAVA_FLOAT" );
		}
		else if ( num == JAVA_INT )
		{
			strcpy( str, "JAVA_INT" );
		}
		else if ( num == JAVA_LONG )
		{
			strcpy( str, "JAVA_LONG" );
		}
		else if ( num == JAVA_OBJECT )
		{
			strcpy( str, "JAVA_OBJECT" );
		}
		else if ( num == JAVA_SHORT )
		{
			strcpy( str, "JAVA_SHORT" );
		}

		printf( "    %s\n", str );
	}

	printf( "\n" );
}

/*
		// boolean      Z
		// byte         B
		// char         C
		// double       D
		// float        F
		// int          I
		// long         J
		// object       L
		// short        S
		// void         V
		// array        [   	
		
    	if ( className.equals( "boolean"  ) )
    	{	
    		return "Z";
    	}
    	else if ( className.equals( "byte"  ) )
    	{
    		return "B";
    	}
    	else if ( className.equals( "char"  ) )
    	{
    		return "C";
    	}
    	else if ( className.equals( "double"  ) )
    	{
    		return "D";
    	}
    	else if ( className.equals( "float"  ) )
    	{
    		return "F";
    	}
		else if ( className.equals( "int" ) )
    	{
    		return "I";
    	}
		else if ( className.equals( "long" ) )
    	{
    		return "J";
    	}
		else if ( className.equals( "short" ) )
    	{
    		return "S";
    	}
		else if ( className.equals( "void" ) )
    	{
    		return "V";
    	}
    	else
    	{
    		return  "L" + className.replace( '.', '/' ) + ";";
    	}
*/