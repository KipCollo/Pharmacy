FROM amazoncorretto:21

WORKDIR /app

COPY /target/api-1.0.0.jar .

EXPOSE 8080

ENV DB_URL=jdbc:postgresql://localhost:5432/Pharmacy
ENV MAIL_HOST=localhost

CMD java -jar -Dspring.datasource.url=${DB_URL} -Dspring.mail.host=${MAIL_HOST} api-1.0.0.jar
