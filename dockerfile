FROM jfrog.cicd.telkomsel.co.id/docker/openjdk:17-alpine-tz as prosb-fixgetfa


WORKDIR /apps/
COPY target/soapexample-0.0.1-SNAPSHOT.jar .

ENV JAVA_OPTS = ""

CMD ["sh", "-c", "java ${JAVA_OPTS} -jar soapexample-0.0.1-SNAPSHOT.jar"]

#CMD ["java","-jar","soapexample-0.0.1-SNAPSHOT.jar"]
