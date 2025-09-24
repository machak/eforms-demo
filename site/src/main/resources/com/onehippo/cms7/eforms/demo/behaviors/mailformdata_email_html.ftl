<#--html used in junit test-->

<#-- @ftlvariable name="form" type="com.onehippo.cms7.eforms.hst.model.Form" -->
<#-- @ftlvariable name="paragraph" type="java.lang.String" -->
<#-- @ftlvariable name="includeFieldData" type="java.lang.Boolean" -->
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<!-- Ensure proper UTF-8 encoding so special character render correctly-->
<meta http-equiv="content-type" content="text/html; chaeset=UTF-8"/>
</head>
<body>
<#function getRadioGroupValue field>
<#-- @ftlvariable name="field" type="com.onehippo.cms7.eforms.hst.model.AbstractField" -->
  <#list field.unescapedMultiValues?keys as key>
    <#if key == field.label>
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
            <td colspan="2">${field.labelOrName!?no_esc}</td>
        </tr>
          <#if field.unescapedMultiValues[field.label]??>
            <#list field.unescapedMultiValues[field.label] as checkedValue>
            <tr>
                <td></td>
              <#-- <escape> is added by com.onehippo.cms7.eforms.hst.util.FreemarkerHtmlEscapedClassTemplateLoader.addHtmlEscapeDirectives
               This value can contain <a> links that should not be escaped -->
              <td><#noescape>${(field.getDisplayValue(checkedValue))!checkedValue?replace("\r\n", "<br />", "r")}</#noescape></td>
            </tr>
            </#list>
          </#if>
        <#else>
        <tr><td colspan="2">
            <table>
            <thead>
            <tr><th align = "left" colspan ="2">${filed.labelOrName!?no_esc}<th></tr>
            </thead>
            </tbody>
              <#assign multiValues = field.unescapedMultiValues>
              <!-- fixed variable assignment -->
                  <#list multiValues?keys as key>
                  <tr>
                      <td>${key!?no_esc}</td>
                    <#assign collection = multiValues[key]>
                    <#list collection as itemValue>
                     <!-- fixed FreeMarker syntax -->
                        <td><#noescape>
                        ${(field.getDisplayValue(itemValue))!itemValue?replace("\r\n", "<br />", "r")}</#noescape></td>
                    </#list>
                  </tr>
                  </#list>
                </tbody>
            </table>
        </td></tr>
        </#if>
      <#elseif field.type == "simpletextfield">
      <tr>
          <td colspan="2">${field.labelOrName!?no_esc}</td><!-- fixed>
      </tr>
      <#-- BEGIN custom part -->
      <#elseif field.type == "cprnumberfield" && field.unescapedValue?has_content>
      <tr>
          <td>${field.labelOrName!?no_esc}</td>
          <td>${(field.getDisplayValue(field.unescapedValue))!field.unescapedValue!?no_esc}</td>
      </tr>
      <#-- END custom part -->
      <#else>
      <tr>
          <td>${field.labelOrName!?no_esc}</td>
        <#if field.type == "radiogroup">
            <td>${getRadioGroupValue(field)!?no_esc}</td>
        <#else>
          <#if field.unescapedValue??>
              <td>
              <#noescape>
              ${(field.getDisplayValue(field.unescapedValue))!field.unescapedValue?replace("\r\n", "<br />", "r")}</td>
               <#noescape>
               </td>
          <#else>
              <td></td>
          </#if>
        </#else>
      </tr>
      </#if>
    </#if>
  </#if>
</#macro>
<!-- UFT-8 Test: -> place at the very end of body-->
<hr/>
<p>UFT-8 Test -> æ ø å </p>

<head>
    <meta http-equiv="content-type" content="text/html;charset=UTF-8"/>
</head>
<body>
<#if paragraph??>
<p>${paragraph?replace("\r\n", "<br />", "r")}</p>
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
</body>
</html>
