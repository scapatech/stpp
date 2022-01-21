#include "PairValue.h"
#include <stdlib.h>

PairValue::PairValue()
{
	m_p_key = NULL;
	m_p_value = NULL;
	m_value_only = 1;
}

PairValue::PairValue(char* v)
{
	m_p_key = NULL;
	m_p_value = v;
	m_value_only = 1;
}

PairValue::PairValue(char* k, char* v)
{
	m_p_key = k;
	m_p_value = v;
	m_value_only = 0;
}

PairValue::~PairValue()
{
	if(m_value_only == 0)
	{
		if(m_p_key != NULL)
		{
			free(m_p_key);
		}
	}

	if(m_p_value != NULL)
	{
		free(m_p_value);
	}
}

void PairValue::setKey(char* k)
{
	m_p_key = k;
}

void PairValue::setValue(char* v)
{
	m_p_value = v;
}

char* PairValue::getKey()
{
	return (m_p_key);
}

char* PairValue::getValue()
{
	return (m_p_value);
}

int PairValue::hasValue()
{
	return (m_value_only);
}