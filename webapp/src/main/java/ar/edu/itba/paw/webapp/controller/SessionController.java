package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Response;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.exceptions.NotFoundException;
import ar.edu.itba.paw.services.UserService;
import ar.edu.itba.paw.webapp.config.auth.JwtTokenUtil;
import ar.edu.itba.paw.webapp.dto.output.JsonAuthDto;

@Component
@Path("sessions")
public class SessionController {
    @Autowired
    private UserService us;

    @Autowired
    private JwtTokenUtil jwt;

    @POST
    @Path("/")
    @Produces(MediaType.APPLICATION_JSON_VALUE)
    public Response login() {
        final User user = us.getCurrentUser();

        if (user == null) {
            throw new NotFoundException("User");
        }

        final JwtTokenUtil.Create tokens = jwt.create(user);
        return Response.ok(new JsonAuthDto(tokens.session(), tokens.refresh())).build();
    }
}
