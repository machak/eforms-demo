<#--html used in junit test-->

<#-- @ftlvariable name="form" type="com.onehippo.cms7.eforms.hst.model.Form" -->
<#-- @ftlvariable name="paragraph" type="java.lang.String" -->
<#-- @ftlvariable name="includeFieldData" type="java.lang.Boolean" -->
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<#function getRadioGroupValue field>
<#-- @ftlvariable name="field" type="com.onehippo.cms7.eforms.hst.model.AbstractField" -->
    <#list field.unescapedMultiValues?keys as key>
        <#if key = field.label>
            <#assign collection = field.unescapedMultiValues[key]>
            <#if collection[0]??>
                <#return (field.getDisplayValue(collection[0]))!collection[0]>
            </#if>
        </#if>
    </#list>
    <#return "">
</#function>

<#macro displayField field ancestor>
<#-- @ftlvariable name="field" type="com.onehippo.cms7.eforms.hst.model.AbstractField" -->
    <#if !ancestor.conditional || form.checkCondition(ancestor)>
        <#if !field.conditional || form.checkCondition(field)>
            <#if field.multiple>
                <#if field.type == "checkboxgroup">
                    <tr>
                        <td colspan="2">${field.labelOrName}</td>
                    </tr>
                    <#if field.unescapedMultiValues[field.label]??>
                        <#list field.unescapedMultiValues[field.label] as checkedValue>
                            <tr>
                                <td></td>
                                <#-- <escape> is added by com.onehippo.cms7.eforms.hst.util.FreemarkerHtmlEscapedClassTemplateLoader.addHtmlEscapeDirectives
                                 This value can contain <a> links that should not be escaped -->
                                <#noescape><td>${(field.getDisplayValue(checkedValue))!checkedValue}</td></#noescape>
                            </tr>
                        </#list>
                    </#if>
                <#else>
                    <tr><td colspan="2">
                            <table>
                                <#assign multiValues = field.unescapedMultiValues>
                                <thead>
                                <tr><th align="left" colspan="2">${field.labelOrName}</th></tr>
                                </thead>
                                <tbody>
                                <#list multiValues?keys as key>
                                    <tr>
                                        <td>${key}</td>
                                        <#assign collection = multiValues[key]>
                                        <#list collection as itemValue>
                                            <td>${(field.getDisplayValue(itemValue))!itemValue?replace("\r\n|\n", "<br />", "r")}</td>
                                        </#list>
                                    </tr>
                                </#list>
                                </tbody>
                            </table>
                        </td></tr>
                </#if>
            <#elseif field.type == "simpletextfield">
                <tr>
                    <td colspan="2">${field.labelOrName}</td>
                </tr>
            <#-- BEGIN custom part -->
            <#elseif field.type == "cprnumberfield" && field.unescapedValue?has_content>
                <tr>
                    <td>${field.labelOrName}</td>
                    <td>${(field.getDisplayValue(field.unescapedValue[0..5]))!field.unescapedValue[0..5]}-XXXX</td>
                </tr>
            <#-- END custom part -->
            <#else>
                <tr>
                    <td>${field.labelOrName}</td>
                    <#if field.type == "radiogroup">
                        <td>${getRadioGroupValue(field)}</td>
                    <#else>
                        <#if field.unescapedValue??>
                            <td>${(field.getDisplayValue(field.unescapedValue))!field.unescapedValue?replace("\r\n|\n", "<br />", "r")}</td>
                        <#else>
                            <td></td>
                        </#if>
                    </#if>
                </tr>
            </#if>
        </#if>
    </#if>
</#macro>

<head>
    <meta http-equiv="content-type" content="text/html;charset=UTF-8"/>
</head>
<body>
<#if paragraph??>
    <p>
        ${paragraph?replace("\r\n|\n", "<br />", "r")}</p>
</#if>
<#if includeFieldData>
    <table>
        <#list form.pages as page>
            <#list page.fields as field>
                <#assign fieldType = field.type>
                <#if fieldType == 'fieldgroup'>
                    <#if !field.conditional || form.checkCondition(field)>
                        <tr><th align="left" colspan="2">${field.labelOrName}</th></tr>
                        <#list field.fields as groupField>
                            <@displayField field=groupField ancestor=field/>
                        </#list>
                    </#if>
                <#else>
                    <@displayField field=field ancestor=page/>
                </#if>
            </#list>
        </#list>
    </table>
</#if>
<a href="http://www.nordeapension.dk"><img src="https://www.nordeapension.dk/binaries/content/gallery/logos/nordea-logoer/emails-logo-nordea.png" width="136" height="60"/></a>
</body>
</html>