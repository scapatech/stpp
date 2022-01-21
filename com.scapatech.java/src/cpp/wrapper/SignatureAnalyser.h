#ifndef __SIGNATUREANALYSER__
#define __SIGNATUREANALYSER__

#include <vector>

#define JAVA_BOOLEAN	1
#define JAVA_BYTE		2
#define JAVA_CHAR		3
#define JAVA_DOUBLE		4
#define JAVA_FLOAT		5
#define JAVA_INT		6
#define JAVA_LONG		7
#define JAVA_OBJECT		8
#define JAVA_SHORT		9


using namespace std;

class SignatureAnalyser
{
	private:	

		vector< int > signatures;
	public:

		SignatureAnalyser::SignatureAnalyser();
		SignatureAnalyser::~SignatureAnalyser();

		void	SignatureAnalyser::analyseSignature( char * signature );

		int				SignatureAnalyser::getItem( int num );
		vector< int >	SignatureAnalyser::getItems();
		int				SignatureAnalyser::getItemsSize();

		void	SignatureAnalyser::printSignature();
};


#endif
