#include "ArgList.h"
#include <jni.h>

ArgList::ArgList()
{
}

/**
 * Destructor clears the memory of all the objects created by this ArgList
 */
ArgList::~ArgList()
{
	freeValues();
}

/**
 * Add a boolean to the ArgList
 *
 * @param z Any boolean
 */
void		ArgList::addBoolean( jboolean z )
{
	jvalue * jv = new jvalue;
	jv->z = z;

	vValues.push_back( jv );
}

/**
 * Add a byte to the ArgList
 *
 * @param b Any byte
 */
void		ArgList::addByte( jbyte b )
{
	jvalue * jv = new jvalue;
	jv->b = b;

	vValues.push_back( jv );
}

/**
 * Add a char to the ArgList
 *
 * @param c Any char
 */
void		ArgList::addChar( jchar c )
{
	jvalue * jv = new jvalue;
	jv->c = c;

	vValues.push_back( jv );
}

/**
 * Add a double to the ArgList
 *
 * @param d Any double
 */
void		ArgList::addDouble( jdouble d )
{
	jvalue * jv = new jvalue;
	jv->d = d;

	vValues.push_back( jv );
}

/**
 * Add a float to the ArgList
 *
 * @param f Any float
 */
void		ArgList::addFloat( jfloat f )
{
	jvalue * jv = new jvalue;
	jv->f = f;

	vValues.push_back( jv );
}

/**
 * Add an int to the ArgList
 *
 * @param i Any int
 */
void		ArgList::addInt( jint i )
{
	jvalue * jv = new jvalue;
	jv->i = i;

	vValues.push_back( jv );
}

/**
 * Add a long to the ArgList
 *
 * @param j Any long
 */
void		ArgList::addLong( jlong j )
{
	jvalue * jv = new jvalue;
	jv->j = j;

	vValues.push_back( jv );
}

/**
 * Add an object to the ArgList
 *
 * @param l Any object
 */
void		ArgList::addObject( jobject * l )
{
	jvalue * jv = new jvalue;
	jv->l = *l;

	vValues.push_back( jv );
}

/**
 * Add a string to the ArgList
 *
 * @param s Any jstring
 */
void		ArgList::addString( jstring * s )
{
	jvalue * jv = new jvalue;
	jv->l = *s;

	vValues.push_back( jv );
}

/**
 * Add a short to the ArgList
 *
 * @param s Any short
 */
void		ArgList::addShort( jshort s )
{
	jvalue * jv = new jvalue;
	jv->s = s;

	vValues.push_back( jv );
}

void		ArgList::display()
{
	printf( "ArgList.display() was called\n" );
}

/**
 * Clears the various objects created by this class
 */
void		ArgList::freeValues()
{
	//
	// The usedReturns vector contains jvalue arrays which have been used for function
	// calls.
	//
	while ( usedReturns.size() > 0 )
	{
		jvalue * val = usedReturns[ usedReturns.size() - 1 ];
		delete[] val;
		usedReturns.pop_back();
	}
	usedReturns.clear();
	
	//
	// The vValues vector contains jvalue pointers which have been allocated on the fly
	//
	while ( vValues.size() > 0 )
	{
		jvalue * val = vValues[ vValues.size() - 1  ];
		delete val;
		vValues.pop_back();
	}
}

/**
 * Gets the stored jvalues as an array
 */
jvalue *	ArgList::getValues()
{
	//
	// Create the return array
	//
	jvalue * jvalueA = 0;
	jvalueA = new jvalue[ vValues.size() ];
	if ( jvalueA == 0 )
	{
		printf( "ArgList.getValues() - unable to allocate space for return array\n" );
		return 0;
	}

	//
	// Go through the vValues vector, and put its members into the jvalue array
	//
	for ( int i=0; i<vValues.size(); i++ )
	{
		jvalueA[ i ] = *( vValues[ i ] );
		 
	}

	//
	// This class remains responsible for deallocating the memory of the return array
	//
	usedReturns.push_back( jvalueA );

	return jvalueA;
}

/**
 * Sets the array of jvalues.  Returns 0 if unable to allocate the memory.
 *
 * @return 0 If allocation was successful, 1 otherwise
 */
int	ArgList::setValues()
{
//	if ( pValues != 0 )
	//{
		////
		// If valueA is not zero, then it has already been allocated.  So
		// we must deallocate the existing array before proceeding
		//
		//freeValues();
	//}

	//
	// Now do our allocation
	//
/*	pValues = new jvalue[ vValues.size() ];
	if ( pValues == 0 )
	{
		printf( "Unable to allocate memory in ArgList.getArray()" );
		return 1;
	}
*/
	return 0;
}

