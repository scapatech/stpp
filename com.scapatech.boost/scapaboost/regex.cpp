#include "stdafx.h"
#include <string>
#include "boost/regex.hpp"
#include <iostream>

extern "C" __declspec(dllexport) bool BoostRegexReplace(const char* source, char* replaced, unsigned int* capacity, char* regex, char* replacement, bool case_insensitive)
{
	bool result = false;

	try
	{
		std::string ss_source(source);
		std::string ss_replacement(replacement);

		//boost::regex re(regex, case_insensitive ? boost::regex::basic|boost::regex::icase : boost::regex::basic);

		boost::regex re(regex);
		boost::regex ire(regex, boost::regex::icase);

		std::string ss_result = boost::regex_replace(ss_source, case_insensitive ? ire : re, ss_replacement);

		if (ss_result.size() <= *capacity)
		{
			const char* _replaced = ss_result.c_str();

			sprintf(replaced, "%s\0", _replaced);

			result = true;
		}

		*capacity = (unsigned int)ss_result.size();
	}
	catch (boost::bad_expression)
	{
		std::cerr << "ScapaBoost::BoostRegexReplace Error - boost::bad-expression - Expression:[" << regex << "]\n";
	}
	catch (...)
	{
		std::cerr << "ScapaBoost::BoostRegexReplace Error - unexpected exception - Expression:[" << regex << "]\n";
	}

	return result;
}

extern "C" __declspec(dllexport) bool BoostRegexSearch(const char* source, const char* regex, int* occurrence, char** resultBuffers, int* resultBufferSizes, int* matchingGroupCount)
{
	bool result = FALSE;

	try
	{
		boost::regex reg(regex);
		std::string subject(source);
		const boost::sregex_iterator End;
		int matchCount = 0;

		for (boost::sregex_iterator iterator(subject.begin(), subject.end(), reg); iterator != End && matchCount < *occurrence; ++iterator)
		{
			// The 'occurence' argument is a pointer to an int representing which match/occurrence is required.
			// It is 1-based - its value should always be 1 or greater. A value 1 means the 1st occurrence is required.
			// If the actual match count is less than the required occurrence, the arg is used to return the actual match count.

			if (++matchCount == *occurrence)
			{
				boost::smatch what;
				std::string tmp((*iterator)[0]);

				if (boost::regex_match(tmp, what, reg, boost::match_extra))
				{
					unsigned groupCount = what.size();

					//std::cout << "Match - groupcount " << groupCount << "\n";

					if ((unsigned int)*matchingGroupCount <= groupCount)
					{
						result = TRUE;

						//std::cout << "** Match found **\n   " << groupCount << " Sub-Expressions:\n";

						for (int i = 0; i < *matchingGroupCount && result; i++)
						{
							//std::cout << "      $" << i << " = \"" << what[i] << "\"   Len:" << what[i].length() << "\n";

							if (what[i].length() < resultBufferSizes[i])
							{
								sprintf(resultBuffers[i], "%s\0", what[i].str().c_str());
							}
							else
							{
								result = FALSE;
								resultBufferSizes[i] = what[i].length() + 1;
							}
						}
					}
					else
						*matchingGroupCount = groupCount;
				}
			}
		}

		*occurrence = matchCount;
	}
	catch (boost::bad_expression)
	{
		std::cerr << "ScapaBoost::BoostRegexSearch Error - boost::bad-expression - Expression:[" << regex << "]\n";
	}
	catch (...)
	{
		std::cerr << "ScapaBoost::BoostRegexSearch Error - unexpected exception - Expression:[" << regex << "]\n";
	}

	return result;
}
