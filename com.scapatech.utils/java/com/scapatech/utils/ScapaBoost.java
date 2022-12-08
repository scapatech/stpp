package com.scapatech.utils;

/**
 * Provides access (via jni) to native functions in scapaboost.dll
 * @author NeilS
 *
 */
public class ScapaBoost
{
	static
	{
		System.load(Utilities.stdPath("runtime/x64/scapaboost.dll"));
	}
	
	/**
	 * <p>Executes the supplied Scapa-JSON query against the supplied target JSON object or array.</p>
	 * <p>The Scapa-JSON query is basically a path, through the internal structure of the target JSON object, that ultimately identifies a single, simple, named object (property) somewhere within the target JSON object. The value of that property is returned by this api call.</p>
	 * <p>The query path should be composed of a dot-separated sequence of object names corresponding exactly to the top-down hierarchy of named objects within the target JSON object, starting with the name of the root JSON object and finishing with the name of the simple leaf JSON object (property) whose value is required. E.g. 'order.address.city'.</p>
	 * <p>JSON arrays can be handled in the query path by adding an array index inside square brackets at the end of the object name to specify a particular member of the named array. E.g. 'order.promotions[1].agent.outlets[2].address.city'. Note - array-indexing is 1-based (1 refers to the first member of the array), 0 (or less) is not a valid array index.</p>
	 * <p>If the JSON array is un-named, then the corresponding query path segment can specify only the array index (in square brackets). An un-named array as the JSON root is quite common, though it can also occur anywhere. E.g. '[1].items[5].[1].title' references 2 un-named arrays; one at the root and one inside 'items[5]'.</p>
	 * <p>The simple query/path language described here is proprietory and incomplete. No provision is made for the possibility that valid object names within the target JSON might contain the dot ('.') character, or might end with square-brackets around an integer. Such cases would conflict with the query language as it stands and are not currently supported.</p>
	 * @param json the target JSON object, or array, in its standard serialised (string) form.
	 * @param query the Scapa-JSON query string. 
	 * @param debug if true, details of the query resolution progress will be written to stdout, to aid with debugging.
	 * @return the simple, string value identified by the supplied Scapa-JSON query resolved against the supplied JSON object.
	 * @throws ScapaBoostException if the supplied JSON is invalid, or if the query is invalid, or if it fails to identify a simple value.
	 */
	public static String jsonQuery(String json, String query, boolean debug) throws ScapaBoostException
	{
		return jniBoostJSONQuery(json, query, debug);
	}
	private static native String jniBoostJSONQuery(String json, String query, boolean debug) throws ScapaBoostException;
	

	public static String base64Encode(byte [] source) throws ScapaBoostException
	{
		return jniBoostBase64Encode(source);
	}
	private static native String jniBoostBase64Encode(byte[] source) throws ScapaBoostException;

	public static byte [] base64Decode(String source) throws ScapaBoostException
	{
		return jniBoostBase64Decode(source);
	}
	private static native byte [] jniBoostBase64Decode(String source) throws ScapaBoostException;

}
