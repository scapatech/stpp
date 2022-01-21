#ifndef __PAIRVALUE__
#define __PAIRVALUE__

class PairValue
{
	private:
		char*	m_p_key;
		char*	m_p_value;
		int		m_value_only;

	public:
		PairValue::PairValue();
		PairValue::PairValue(char* v);
		PairValue::PairValue(char* k, char* v);
		PairValue::~PairValue();
		void PairValue::setKey(char* k);
		void PairValue::setValue(char* v);
		char* PairValue::getKey();
		char* PairValue::getValue();
		int PairValue::hasValue();
};

#endif