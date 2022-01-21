#ifndef __ARGLIST__
#define __ARGLIST__

#include <vector>
#include <jni.h>

using namespace std;

class ArgList
{
		vector<jvalue *>	vValues;
		std::vector<jvalue *>	usedReturns;


	public:
		ArgList::ArgList();
		ArgList::~ArgList();

		void		ArgList::addBoolean( jboolean z );
		void		ArgList::addByte( jbyte b );
		void		ArgList::addChar( jchar c );
		void		ArgList::addDouble( jdouble d );
		void		ArgList::addFloat( jfloat f );
		void		ArgList::addInt( jint i );
		void		ArgList::addLong( jlong j );
		void		ArgList::addObject( jobject * l );
		void		ArgList::addShort( jshort s );
		void		ArgList::addString( jstring * s );
		void		ArgList::display();

		void		ArgList::freeValues();

		int			ArgList::setValues();
		jvalue *	ArgList::getValues();
};

#endif /* __ARGLIST__ */
