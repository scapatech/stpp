// tester2.cpp : Defines the entry point for the console application.
//

#include "stdafx.h"
#include "stdio.h"
#include <iostream>
#include "windows.h"

//extern "C" __declspec(dllimport) bool BoostEncodeBase64(const char* source, char* encoded, unsigned int* capacity);

//extern "C" __declspec(dllimport) BOOL BoostJSONQuery(const char* source, char* query, char* result, unsigned int* capacity);

extern "C" __declspec(dllimport) BOOL BoostJSONQuery(const char* source, const char* queryStr, char* buf, int* capacity, char** err, BOOL debug);

int _tmain(int argc, _TCHAR* argv[])
{
	int capacity = 4574;
	//char * input = "{\"electron\": {\"pos\": [0, 0, 0],\"vel\" : [0, 0, 0]},\"proton\" : {\"pos\": [1, 0, 0],\"vel\" : [0, 0.1, 0]},\"proton\" : {\"pos\: [-1, 0, 0],\"vel\" : [0, -0.1, -0.1]}}";
	//char * input = "{\"menu\": {\"id\": \"file\",\"value\" : \"File\",\"popup\" : {\"menuitem\": [{\"value\": \"New\", \"onclick\" : \"CreateNewDoc()\"},{ \"value\": \"Open\", \"onclick\" : \"OpenDoc()\" },{ \"value\": \"Close\", \"onclick\" : \"CloseDoc()\" }]}}}";
	char * input = "{\"bgasy\":[\"https://www.google.com/js/bg/7wK5fjJw3Z6VNRojMcNQ2t8Ytt-8dUpwFcHmT9bA17c.js\",\"CLTyCL7CIdfjK58sIX2BLzvOUNa5hgnlUGqMb6KzzisVJ9F0r/zXsVnR6v2BbUIbAGT10rmQXteFqpi95T5GaQvoGtC0mYEQ9Dz8wqZgRWM8dJuYzg7V+0SZI5DQv6OrdUaEweB/Go8mjrYmnTxVgx9E9DMqndvgvDJdzUWUcX1m6oc34nvgYHC/PypF7npFHyGZ2ZfJSKcjA0az+CcWNCd46U7tUakzLLx4Zb9hq4SmIfnXYTxJWpRL0plWIjLnQp/CH88/Vm2SQDgkhL7t1c9G2X1RJ6GS8KN8zCs+wZL8Z7HxuRfzuUW048eKTEzAEIzXij3y+B1wqhFDIbPB5Qbp3vsfm1rCZUsa+f8OOJYhzrMei8yYRU++bgzp9mtIRFM1OcBU5u44Km4k6aiqUpz5EBLBf9xVC7Rf+S+6/4iV4GHbBqKtsMZE/WZf+IvH1KMcXjkeorHojaTueMkBxk//P7UTY8c9QWOkro71UuxFhog21orW/3e4KqVV1ubgUUONstKqbdTshhRnulx360nfJZIe8VuadDELypf84e3vTH0t6PVsIlrM0Fy7hZJf9BV3w35kcH7moePf88CBd47Iauq9hiCt9vT3vVcl16dRFuJaMFg6yCqOFDp/WsG/68vzgAFOyu/2EvGPvOg3RoWf/CxvBsWkJ/wQ9vnhNwG93eu7sZBmcjC269tznG0otZACOnFGx9AwFAqSHEYwKFYA1QNZ/bGxU1drSWGjzorE5c1D/tthI72sNhz97+OXzfaEduvf+FVnWk0FCBbrw6YCp6wSsL4BkNufaal4i6mEhaRcGnfogN0CON6LXuRvWtccAkEr4snH6jH9oqO5nVSlF6LQA5ingmVEZMgd4Cts/Hs2eLy4ph5qJBgI/h7KxuglTYgeUfn4+PHJha7341JhCmLp+JDNi3MXWv/v/sC52/uT2uD+cr8FdhpRV73DR3iSwH0TXhHXOpv5Lliwnbmx293hHs/TBET4lDIfuljJiH5ZdrK8O7gyoUrOBlZAUV9pe6pkjoHu4GviF2jR9pWEn/VkBKIeUypybtVYG399CbgCxbSy9b+TlCKdqzSc/2h6FjP8hiioTDnXkaq0KmvZNM+lFXa75w6EeoR1Rnc/kgpB+Jj01on2chW1ARIgvarrnrxcJhTB2b+PtderdWjOEgbPjZlTHJkUZxpZfawl3c6EGjCaKRJyphDFzNEg8pIhS5XbpCRhcQ3bLYyVwfACgU5LWISLURKR/05a990H+IH2f30Q8oO5vIGhWKsG5v7xP9/Z3NEgrKZsbljG3SSy/ZDVTouUpwwCQK8qR8DWqLuzJPm0zCxNqGMGAN3r1GnZZ1TiPi1PRCqee55PFa+zfFSWk7Ew/52B/7AAEad/s/txcgsZp/sULA0GYo7O3NHlrOTAy9ZJVfiL0hcosZskNe36XO1ScjGDCzFT/0yKd/svswF+9P8RvDkhUWfcC6SmJRUtqvGTvFMe4oxotCSBEf8IZRCSWgkDV2JU9tqxhxKUCLVgapH3p0bqSJ2VUuzCavnRKjdwP82pDSJfXSNkguHoxUHj77auDcPzdpJ3+CqMSnXIjsg187mFsy3C+I6sFn7AyuoaoI693reJ7pPSanS71m3tpP/IJWlcGUp/l0ta0shLY+kY7Mg95yWgcYY/vUPMHi6+ER0kxxnLsPwvHxvtEntEdI97WFk8D7z4JeSJPTHzdwFMqa4zQolVbpwDl5xZI8Rr4kfPS2xprN83XMWfWEwVdkkTwYR7OAtNIqoGLY4BFMFa8HAWsDNfjzbHm/mir7LwCEDGN4zfLNmnKs6x78GAXEvQxIk/qTrySby/p5ZgSSaN6fqz9LWZYOfU+ve4k+gzPzUQJRgF7BaUAS5DyWlgfYPmTbrE37B5Zm8R25LoBtoIgcng0PoXzECCfO94OshydEw4Lw/L3s07h7uddtwjuBuXdSFv7fmCX5kAH4V0cgPC3DmJsZTTwT6aFkmoIkOYljM20VFLOxJ0NIMt88bmaynkpoiGmOYh5qEPUX36bd1xu50wZlXK3j/VTsKDbhQBuKebne9B+trLJyqfzCo7sucfbMRcyaBcVYmqPjuP0CX4rYuljS5md0e8bbLGSDMx289Ak8heCjKccCS2JO6k99MYGwW+XjRxpmqmg1Z64/mtFAZyrvQcOSEPgP0KVMmkiA/kB9RzLFOCnkrLG3NVWhBdb2LMjb/XiJnl4S64iWB/cbrvikD4hE+OBgzRmXSwN8fuxz9foMFMQ5Mb5AgGbAILxZaz9B56kDBfnEEpoEb3u7nmqG16z1l//kQE47gCWrWJo/7ER62uKC8gytqFOB4qoaZd/GPTubck/hGoo9A5zP2fAgf5+QeuE71tR2e7RxVvP8OPEPxGbOUGHAkb+i2wgBaQuLHtP0tKnlrADh1LWFPNyFvQOtwsfYKo789knBzpKwEBnM2JznljzryYPmj6y7mJ69EcHrDJhkOYhm3ghZrH+RYq0/ESHoto1fmNLNFgbbUtnwdw73na7NuJIpbn6K8hrwfCXIici3T+6LZIkki23TDoZzRqk0gyvZB3iIPpB5HVtUzpXh6sAWsPaXZGcb+Bs1UictvV3fquy15676kIa0KG1vepmxcZrBFBWozlllvASxt72xNkO0+4cSMyYWBtzi025u3ipFeAwXiVT4Ki54Japnii/6JP0qGyBK/hCRhrxoc7SIYEHZJhYnPbpGjB7jIlVyRzlErL8m9V20eDPQqmu9JChVlCKMjWAIddELrwqCK9IXblqi1KDyWxoVCfWy2IstG5nJ5MMKSG1OlOIkW7ZyQNG84E+Fwqxdv8vn/agZDpCOZfT6gfYKuXXAgq8pwyyP3TzPmY+xAf06FYQhuZiXD4i/tX0YCLC+Jn6izPghB6JypkCweWBI1lu1hQA9DqBk/l6NTq/ATL25QQpHtrA/VCtJCJQDJdT7xyK96pUtichYvOVnvDwt4V5psvl/6FQg4vLN8Dp6+yOJVjCUexFoeMMxxrU9DGtQXrrel1Kuoe3Hjv+WhfdZ+7b5M5CwY5i/Ivs7MQZx7flKz/hoJIo2QkkOa8xSNpN/Xpr8jrwnZaHwqMCYVdRLCYAKxcPrjuFlt+Z08q3A4Mb5Z39Mp/LxeEeubS+oaDeq4kc3BkOtE/tAS/MbTK5IhhDxZzOWislEYmiADpg8zqZbfVsbgZshZr+wpsEcYDx6l1dIeohzwYWxgH8c7TULklXZBvyhYbE6wpWxjZ9xPV8hDRvALdAAQs9dKNuwxTRuFnF5hDJBneNiraBJza0LlemYoOQf6E9SyosUPR9TdZnSEzJUcpVpMhhF8D7mSdfNvQEDwcirIx4dOzx1KWO64ZkjzB+9bZHRamdtrls80Hh2oTx7Ijj7o40+SVGFe0rFo+5NZ1tRL6fd0LvI4oBdBrg+KZf3gNcus/Ec5hNZRyFtn5/wpcwIfCysBxlgzNZJtZFTn9ejM9x/obNZeLHPS3lP0PlEpqdG3l0qFeFqG1fFyKxxzQ8PQmYLMD6ohbBFkuOiNIXk8NnMxt4TlOkH41DVM2P7INIKWbgp+oC4HqpzhvewvyDGuOXWN41iDVoyc2kzQcrF00x38/pdPOsunp5DJ/bF8xA0i/BAy69Cob0mrAuiZXMWlUBnHMB9rFh9up9Pub9fulB1U0fymvi/CkmVMS/+E7/XYhKP7HZMXkO4i7ia+0WvsAEHVN6P/enyfnyDhp8V5Mwt11zMrBFsTW/azJ5tlWNjbTNBadfN30g4sM22X75KnOCeNrrjr/CLwgC5rvM8s2iYyrh/RCI3Y9Sz+k+5qLCgOsNtKo/PqJbPkAnkI29SIMBRaRP15RgAqrRFUCmkZRvDgcgVG7ojvQEXTthZb47JZbMShiPm/z7mdLgLp4k1dwQ1lFTUqqbP5EzA5qskw7JClyVfU1rXA58apb55mAsLciaOAwaT51OuqpdBMZlaCtM6GAUP36iQbZ4khl/dyNOIWwWds7/YwAfcIND+C6qYsQijnx8TRNVUpgVEK4Me0RdPqJU7d2G+XikSif59CUZIP+/eZyDUkNIyygvHIyqeU+leH39d6WciRnKneYYKpafMv2NBoHyTBq2eijLhpF71Q1/zZRFxt44R53uxX/gm8r03h5BqKmIJhN6Zko/tjYh+lC6BqrakjWh0TELnPIYPQZNgIaAtfOYZhjP4RXC+tftsVKhcEpFp/fVZi5MEnPAXLTmUvxoJ4FP5x9lvTlf4FOxEVoVfPz1zHZuhl3HbJR66TJD4zLPhEl8I9X4OHSSCVPn0HDF2GLAM7uqMaRUljSKvR7xfd0tMWt7fet4oQU9c5JWoTj7LFOuBnT8Yl/5WelLEiLul+TpXGQCoexQcjZutAvaiCmba/xjRxofPBZQP4RzvLnqXc3KxFjJvoDHSlctutSMI+eH6fOFyg/MZKPqgxM1SlFEHQ9DvzzGVmt6XUq8wDCoEP7ZWTaHPHnG+ToqyJv8uf2HzKpozjZIn3IZ1Upmd24vbcec7VNTFt2meLgDX2+ywu7oCWU/EBLfH+xrRJTnfjStVFDpPCiz3OrV0\u003d\"]}";
	char output[4574];
	char *err = NULL;
	BOOL result = FALSE;

	std::cout << "Tester...";

	//BoostJSONQuery(input, "m*.popup.menuitem[2].??cli*t", output, &capacity, &err, TRUE);
	result = BoostJSONQuery(input, "bgasy[2]", output, &capacity, &err, TRUE);

	std::cout << "\n\nResult: - " << (result ? "Success" : "Fail")  << output << "\n\n";
	
	/*
	char* input = "wibble[23]";
	char str[16];
	int num = 0;
	
	if ((sscanf(input, "%[^[][%d]", &str, &num)) == 2)
		printf("%s - %d\n", str, num);
	else
		printf("D'oh\n");
	*/

	return 0;
	
}

