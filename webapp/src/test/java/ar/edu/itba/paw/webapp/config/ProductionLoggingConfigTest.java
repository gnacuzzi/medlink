package ar.edu.itba.paw.webapp.config;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ProductionLoggingConfigTest {

    @Test
    public void productionLoggersDoNotEmitInfoOrDebugMessages() throws Exception {
        final InputStream config = getClass().getClassLoader().getResourceAsStream("logback.xml");
        assertNotNull(config);

        final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        final Document document = factory.newDocumentBuilder().parse(config);

        final Element root = (Element) document.getElementsByTagName("root").item(0);
        assertEquals("WARN", root.getAttribute("level"));

        final NodeList loggers = document.getElementsByTagName("logger");
        for (int i = 0; i < loggers.getLength(); i++) {
            final Element logger = (Element) loggers.item(i);
            assertEquals("WARN", logger.getAttribute("level"));
        }
    }
}
