package com.scapatech.utils.converter;

/**
 * <code>UsecaseConverter</code> must be implemented by all
 * converter classes performing application specific usecase conversions.
 * Usecase converters must allow conversions from all previous connector
 * versions (i.e. a converter for connector v1.4 must allow conversions from
 * usecases based on connector versions 1.0 up to 1.4).
 * 
 * 
 * @author Stefan Daume, Scapa Technologies Limited 
 * @since  10-Oct-02
 */
public interface UsecaseConverter {

	/**
	 * Converts any usecase conforming to versions prior to that returned by
	 * <code>getTargetVersion()</code> into a format conforming to the target 
	 * version and returns.
	 * 
	 * @param outdatedUsecase the usecase to be converted
	 * @return the converted instance of the given usecase
	 * @throws com.scapatech.utils.converter.UsecaseConverterException if the
	 * 			given usecase can not be converted into a format conforming to
	 * 			the target version
	 */
	public org.w3c.dom.Document convertUsecase(org.w3c.dom.Document outdatedUsecase) throws UsecaseConverterException;


	/**
	 * Returns a String specifying the connector target version for this 
	 * usecase converter. 
	 */
	public String getTargetVersion();
}
