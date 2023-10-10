package com.oracle.soapexample.service;

import java.io.IOException;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;

import org.slf4j.Logger;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

//import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;
//import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oracle.soapexample.common.CommonUtils;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;

@Service
public class CommonService {
	
	public void createLog(Logger logger, String type, String description) {
		try {
			if(CommonUtils.LOGGER_INFO.equalsIgnoreCase(type)) {
				logger.info(description);
			}else if(CommonUtils.LOGGER_ERROR.equalsIgnoreCase(type)) {
				logger.error(description);
			}else if(CommonUtils.LOGGER_DEBUG.equalsIgnoreCase(type)) {
				logger.debug(description);
			}else if(CommonUtils.LOGGER_WARNING.equalsIgnoreCase(type)) {
				logger.warn(description);
			}
		} catch (Exception e) {
			//do nothing
		}
	}
	
	
	public XMLGregorianCalendar generateXmlGregorianDateNow() throws DatatypeConfigurationException {
		//Date dateNow = new Date(System.currentTimeMillis());
		//GregorianCalendar dateGregorian = new GregorianCalendar();
		//dateGregorian.setTime(dateNow);
		//XMLGregorianCalendar date = DatatypeFactory.newInstance().newXMLGregorianCalendar(dateGregorian);
		
		OffsetDateTime offsetTimeNow = OffsetDateTime.now(ZoneId.of("Asia/Jakarta"));
		Date dateTimeNow = Date.from(offsetTimeNow.toInstant());
		GregorianCalendar dateGregorian = new GregorianCalendar();
		dateGregorian.setTime(dateTimeNow);
		XMLGregorianCalendar date = DatatypeFactory.newInstance().newXMLGregorianCalendar(dateGregorian);
		
		return date;
	}
	
	public static String objectToXmlString(Object objectToMarshal) throws JAXBException {

        // Create a JAXBContext for the dynamic classes
        JAXBContext jaxbContext = JAXBContext.newInstance(objectToMarshal.getClass().getPackage().getName());

        // Create a Marshaller from the JAXBContext
        Marshaller marshaller = jaxbContext.createMarshaller();

        // Set properties for formatting if needed (optional)
        // For pretty-printing. if true will return like this:
        /*
         * <?xml version=\"1.0\" encoding=\"UTF-8\"
         * standalone=\"yes\"?>\n<ProcessSalesOrderFulfillment
         * xmlns=\"http://www.telkomsel.com/iom/ProcessSalesOrderFulfillment\">\n
         * <MessageHeader>\n
         * <ConversationID>A008230702223728297048870</ConversationID>\n
         * <SalesChannel>WI</SalesChannel>\n <ResponseCode>0000</ResponseCode>\n
         * <ResponseMessage>Success</ResponseMessage>\n
         * <ResponseDetail>Success</ResponseDetail>\n </MessageHeader>
         */
        // if false, will not be formatted.
        // Ideally we want this to be false if we want to save the string
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);

        // Marshal the Java object to XML and write it to a StringWriter
        StringWriter writer = new StringWriter();
        marshaller.marshal(objectToMarshal, writer);

        // Return the XML string
        return writer.toString();
    }
	
	public String generateObjectToJsonString(Object value) {
		String response = new String();
		ObjectMapper Obj = new ObjectMapper();
		try {
			 
            // Getting organisation object as a json string
            response = Obj.writeValueAsString(value);
 
        }catch (IOException e) {
            e.printStackTrace();
            response = "Error when generate object to String";
        }
		return response;
	}
	
}
