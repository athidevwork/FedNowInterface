package com.example.fednow.resource;

import com.example.fednow.service.EmailService;
import com.example.fednow.service.SignedMessagingService;
import javax.ws.rs.Consumes;
import javax.ws.rs.FormParam;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Path("/jersey")
@Component
public class FedNowJerseyResource {

    @Autowired
    private SignedMessagingService messagingService;

    @Autowired
    private EmailService emailService;
    /**
     * Test sending an email to any address (form params: to, subject, body).
     * Example curl:
     * curl -X POST -d 'to=someone@example.com&subject=Test&body=Hello' http://localhost:8080/jersey/test-email
     */
    @POST
    @Path("/test-email")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_PLAIN)
    public String testEmail(@FormParam("to") String to, @FormParam("subject") String subject, @FormParam("body") String body) {
        emailService.sendEmail(to, subject, body);
        return "Email sent to " + to;
    }

    @GET
    @Path("/health")
    @Produces(MediaType.TEXT_PLAIN)
    public String health() {
        return "ok";
    }

    @POST
    @Path("/publish-get-all-keys")
    @Produces(MediaType.TEXT_PLAIN)
    public String publishGetAllKeys() {
        messagingService.publishGetAllActiveKeysRequest();
        return "published-jersey";
    }

    /**
     * Publish a signed message with an arbitrary payload (form param 'payload').
     *
     * Example curl:
     * <pre>
     * curl -X POST \
     *   -d 'payload=<GetAllActiveFedNowKeys>test</GetAllActiveFedNowKeys>' \
     *   http://localhost:8080/jersey/publish-signed-message
     * </pre>
     */
    @POST
    @Path("/publish-signed-message")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_PLAIN)
    public String publishSignedMessage(@FormParam("payload") String payload) {
        messagingService.sendSignedMessage(payload);
        return "signed-message-published-jersey";
    }
}
