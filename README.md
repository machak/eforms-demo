### Running locally
===============

This project uses the Maven Cargo plugin to run the CMS and site locally in Tomcat.
From the project root folder, execute:

    mvn clean package && mvn -P cargo.run

Access the CMS at http://localhost:8080/cms, and the site at http://localhost:8080/site

Logs are located in target/tomcat9x/logs

NOTE: You can change the SMTP connection information in conf/context.xml. 

(The default target is localhost:2525.)
Also, you should run an SMTP server to test all form examples sending e-mails on form submission.
If you don't have any accessible SMTP server for testing purpose, see the following section.


### Running an SMTP Server for local testing
========================================

Download https://github.com/gessnerfl/fake-smtp-server/releases/download/1.10.4/fake-smtp-server-1.10.4.jar
put [application.yaml] into same dir as above jar
run:
```shell
java -jar  fake-smtp-server-1.10.4.jar
google-chrome http://localhost:9090


```

### testing:

access http://localhost:8080/site/pluggedin


### relevant links/classes:
demo/site/src/main/java/com/onehippo/cms7/eforms/demo/behaviors
http://localhost:8080/cms/content/path/content/documents/hippoaddoneformsdemo/forms/pluggedin-form
http://localhost:8080/cms/console/?1&path=/hst:hst/hst:configurations/hippoaddoneformsdemo/hst:components/pluggedinform
