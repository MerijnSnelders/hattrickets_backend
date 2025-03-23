FROM gradle:8.12.1-jdk21
WORKDIR /opt/app
COPY ./build/libs/backend-0.0.1-SNAPSHOT.jar ./

ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar backend-0.0.1-SNAPSHOT.jar"]