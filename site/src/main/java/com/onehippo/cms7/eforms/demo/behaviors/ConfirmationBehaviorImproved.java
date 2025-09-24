package com.onehippo.cms7.eforms.demo.behaviors;

import com.onehippo.cms7.eforms.hst.beans.FormBean;
import com.onehippo.cms7.eforms.hst.behaviors.ConfirmationBehavior;
import com.onehippo.cms7.eforms.hst.model.Form;
import com.onehippo.cms7.eforms.hst.util.FormVariableParser;
import com.onehippo.cms7.eforms.hst.util.mail.MailSender;
import com.onehippo.cms7.eforms.hst.util.mail.MailTemplate;
import javax.mail.Address;
import javax.mail.MessagingException;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import org.apache.commons.lang.StringUtils;
import org.hippoecm.hst.component.support.forms.FormField;
import org.hippoecm.hst.component.support.forms.FormMap;
import org.hippoecm.hst.core.component.HstRequest;
import org.hippoecm.hst.core.request.ComponentConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Node;
import javax.jcr.RepositoryException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class ConfirmationBehaviorImproved extends ConfirmationBehavior {


    private static Logger log = LoggerFactory.getLogger(ConfirmationBehaviorImproved.class);

    private BehaviorUtils utils = new BehaviorUtils();

    private static final String PARAM_ENDPOINT = "rest-endpoint";
    private static final String PARAM_AUTH = "auth-token";

    /**
     * Confirmation text property name
     **/
    private static final String PROP_NAME_CONFIRMATIONTEXT = "eforms:confirmationtext";
    /**
     * Location of the template, excluding its type (text or html)
     **/
    private static final String FTL_TEMPLATE = "/confirmation_email_";

    /**
     * Overridden method, change made: Load custom templates Custom templates are needed because in the confirmation
     * email the feeld cpr number must be stripped down to only the first six digits.
     */
    @Override
    protected void sendMail(HstRequest request, ComponentConfiguration config, final FormBean formBean, Form form,
                            FormMap map) throws MessagingException, RepositoryException {

        // Debug  each field  in the  form map

        for (String key : map.getFieldNames()) {

            String value = map.getField(key).getValue();
            if (key != null) {
                log.info("DEBUG >>> FormMap raw field '{}' = '{}'", key, value);
            }
        }

        final MailSender sender = createMailSender(request, config);

        // RECIPIENT STUFF: subject from CMS managed behaviour or from properties file
        List<Address> emailAddresses = getEmailAddresses(formBean, map);
        // resolving the value of the subject field in case it contains variable, like
        // [[email.defaultsubject]]
        String subject = VariablesHelper.replaceMessage(getConfirmationSubject(formBean, map));
        if (subject == null) {
            subject = getLocalizedMessage("confirmation.subject", request.getLocale());
        }

        // Get templates:
        String htmlTemplate = BehaviorUtils.getTemplate(FTL_TEMPLATE, "html");
        log.debug("htmltemplate used:" + htmlTemplate);
        String textTemplate = BehaviorUtils.getTemplate(FTL_TEMPLATE, "text");
        log.debug("texttemplate used:" + textTemplate);


        // TEMPLATE
        final String confirmationText = VariablesHelper.replaceMessage(getConfirmationText(formBean, map));
        log.debug("checking confirmationText" + confirmationText);
        final boolean includeFieldData = isConfirmationIncludeFields(formBean);


        Address[] replyTo = {new InternetAddress(this.getEmailReplyToAddress(formBean).toString())};
        List<Address> replyToList = Arrays.asList(replyTo);
        String htmlContent = getHtml(request, config, form, map, confirmationText, includeFieldData, htmlTemplate);
        String textContent = getHtml(request, config, form, map, confirmationText, includeFieldData, textTemplate);


        String jsonString = this.utils.buildJsonString(emailAddresses, new ArrayList<Address>(),
                new ArrayList<>(), sender, subject, replyToList, textContent, htmlContent);
        log.info("jsonString {}", jsonString);

        log.debug("Sending confirmation e-mail to {}", emailAddresses);
        // TEMPLATE
        MailTemplate mail = new MailTemplate(sender, emailAddresses, subject,
                htmlContent,
                textContent);

        // optional REPLY-TO
        final Address replyToAddress = getEmailReplyToAddress(formBean);
        if (replyToAddress != null) {
            mail.setReplyTo(new Address[]{replyToAddress});
        }

        // Do nothing if email address is not provided by the user
        if (!emailAddresses.isEmpty()) {
            log.info("Sending confirmation e-mail to {}, from {}. Bean path {}", emailAddresses, sender.getFromAddress(), formBean.getPath());
            mail.sendMessage();
        }
        else {
            log.info("Not sending confirmation e-mail: recipient addresses are not present. Bean path {}", formBean.getPath());
        }


    }

    /**
     * Improved version of method
     * {@link ConfirmationBehavior#getConfirmationText(FormBean)}
     * Hippo issue: EFORMS-481 Improvements: - form variables can be used
     */
    protected String getConfirmationText(final FormBean formBean, FormMap map) throws RepositoryException {
        final Node formNode = formBean.getNode();
        if (formNode.hasProperty(PROP_NAME_CONFIRMATIONTEXT)) {
            String text = formNode.getProperty(PROP_NAME_CONFIRMATIONTEXT).getString().trim();
            log.debug("return text form  after parse" + text);
            if (StringUtils.isNotBlank(text)) {
                text = FormVariableParser.parse(text, map); // Improvement :)
                log.debug("return text form  after parse" + text);
                return text;

            }
        }
        return null;
    }


    /**
     * This method is almost identical to the one defined in the parent class, but
     * it also replaces variables in the parameter values list
     *
     * @param request
     * @param config
     * @param name
     * @param defaultValue
     * @return
     */
    @Override
    protected String getComponentParameter(HstRequest request, ComponentConfiguration config, String name,
                                           String defaultValue) {
        String value = config.getParameter(name, request.getRequestContext().getResolvedSiteMapItem());
        if (value == null) {
            value = defaultValue;
        }
        return VariablesHelper.replaceMessage(value);
    }


    /**
     * Get a list of e-mail address objects from the form in the repository.
     */
    @Override
    protected List<Address> getEmailAddresses(FormBean bean, FormMap map) throws RepositoryException {
        List<Address> addresses = new ArrayList<Address>();
        List<String> fieldNames = getEmailFieldNames(bean);
        for (String fieldName : fieldNames) {
            FormField field = map.getField(fieldName);
            if (field != null && !StringUtils.isEmpty(field.getValue())) {
                log.debug("e-mail address added: {}", field.getValue());
                try {
                    addresses.add(new InternetAddress(VariablesHelper.replaceMessage(field.getValue())));
                } catch (AddressException e) {
                    log.warn("Invalid e-mail address {}: {}", field.getValue(), e.getMessage());
                }
            }
        }
        return addresses;
    }


    private static class VariablesHelper {
        public static String replaceMessage(String value) {
            return value;
        }
    }
}


