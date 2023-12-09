	package com.oracle.soapexample.endpoint;

	import javax.xml.namespace.QName;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
	import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
	import org.springframework.ws.server.endpoint.annotation.RequestPayload;
	import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
	import org.springframework.ws.soap.SoapHeaderElement;
	import org.springframework.ws.soap.server.endpoint.annotation.SoapHeader;

	import com.oracle.example.testing.soap.ws.soap.AuthenticationHeader;
	import com.oracle.example.testing.soap.ws.soap.GetFACollectionStatusRq;
	import com.oracle.example.testing.soap.ws.soap.GetFACollectionStatusRs;
import com.oracle.soapexample.service.WebServiceService;

import jakarta.xml.bind.JAXBContext;
	import jakarta.xml.bind.JAXBElement;
	import jakarta.xml.bind.JAXBException;
	import jakarta.xml.bind.Unmarshaller;

	@Endpoint
	public class ServiceEndpoint {
		private static final String NAMESPACE_URI = "http://www.telkomsel.com/eai/pro/GetFACollectionStatusRq/v1.0";
		

		@Autowired
		private WebServiceService webService;
		
		@PayloadRoot(namespace = NAMESPACE_URI, localPart = "GetFACollectionStatusRq")
		@ResponsePayload
		
		public GetFACollectionStatusRs Service(@RequestPayload JAXBElement<GetFACollectionStatusRq> req, @SoapHeader("{http://www.oracle.com}AuthenticationHeader") SoapHeaderElement auth)
		{
			GetFACollectionStatusRs response = new GetFACollectionStatusRs();
			try {
			GetFACollectionStatusRq request = req.getValue();
			AuthenticationHeader header = this.getAuthentication(auth);
			response = webService.service(request, header);
			}catch (Exception e) {
				response.setErrorCode("9999");
				response.setErrorMsg("Internal Server Error");
			}
			return response;
			
			
		}

		private <T> JAXBElement<T> createJaxbElement(T object,
				Class<T> clazz) {
			
			return new JAXBElement<>(new QName(clazz.getSimpleName()), clazz, object);
		}

		private AuthenticationHeader getAuthentication(SoapHeaderElement header) {
			AuthenticationHeader authentication = null;
			try {
				JAXBContext context = JAXBContext.newInstance(AuthenticationHeader.class);
				Unmarshaller unmarshaller = context.createUnmarshaller();
				authentication = (AuthenticationHeader) unmarshaller.unmarshal(header.getSource());
				
			} catch (JAXBException e) {
				e.printStackTrace();
			}
			return authentication;
		}
		
	}
