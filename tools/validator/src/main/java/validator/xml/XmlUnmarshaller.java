package validator.xml;

import javax.xml.XMLConstants;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.xml.sax.SAXException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

public class XmlUnmarshaller {

    public static final String SPECIFICATION_PACKAGE = "com.smartgridready.ns.v0";
    public static final String SCHEMA_BASE = "SGrIncluder.xsd";
    
    private XmlUnmarshaller() {}

    public static Unmarshaller create(boolean validate) throws SAXException, JAXBException {
        JAXBContext jaxbContext = createContext();
        Schema validatingSchema = validate ? createXmlSchema() : null;
        Unmarshaller u = jaxbContext.createUnmarshaller();
        if (validatingSchema != null) {
            u.setSchema(validatingSchema);
        }
        return u;
    }

    public static Unmarshaller create() throws SAXException, JAXBException {
        return create(true);
    }

    private static JAXBContext createContext() throws JAXBException {
        // create a JAXBContext capable of handling classes generated from XSD
        return JAXBContext.newInstance(SPECIFICATION_PACKAGE);
    }

    private static Schema createXmlSchema() throws SAXException {
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        return sf.newSchema(XmlUnmarshaller.class.getClassLoader().getResource(SCHEMA_BASE));
    }
}
