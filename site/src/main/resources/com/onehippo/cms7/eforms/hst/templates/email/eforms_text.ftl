<#--
  Copyright 2012-2025 Bloomreach

  -->
<#-- @ftlvariable name="form" type="com.onehippo.cms7.eforms.hst.model.Form" -->
<#-- @ftlvariable name="paragraph" type="java.lang.String" -->
<#-- @ftlvariable name="includeFieldData" type="java.lang.Boolean" -->
<#-- @ftlvariable name="field" type="com.onehippo.cms7.eforms.hst.model.AbstractField" -->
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
                    ${field.labelOrName}:<#t>
                    <#if field.unescapedMultiValues[field.label]??>
                        <#list field.unescapedMultiValues[field.label] as checkedValue>
                        ${(field.getDisplayValue(checkedValue))!checkedValue};<#t>
                        </#list>
                    </#if>
                <#else>
                    <#assign multiValues = field.unescapedMultiValues>
                    ${field.labelOrName}:<#lt>
                    <#list multiValues?keys as key>
                        -${key}:<#t>
                        <#assign collection = multiValues[key]>
                        <#list collection as itemValue>
                            ${(field.getDisplayValue(itemValue))!itemValue};<#lt>
                        </#list>
                    </#list>
                </#if>
            <#else>
                ${field.labelOrName}:<#t>
                <#if field.type == "radiogroup">
                    ${getRadioGroupValue(field)}<#lt>
                <#else>
                    <#if field.unescapedValue??>
                        ${(field.getDisplayValue(field.unescapedValue))!field.unescapedValue}<#lt>
                    </#if>
                </#if>
            </#if>
        </#if>
    </#if>
</#macro>

<#if form.title??>
    ${form.title}<#lt>
<#elseif form.displayName??>
    ${form.displayName}<#lt>
</#if>
<#if paragraph??>
    ${paragraph}<#lt>
</#if>
<#if includeFieldData>
    <#list form.pages as page>
        <#list page.fields as field>
            <#assign fieldType = field.type>
            <#if fieldType == 'fieldgroup'>
                <#if !field.conditional || form.checkCondition(field)>
                    ${field.labelOrName}:
                    <#list field.fields as groupField>
                    <@displayField field=groupField ancestor=field/>
                    </#list>
                </#if>
            <#else>
                <@displayField field=field ancestor=page/>
            </#if>
        </#list>
    </#list>
</#if>
