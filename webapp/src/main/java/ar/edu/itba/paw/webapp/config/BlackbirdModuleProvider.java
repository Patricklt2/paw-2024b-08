package ar.edu.itba.paw.webapp.config;

import javax.ws.rs.ext.ContextResolver;
import javax.ws.rs.ext.Provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.module.blackbird.BlackbirdModule;

@Provider
public class BlackbirdModuleProvider implements ContextResolver<ObjectMapper> {
    private final ObjectMapper context;

    public BlackbirdModuleProvider() {
        context = new ObjectMapper();
        context.registerModule(new BlackbirdModule());
    }

    @Override
    public ObjectMapper getContext(Class<?> type) {
        return context;
    }
}
