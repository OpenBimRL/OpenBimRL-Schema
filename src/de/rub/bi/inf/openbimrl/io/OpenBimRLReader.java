package de.rub.bi.inf.openbimrl.io;

import java.io.*;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Unmarshaller;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.util.StreamReaderDelegate;

import de.rub.bi.inf.openbimrl.ObjectFactory;
import de.rub.bi.inf.openbimrl.OpenBIMRLType;

/**
 * Reads an OpenBimRL document. Only the updated wrapper schema is accepted:
 * root element {@code OpenBIMRL} or {@code openBIMRLType}. A bare {@code BIMRule}
 * document is the previous schema and is rejected.
 */
public class OpenBimRLReader {

    public static class UnsupportedSchemaException extends RuntimeException {
        @Serial
        private static final long serialVersionUID = 1L;

        public UnsupportedSchemaException(String message) {
            super(message);
        }
    }

    public OpenBimRLReader() {
    }

    public static OpenBIMRLType readFromFile(String path) throws JAXBException, IOException, XMLStreamException {
        File file = new File(path);
        try (FileInputStream in = new FileInputStream(file)) {
            return read(in);
        }
    }

    public static OpenBIMRLType read(InputStream stream) throws JAXBException, XMLStreamException {
        XMLInputFactory xmlInputFactory = XMLInputFactory.newInstance();
        XMLStreamReader raw = xmlInputFactory.createXMLStreamReader(stream);
        XMLStreamReader reader = new RootNormalizingReader(raw);
        try {
            JAXBContext context = JAXBContext.newInstance(ObjectFactory.class);
            Unmarshaller um = context.createUnmarshaller();
            Object obj = um.unmarshal(reader);
            if (obj instanceof JAXBElement) {
                Object value = ((JAXBElement<?>) obj).getValue();
                if (value instanceof OpenBIMRLType) {
                    return (OpenBIMRLType) value;
                }
            }
            if (obj instanceof OpenBIMRLType) {
                return (OpenBIMRLType) obj;
            }
            throw new UnsupportedSchemaException(
                    "Unsupported OpenBimRL document. Expected root OpenBIMRL or openBIMRLType.");
        } catch (JAXBException e) {
            Throwable cause = e;
            while (cause != null) {
                if (cause instanceof UnsupportedSchemaException) {
                    throw (UnsupportedSchemaException) cause;
                }
                cause = cause.getCause();
            }
            throw e;
        } finally {
            reader.close();
        }
    }

    /**
     * Maps the creator export name {@code openBIMRLType} onto the schema element
     * {@code OpenBIMRL}, and rejects the legacy {@code BIMRule} root.
     */
    private static final class RootNormalizingReader extends StreamReaderDelegate {
        private boolean rootSeen = false;

        private RootNormalizingReader(XMLStreamReader reader) {
            super(reader);
        }

        @Override
        public int next() throws XMLStreamException {
            int event = super.next();
            if (!rootSeen && event == START_ELEMENT) {
                rootSeen = true;
                if ("BIMRule".equals(super.getLocalName())) {
                    throw new UnsupportedSchemaException(
                            "Unsupported OpenBimRL schema: bare BIMRule root. Expected OpenBIMRL or openBIMRLType.");
                }
            }
            return event;
        }

        @Override
        public String getLocalName() {
            String name = super.getLocalName();
            if ("openBIMRLType".equals(name)) {
                return "OpenBIMRL";
            }
            return name;
        }
    }
}
