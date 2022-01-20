#include "stdafx.h"
#include <iostream>
#include <vector>
#include "boost/iostreams/filtering_stream.hpp"
#include "boost/iostreams/filter/gzip.hpp"

bool MarshalBoostGzip(bool zip, const char* in, char* out, unsigned int in_size, unsigned int* out_size)
{
	bool result = false;

	try
	{
		std::vector<char> input;
		std::string output;

		input.assign(in, in + (sizeof(char) * (in_size))); // Copy the in arg into the input buffer 

		boost::iostreams::filtering_ostream os;

		if (zip)
			os.push(boost::iostreams::gzip_compressor());
		else
			os.push(boost::iostreams::gzip_decompressor());
		
		os.push(boost::iostreams::back_inserter(output));
		os.write(&input[0], input.size());
		boost::iostreams::close(os);

		if (output.size() < *out_size)
		{
			sprintf(out, "%s\0", output.c_str());	// Copy the output buffer into the out arg
			result = true;
		}

		*out_size = (unsigned int)output.size() + 1;
	}
	catch (std::exception& e)
	{
		std::cerr << e.what() << std::endl;
		*out_size = 0;
	}
	
	return result;
}

extern "C" bool __declspec(dllexport) BoostGzip(const char* raw, char* gzipped, unsigned int size, unsigned int* capacity)
{
	return MarshalBoostGzip(true, raw, gzipped, size, capacity);
}

extern "C" bool __declspec(dllexport) BoostGunzip(const char* gzipped, char* raw, unsigned int size, unsigned int* capacity)
{
	return MarshalBoostGzip(false, gzipped, raw, size, capacity);
}