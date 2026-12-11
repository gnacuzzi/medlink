package ar.edu.itba.paw.webapp.api.resource;

import ar.edu.itba.paw.interfaces.AuthenticatedActor;
import org.eclipse.persistence.jaxb.JAXBContextFactory;
import org.eclipse.persistence.jaxb.JAXBContextProperties;

import javax.ws.rs.core.MediaType;
import javax.xml.bind.JAXBException;
import javax.xml.transform.stream.StreamSource;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.argThat;

final class ResourceResponses {

    private ResourceResponses() {
    }

    static AuthenticatedActor actorIs(UUID id, AuthenticatedActor.Role role) {
        return argThat(actor -> actor != null && id.equals(actor.getRoleId()) && role == actor.getRole());
    }

    static String json(Object entity) {
        try {
            StringWriter json = new StringWriter();
            JAXBContextFactory.createContext(new Class<?>[]{entity.getClass()}, Map.of(
                    JAXBContextProperties.MEDIA_TYPE, MediaType.APPLICATION_JSON,
                    JAXBContextProperties.JSON_INCLUDE_ROOT, false))
                    .createMarshaller().marshal(entity, json);
            return json.toString();
        } catch (JAXBException exception) {
            throw new AssertionError("Could not serialize response entity", exception);
        }
    }

    static <T> T readJson(String json, Class<T> type) throws JAXBException {
        return JAXBContextFactory.createContext(new Class<?>[]{type}, Map.of(
                JAXBContextProperties.MEDIA_TYPE, MediaType.APPLICATION_JSON,
                JAXBContextProperties.JSON_INCLUDE_ROOT, false))
                .createUnmarshaller().unmarshal(new StreamSource(new StringReader(json)), type).getValue();
    }
}
