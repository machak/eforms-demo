package com.onehippo.cms7.eforms.demo.behaviors;

import org.apache.commons.lang3.LocaleUtils;
import org.hippoecm.hst.container.RequestContextProvider;
import org.hippoecm.hst.core.request.HstRequestContext;
import org.hippoecm.hst.resourcebundle.CompositeResourceBundle;
import org.hippoecm.hst.resourcebundle.ResourceBundleUtils;
import org.hippoecm.hst.utils.MessageUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.RepositoryException;
import javax.jcr.query.Query;
import javax.jcr.query.RowIterator;
import java.util.*;

public class VariablesHelper {

    private static final Logger log = LoggerFactory.getLogger(ResourceBundleUtils.class);

    private static final String VARIABLE_PREFIX = "[[", VARIABLE_SUFFIX = "]]";

    public static final String VARIABLES_REQUEST_PARAM = "variables";
    public static final String VARIABLES_FOLDER_PATH = "administration/variables";
    public static final String RESOURCEBUNDLE_ID_ATTRIBUTE = "resourcebundle:id";
    public static final String RESOURCEBUNDLE_DOCUMENTTYPE_NAME = "resourcebundle:resourcebundle";

    private static final String JCR_PUBLICATION_DATE = "hippostdpubwf:publicationDate";

    /**
     * This method uses the same logic inside the org.hippoecm.hst.tag.MessagesReplaceTag#doEndTag()
     *
     * @param textContent text possibly containing variables to replace
     * @return textContent with resolved variables
     */
    public static String replaceMessage(final String textContent) {
        return MessageUtils.replaceMessagesByBundle(getVariablesResourceBundle(), textContent, VARIABLE_PREFIX, VARIABLE_SUFFIX);
    }

    /**
     * Current solution uses resource bundle to store website variables: it allows to show different values in different
     * channels. We iterate over the folder containing all the variables resourcebundles and create a composite
     * resourcebundle out of them
     *
     * @param localeName locale to load the variable from
     * @return a composite ResourceBundle of all variables bundles or empty bundle if no variables are set
     */
    public static ResourceBundle getVariablesResourceBundle(String localeName) {
        Locale locale = LocaleUtils.toLocale(localeName);

        HstRequestContext hstRequestContext = RequestContextProvider.get();
        if (hstRequestContext != null) {

            String variablesFolderPath = hstRequestContext.getSiteContentBasePath() + "/" + VARIABLES_FOLDER_PATH;
            //availability constraint (live or preview) is not needed since is given by the user making the request
            String statement = "//" + variablesFolderPath + "//element(*, " + RESOURCEBUNDLE_DOCUMENTTYPE_NAME + ")/@" + RESOURCEBUNDLE_ID_ATTRIBUTE + " order by @" + JCR_PUBLICATION_DATE + " descending";

            try {
                Query query = hstRequestContext.getSession().getWorkspace().getQueryManager().createQuery(statement, Query.XPATH);
                RowIterator entries = query.execute().getRows();
                if (entries.getSize() != 0) {
                    List<ResourceBundle> allVariableResourceBundles = new ArrayList<>();

                    while (entries.hasNext()) {
                        String bundleName = entries.nextRow().getValue(RESOURCEBUNDLE_ID_ATTRIBUTE).getString();
                        //using directly the HST ResourceBundleUtil to reduce overhead
                        allVariableResourceBundles.add(ResourceBundleUtils.getBundle(bundleName, locale));
                    }
                    //in case of resource bundles containing entries with identical keys or resource bundle with the
                    //same id, the last published one will be always preferred. This is caused by the order by parameter
                    //placed in the jcr query statement
                    ResourceBundle[] resourceBundles = allVariableResourceBundles.stream().toArray(ResourceBundle[]::new);
                    return new CompositeResourceBundle(resourceBundles);
                }
            } catch (RepositoryException e) {
                log.warn("Fail to query for variables resource bundle nodes", e);
            }

        }

        //Never return null to caller
        return new ResourceBundle() {
            @Override
            public Enumeration<String> getKeys() {
                return null;
            }

            @Override
            protected Object handleGetObject(final String key) {
                return null;
            }
        };
    }

    /**
     * Current solution uses resource bundle to store website variables: it allows to show different values in different
     * channels. We iterate over the folder containing all the variables resourcebundles and create a composite
     * resourcebundle out of them
     *
     * @return a composite ResourceBundle of all variables bundles or empty bundle if no variables are set
     */
    public static ResourceBundle getVariablesResourceBundle() {

        HstRequestContext hstRequestContext = RequestContextProvider.get();
        if (hstRequestContext != null) {
            //String bundleLocaleName = ResourceBundleUtils.getBundle("", Locale.US);
            return getVariablesResourceBundle(Locale.US.toString());
        }

        //Never return null to caller
        return new ResourceBundle() {
            @Override
            public Enumeration<String> getKeys() {
                return null;
            }

            @Override
            protected Object handleGetObject(final String key) {
                return null;
            }
        };
    }
}

