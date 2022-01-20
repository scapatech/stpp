#include "web.h"

Holder*	createHolder(SE_HANDLE*	handle, int	size)
{
	Holder *pHolder = NULL;

	if ((pHolder = malloc(sizeof(Holder))))
	{
		pHolder->used = 0;

		if (size == 0)
			size = 1;

		pHolder->size = size;

		if ((pHolder->data = (unsigned char*)malloc(size)))
			memset(pHolder->data, 0, size);
		else
		{
			free(pHolder);
			pHolder = NULL;
		}
	}

	return pHolder;
}

SE_INT expandHolder(SE_HANDLE* handle, Holder*	pHolder)
{
	pHolder->size *= 2;
	pHolder->data = realloc(pHolder->data, pHolder->size);

	return SUCCESS;
}