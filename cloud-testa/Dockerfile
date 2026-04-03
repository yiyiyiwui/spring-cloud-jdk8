FROM openjdk:8-jre-slim
LABEL maintainer="你的名字"
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone
WORKDIR /app
EXPOSE 1315
COPY target/cloud-testa-0.0.1-SNAPSHOT.jar app.jar
ENV JAVA_OPTS="-Xms512m -Xmx1024m -Dspring.profiles.active=dev"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]