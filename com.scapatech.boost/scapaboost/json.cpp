#include "stdafx.h"
#include <string>
#include <iostream>
#include "jni.h"
#include <boost/property_tree/ptree.hpp>
#include <boost/property_tree/json_parser.hpp>
#include <boost/foreach.hpp>
#include "utilities_java.h"

bool queryTree(boost::property_tree::ptree &pt, int indent, const char* query, const char* matchDesc, BOOL* matched, char* buf, int* capacity, char** err, BOOL debug);
bool nextQueryPathSegment(const char* query, const char* matchDesc, char** segmentName, int* segmentIndex, const char** nextSegment, char** err, BOOL debug);
bool processMatch(boost::property_tree::ptree::value_type &v, int indent, const char* matchDesc, const char* queryRemains, BOOL* matched, char* buf, int* capacity, char** err, BOOL debug);

void printQuery(const char* query);
void printTree(boost::property_tree::ptree &pt, int indent);
void printProperty(boost::property_tree::ptree::value_type &v, int index, int indent);

extern "C" __declspec(dllexport) BOOL BoostJSONQuery(const char* source, const char* queryStr, char* buf, int* capacity, char** err, BOOL debug)
{
	BOOL matched = FALSE;

	if (queryStr && strlen(queryStr))
	{
		try
		{
			boost::property_tree::ptree pt;

			std::string s(source);
			std::stringstream ss(s);

			boost::property_tree::read_json(ss, pt);	// Parse the source JSON string into a boost property tree object

			queryTree(pt, 0, queryStr, "", &matched, buf, capacity, err, debug);		// Perform the query string against the tree object
		}
		catch (std::exception const& e)
		{
			*err = (char*)realloc(*err, sizeof(char) * (strlen(e.what()) + 32));
			sprintf(*err, "Invalid JSON - %s.\0", e.what());

			if (debug)
				std::cout << *err << std::endl;
		}
	}
	else
	{
		unsigned int len = strlen(source);
		
		if (debug)
			std::cout << "No query specified - Returning JSON source - Len:[" << len << "], Buffer-Capacity:[" << *capacity << "]" << std::endl;

		if (len <= (unsigned int)*capacity)
		{
			sprintf(buf, "%s\0", source);
			matched = TRUE;
		}
		else
		{
			memcpy(buf, source, sizeof(char) * *capacity);
			memset(buf + (sizeof(char) * *capacity), 0, 1);

			*err = (char*)realloc(*err, sizeof(char) * 256);
			sprintf(*err, "No query specified - Returning JSON source - Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised).\0", len, *capacity);

			if (debug)
				std::cout << *err << std::endl;
		}

		*capacity = len;
	}

	return matched;
}

/*
 * Executes the supplied query against the supplied propertyTree
 *
 * Function uses recursion to traverse the propertyTree in accordance with the query, which is a dot.delimited path string.
 * The query (path) is progressively processed (parsed and reduced), segment by segment, at each level of recursion.
 * Where a query path segment specifies an array index, the traversal down the tree to the matched array children all happens within one iteration of this function (i.e. we're not using recursion to match array indexes, only named-element path segments)
 * The indent argument is used for presentation purposes, if the tree content is to be logged, as is the matchDesc argument which is used to keep track of, and present, the resolved query so far.
 * The matched argument is a simple boolean that gets set true if/when the query is successful, and the buf and capacity arguments are used to store the result data.
 * The err argument is used to pass back an error message, if any.
 * The debug argument controls whether or not progress and error information is printed to stdout.
 */
bool queryTree(boost::property_tree::ptree &propertyTree, int indent, const char* query, const char* matchDesc, BOOL* matched, char* buf, int* capacity, char** err, BOOL debug)
{
	bool searching = true;	// Should remain true as long as we haven't either found a match or hit a fatal problem

	if ((searching = query != NULL)) // Check that we have a query
	{
		char* matchName = NULL;
		int matchIndex = -1;
		const char* queryRemains = NULL;

		if ((searching = nextQueryPathSegment(query, matchDesc, &matchName, &matchIndex, &queryRemains, err, debug))) // Parse off the next path-segment name and array-index
		{
			// Create a handy (for logging) descriptor of the query so far - the last segment of which is what we're currently matching with.
			char* myMatchDesc = (char*)malloc(sizeof(char) * (strlen(matchName) + strlen(matchDesc) + 16));
			if (strlen(matchName) > 0)
				sprintf(myMatchDesc, "%s%s%s\0", matchDesc, (strlen(matchDesc) > 0 ? "." : ""), matchName);
			else // Must be an un-named array
				sprintf(myMatchDesc, "%s%s%s[%d]\0", matchDesc, (strlen(matchDesc) > 0 ? "." : ""), matchName, matchIndex);

			try
			{
				int index = 1;
				BOOST_FOREACH(boost::property_tree::ptree::value_type &value, propertyTree) // Iterate through the children of the supplied propertyTree, looking for a name match
				{
					int matchCode = 0;	// 0 means no-match, 1 means matched-by-name, 2 means matched-by-index. Normally we're matching-by-name at this level, but the un-named root array element is a special case where we match by name AND index together

					if (debug)
					{
						printProperty(value, index, indent);
						std::cout << "\t\t\t\tMatching('" << myMatchDesc << "')";
					}

					//if (value.first.compare(matchName) == 0)				// The element name matches the one specified in the query
					if (PathMatchSpecA(value.first.c_str(), matchName))		// PathMatchSpecA allows us to support wildcard name-matching (using * and ? characters)
					{
						if (value.first.empty())					// Valid element name could be empty string, but only in the special case where the root element is the un-named array
						{
							if (matchIndex == index)
							{
								matchCode = 2;

								if (debug)
									std::cout << " - *MATCH*\t:-]" << std::endl;
							}
							else if (debug)
								std::cout << " - No match\t:-[" << std::endl;
						}
						else
						{
							matchCode = 1;

							if (debug)
								std::cout << " - *MATCH*\t:-)" << std::endl;
						}
					}
					else if (debug)
						std::cout << " - No match\t:-(" << std::endl;

					if (searching)
					{
						if (matchCode == 1) // Matched by name
						{
							if (matchIndex > 0)	// Matched by name, with an array index also specified in the query (so the matched node should/must be an array)
							{
								if (strlen(matchName) > 0)
									sprintf(myMatchDesc, "%s[%d]\0", myMatchDesc, matchIndex);

								if (value.second.data().empty())	// Check its an array (or at least an object)
								{
									int arrayIndex = 1;
									BOOST_FOREACH(boost::property_tree::ptree::value_type &arrayValue, value.second)	// Iterate through the array children, looking for an index match
									{
										if (debug)
										{
											printProperty(arrayValue, arrayIndex, indent + 1);

											std::cout << "\t\t\t\tMatching('" << myMatchDesc << "')";
										}

										if ((searching = arrayValue.first.empty()))	// first should always be empty for items in an array
										{
											if (arrayIndex == matchIndex)
											{
												if (debug)
													std::cout << " - *MATCH*\t:-]" << std::endl;

												searching = processMatch(arrayValue, indent + 2, myMatchDesc, queryRemains, matched, buf, capacity, err, debug);
											}
											else if (debug)
												std::cout << " - No match\t:-[" << std::endl;
										}
										else
										{
											searching = false;

											*err = (char*)realloc(*err, sizeof(char) * (strlen(myMatchDesc) + strlen(matchName) + arrayValue.first.length() + 160));
											sprintf(*err, "Query-Failure - Cannot match '%s' - '%s' is not an array because its child-element[%d] has a name ('%s').\0", myMatchDesc, matchName, arrayIndex, arrayValue.first.c_str());

											if (debug)
												std::cout << " - " << *err << std::endl;
										}

										arrayIndex++;

										if (!searching)
											break;
									}

									if (searching && matchIndex > arrayIndex - 1)
									{
										searching = false;

										*err = (char*)realloc(*err, sizeof(char) * (strlen(myMatchDesc) + 160));
										sprintf(*err, "Query-Failure - Cannot match '%s' - Requested array index (%d) exceeds max available array index (%d).\0", myMatchDesc, matchIndex, arrayIndex - 1);

										if (debug)
											std::cout << *err << std::endl;
									}
								}
								else
								{
									searching = false;

									*err = (char*)realloc(*err, sizeof(char) * (strlen(myMatchDesc) + strlen(matchName) + 64));
									sprintf(*err, "Query-Failure - Cannot match '%s' - '%s' is not an array.\0", myMatchDesc, matchName);
									
									if (debug)
										std::cout << *err << std::endl;
								}
							}
							else // Matched purely by name (no array index specified in the query)
								searching = processMatch(value, indent + 1, myMatchDesc, queryRemains, matched, buf, capacity, err, debug);
						}
						else if (matchCode == 2) // Matched by array index of un-named root array
							searching = processMatch(value, indent + 1, myMatchDesc, queryRemains, matched, buf, capacity, err, debug);
					}

					index++;

					if (!searching)
						break;
				} // End of main BOOST_FOREACH loop

				if (!(*matched) && searching)
				{
					searching = false;

					if (strlen(matchName) == 0) // Must be un-named array
					{
						*err = (char*)realloc(*err, sizeof(char) * (strlen(myMatchDesc) + 128));
						sprintf(*err, "Query-Failure - Cannot match '%s' - Requested array index (%d) exceeds max available array index (%d).\0", myMatchDesc, matchIndex, index - 1);
					}
					else
					{
						*err = (char*)realloc(*err, sizeof(char) * (strlen(myMatchDesc) + 96));
						sprintf(*err, "Query Failure - Cannot match '%s' - No match found!\0", myMatchDesc);
					}
					
					if (debug)
						std::cout << *err << std::endl;
				}
			}
			catch (std::exception const& e)
			{
				searching = false;

				*err = (char*)realloc(*err, sizeof(char) * (strlen(e.what()) + strlen(myMatchDesc) + 96));
				sprintf(*err, "Query Failure - Unexpected exception matching '%s' - %s.\0", myMatchDesc, e.what());

				if (debug)
					std::cout << *err << std::endl;
			}

			free(myMatchDesc);
		}

		free(matchName);
	}

	return searching;
}

/*
 * Processes a match at a certain level in the tree.
 *
 * Used as part of its recursive logic by queryTree() function.
 *
 * Depending on the nature of the tree node (whether its a structured or simple value), and whether or not we've reached the end of the query path, one of several things can occur; good-match-found, continue-searching, or bad-match-found.
*/
bool processMatch(boost::property_tree::ptree::value_type &v, int indent, const char* matchDesc, const char* queryRemains, BOOL* matched, char* buf, int* capacity, char** err, BOOL debug)
{
	bool searching = true;

	if ((searching = v.second.data().empty()))
	{
		if ((searching = queryRemains != NULL))
			searching = queryTree(v.second, indent, queryRemains, matchDesc, matched, buf, capacity, err, debug);
		else
		{
			*err = (char*)realloc(*err, sizeof(char) * (strlen(matchDesc) + 256));
			sprintf(*err, "Query-Failure - Failed to reach a leaf node - Matched '%s', but its value is a complex structure (object or array) and the end of the query has been reached.\0", matchDesc);
			
			if (debug)
				std::cout << *err << std::endl;
		}
	}
	else
	{
		unsigned int len = v.second.data().length();

		if (queryRemains == NULL)
		{
			if (debug)
				std::cout << "Matched - " << matchDesc << " - Result:['" << v.second.data() << "'] - Len:[" << v.second.data().length() << "], Buffer-Capacity:[" << *capacity << "]" << std::endl;

			if (len <= (unsigned int)*capacity)
			{
				memcpy(buf, v.second.data().c_str(), sizeof(char) * len);
				memset(buf + (sizeof(char) * len), 0, sizeof(char));

				*matched = TRUE;
			}
			else
			{
				memcpy(buf, v.second.data().c_str(), sizeof(char) * *capacity);
				memset(buf + (sizeof(char) * *capacity), 0, sizeof(char));

				*err = (char*)realloc(*err, sizeof(char) * 256);
				sprintf(*err, "Unable to get result of JSON query - Result string argument too small. Required:%d, Capacity:%d (assuming the argument is parameterised).\0", len, *capacity);
				
				if (debug)
					std::cout << *err << std::endl;
			}

			*capacity = len;
		}
		else
		{
			*err = (char*)realloc(*err, sizeof(char) * (strlen(matchDesc) + len + strlen(queryRemains) + 256));
			sprintf(*err, "Query-Failure - Premature match - Matched '%s', but its value is simple data ('%s') and the end of the query has not yet been reached (query-remains: '%s').\0", matchDesc, v.second.data().c_str(), queryRemains);
			
			if (debug)
				std::cout << *err << std::endl;
		}
	}

	return searching;
}

/*
 * Parses the next segmentName and segmentIndex off of the supplied query string, into supplied buffers.
 * There should always be a segmentName (if the supplied query is not null) since the empty string is a valid segment name
 * If no segmentIndex is specified in the query, the supplied segmentIndex buffer is set to zero.
 *
 * Returns a pointer to the next segment in the query string, which may be null if we're at the end of the query string.
 */
bool nextQueryPathSegment(const char* query, const char* matchDesc, char** segmentName, int* segmentIndex, const char** nextSegment, char** err, BOOL debug)
{
	bool searching = true;

	int bufSize = strlen(query) + 1;
	char* segment = (char*)malloc(sizeof(char) * bufSize);
	const char* separator;
	int idx;

	*nextSegment = NULL;
	
	memset(segment, 0, bufSize);

	if ((separator = strstr(query, ".")))
	{
		unsigned int len = separator - query;

		if (len > 0)
		{
			memcpy(segment, query, len);

			if (len + 1 < strlen(query))
				*nextSegment = query + (sizeof(char) * (len + 1));
		}
		else
		{
			searching = false;

			*err = (char*)realloc(*err, sizeof(char) * (strlen(query) + 48));
			sprintf(*err, "Invalid Query - Empty path segment at '%s'.\0", query);
			
			if (debug)
				std::cout << *err << std::endl;
		}
	}
	else
	{
		unsigned int len = strlen(query);
		memcpy(segment, query, sizeof(char) * len);
		memset(segment + (sizeof(char) * len), 0, sizeof(char));
		//sprintf(segment, "%s\0", query);
	}

	if (searching)
	{
		*segmentName = (char*)realloc(*segmentName, sizeof(char) * bufSize);
		sprintf(*segmentName, "%s\0", segment);
		*segmentIndex = -1;

		idx = strlen(segment) - 1;
		if (segment[idx] == ']')
		{
			while (--idx >= 0 && segment[idx] != '['){}

			if (segment[idx] == '[')
			{
				if ((sscanf(segment + (sizeof(char) * idx), "[%d]", segmentIndex) == 1))
				{
					memcpy(*segmentName, segment, idx);
					memset(*segmentName + (sizeof(char) * idx), 0, 1);

					// We used to dissallow un-named arrays except as the JSON root, but in reality it seems they can exist anywhere.
					/*if (strlen(*segmentName) == 0 && strlen(matchDesc) > 0)	// Check we don't have an un-named, non-root array
					{
						searching = false;

						*err = (char*)realloc(*err, sizeof(char) * (strlen(matchDesc) + 256));
						sprintf(*err, "Invalid Query - Cannot match '%s%s[%d]' - Query path segment '[%d]' represents an un-named array, which is only valid for the root element (the first segment in the query path).\0", matchDesc, strlen(matchDesc) ? "." : "", *segmentIndex, *segmentIndex);
						
						if (debug)
							std::cout << *err << std::endl;
					}
					else*/
					
					if (*segmentIndex <= 0)	// Check we have a valid array index
					{
						searching = false;

						*err = (char*)realloc(*err, sizeof(char) * (strlen(matchDesc) + strlen(*segmentName) + 160));
						sprintf(*err, "Invalid Query - Cannot match '%s%s%s[%d]' - Array index %d is invalid - A valid array index is any integer greater than, or equal to, 1.\0", matchDesc, strlen(matchDesc) ? "." : "", *segmentName, *segmentIndex, *segmentIndex);
						
						if (debug)
							std::cout << *err << std::endl;
					}
				}
			}
		}
	}

	free(segment);

	return searching;
}

void printQuery(const char* query)
{
	const char* tmp = query;
	const char* nextSegment = NULL;
	char * segmentName = NULL;
	int segmentIndex = 0;
	char * err = NULL;

	while (tmp != NULL && nextQueryPathSegment(tmp, "", &segmentName, &segmentIndex, &nextSegment, &err, TRUE))
	{
		std::cout << "Path Segment - Name:[" << segmentName << "] - Index:[" << segmentIndex << "]" << std::endl;
		tmp = nextSegment;
	}

	if (err != NULL)
		free(err);

	if (segmentName != NULL)
		free(segmentName);
}

void printTree(boost::property_tree::ptree &pt, int indent)
{
	try
	{
		int index = 1;

		BOOST_FOREACH(boost::property_tree::ptree::value_type &v, pt)
		{
			printProperty(v, index, indent);

			std::cout << std::endl;

			if (v.second.data().empty())
				printTree(v.second, indent + 1);

			index++;
		}
	}
	catch (std::exception const& e)
	{
		std::cerr << e.what() << std::endl;
	}
}

void printProperty(boost::property_tree::ptree::value_type &v, int index, int indent)
{
	for (int i = 0; i < indent; i++)
		std::cout << "\t";

	if (v.first.empty()) // Its an array element
		std::cout << "[" << index << "]";
	else
		std::cout << index << ". " << v.first;

	if (!v.second.data().empty())
		std::cout << "=" << v.second.data();
}

extern "C" JNIEXPORT jstring JNICALL Java_com_scapatech_utils_ScapaBoost_jniBoostJSONQuery(JNIEnv* env, jobject caller, jstring jJson, jstring jQuery, jboolean jDebug)
{
	jstring jResultString = NULL;
	jthrowable jniException = NULL;
	char* errMsg = NULL;

	const char* json = (const char*)env->GetStringUTFChars(jJson, 0);	// Use JNI to convert the java json string to a native string.

	if (!(jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
	{
		const char* query = (const char*)env->GetStringUTFChars(jQuery, 0);	// Use JNI to convert the java query string to a native string.

		if (!(jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
		{
			int i = 0;
			int INITIAL_CAPACITY = 255;
			int capacity = INITIAL_CAPACITY;
			char* buf = (char*)malloc(sizeof(char) * (capacity + 1));

			while (i < 2 && jResultString == NULL)
			{
				if (BoostJSONQuery(json, query, buf, &capacity, &errMsg, (BOOL)jDebug))	// Success
				{
					jResultString = env->NewStringUTF(buf);

					if ((jniException = env->ExceptionOccurred()))	// Always check for exceptions after each JNI function.
						i = 2;	// break out of loop
				}
				else // Failure
				{
					if (i == 0 && capacity > INITIAL_CAPACITY)	// If the first loop fails with a capacity error, then increase capacity and try one more time
					{
						buf = (char*)realloc(buf, sizeof(char) * (capacity + 1));

						free(errMsg);
						errMsg = NULL;
					}
					else	// Otherwise, we have a more general failure in BoostJSONQuery
					{
						if (errMsg == NULL)	// The errMsg should've already been set by BoostJSONQuery, but just in case...
						{
							errMsg = (char*)malloc(sizeof(char) * 128);
							sprintf(errMsg, "Native function BoostJSONQuery() failed, but no error message was provided.\0");
						}
						i = 2;	// break out of loop
					}
				}

				i++;
			}

			free(buf);

			env->ReleaseStringUTFChars(jQuery, query);
		}
		env->ReleaseStringUTFChars(jJson, json);
	}

	throwBoostException(env, jniException, errMsg);	// Either the exception or the msg should be non-null (not both). Note: this function free's the errorMsg.

	return jResultString;
}