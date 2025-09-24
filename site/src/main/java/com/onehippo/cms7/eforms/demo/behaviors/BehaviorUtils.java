package com.onehippo.cms7.eforms.demo.behaviors;

import com.onehippo.cms7.eforms.hst.util.mail.MailSender;
import javax.mail.Address;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.client.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

public class BehaviorUtils {
    private static Logger log = LoggerFactory.getLogger(BehaviorUtils.class);

    /**
     * Method to retrieve the freemarker html template from our project
     *
     * @param ftlTemplate Partial path of template, like
     *                    "/dk/topdanmark/eform/templates/mailformdata_email_
     * @param type        Type of template, options are e.g.: text or html
     * @return Freemarker template
     */

    public static String getTemplate(String ftlTemplate, String type) {
        StringBuilder template = new StringBuilder();

        // load template file from classpath based on given path + type + .ftl extension

        InputStream inputStream = BehaviorUtils.class.getResourceAsStream(ftlTemplate + type + ".ftl");

        //Extra check: ensure the template exists, otherwise return empty string
        // Without this, you'd get a NullPointerException if the path is wrong.

        if(inputStream == null){
            log.error("Template not found: here {}",ftlTemplate + type + ".ftl");
            return "";
        }

        // Fix: force UFT-8 encoding instead of system default
        // This prevents special  character (æ,ø,å) from being corrupted.
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                // process the line.
                template.append(line);
            }
            inputStream.close();
        } catch (IOException e) {
            log.error("Retrieving template failed, error: {}", e.getMessage());
        }
        String resultTemplate = template.toString();
        log.info("================== DEBUG TEMPLATE CONTENT =======\n{}",resultTemplate);

        return resultTemplate;
    }

    String buildJsonString(List<Address> recipients, List<Address> ccRecipients, List<Address> bccRecipients,
                           MailSender sender, String subject, List<Address> replyToAdresses, String plainContent, String htmlContent) {
        JSONObject json = new JSONObject();

        json.put("subject", subject);

        JSONArray to = new JSONArray();
        for (Address address : recipients) {
            JSONObject recipient = new JSONObject();
            recipient.put("email", address.toString());
            to.put(recipient);
        }
        json.put("to", to);

        JSONArray cc = new JSONArray();
        for (Address address : ccRecipients) {
            JSONObject ccRecipient = new JSONObject();
            ccRecipient.put("email", address.toString());
            cc.put(ccRecipient);
        }
        json.put("cc", cc);

        JSONArray bcc = new JSONArray();
        for (Address address : bccRecipients) {
            JSONObject bccRecipient = new JSONObject();
            bccRecipient.put("email", address.toString());
            bcc.put(bccRecipient);
        }
        json.put("bcc", bcc);

        JSONObject from = new JSONObject();
        from.put("email", sender.getFromAddress().getEmail());
        from.put("name", sender.getFromAddress().getName());
        json.put("from", from);

        if (replyToAdresses != null) {
            JSONObject replyTo = new JSONObject();
            for (Address address : replyToAdresses) {
                replyTo.put("email", address.toString());
            }
            json.put("replyTo", replyTo);
        }

        JSONObject plain = new JSONObject();
        plain.put("type", "text");
        plain.put("value", plainContent);

        JSONObject html = new JSONObject();
        html.put("type", "html");
        html.put("value", htmlContent);

        JSONArray body = new JSONArray();
        body.put(plain);
        body.put(html);

        json.put("body", body);



        String resultJson = json.toString();
        log.info("================== DEBUG JSON CONTENT =======\n{}",resultJson);

        return resultJson;
    }

    String sendJsonMail(String jsonString, String endpoint, String token) throws RestServiceException {
        Client client = ClientBuilder.newClient();
        WebTarget target = client.target(endpoint);
        Invocation.Builder builder = target.request(MediaType.TEXT_PLAIN);
        builder.header("Authorization", token);
        builder.header("x-top-appname", "brxm");

        String urlString = target.getUri().toString();

        try {
            log.info(urlString + " called");
            // Encode JSON string in Base64, then set explicit UFT-8 for the entity
            Entity<String> entity = Entity.entity(base64EncodeString(jsonString),MediaType.TEXT_PLAIN_TYPE.withCharset(StandardCharsets.UTF_8.name()));
            log.debug("sendJsonMail Base64 payload length : {}",base64EncodeString(jsonString).length());

            return builder.post(entity, String.class);
        } catch (WebApplicationException e) {
            handleWebApplicationException(target, urlString, e);
        } catch (ResponseProcessingException e) {
            throwServiceException(urlString, e);
        }
        finally {
            client.close();
        }


        return null;
    }

    private static String base64EncodeString(String string) {
        String encoded = Base64.getEncoder().encodeToString(string.getBytes(StandardCharsets.UTF_8));
        System.out.println("Original:" +string);
        System.out.println("Based Encoded:" +encoded);

        return encoded;

        // return Base64.getEncoder().encodeToString(string.getBytes(StandardCharsets.UTF_8));

    }

    private void handleWebApplicationException(WebTarget target, String urlString, WebApplicationException e)
            throws RestServiceException {
        Response errorResponse = e.getResponse();
        if (errorResponse != null) {
            int status = errorResponse.getStatus();

            String errorMessage = "Error from remote service " + urlString + " HTTP_CODE: " + status;
            if (errorResponse.getEntity() != null) {
                errorMessage += "\n" + "Error Response Body: \n" + errorResponse.getEntity();
            }
            log.error(errorMessage, e);
            if (401 <= status && status <= 403) {
                throw new RestServiceUnauthorizedException("Unauthorized when calling " + target.getUri().toString(),
                        e);
            } else if (404 == status) {
                throw new NotFoundException("Entity not found", e);
            }
        }
        throwServiceException(urlString, e);
    }

    private void throwServiceException(String urlString, Exception e) throws RestServiceException {
        throw new RestServiceException("Remote service failed on URL: " + urlString + " with error:" + e.toString(), e);
    }

}
