# shopping-backend: Spring Boot + NGINX load-balancing demo

## 1. Build (Java 21, Maven)
    mvn clean package

## 2. Run three instances (three terminals, or add & on the end)
    java -jar target/shopping-backend-0.0.1-SNAPSHOT.jar --server.port=8081 --app.server-name=SERVER-1
    java -jar target/shopping-backend-0.0.1-SNAPSHOT.jar --server.port=8082 --app.server-name=SERVER-2
    java -jar target/shopping-backend-0.0.1-SNAPSHOT.jar --server.port=8083 --app.server-name=SERVER-3

Check one:  curl localhost:8081/actuator/health   ->  {"status":"UP"}

## 3. Start NGINX with the included config
    sudo nginx -c "$(pwd)/nginx.conf"      # port 80 needs sudo; or change listen to 8080

## 4. Test round robin
    for i in 1 2 3 4 5; do curl -s localhost/api/server-info; echo; done
Expect SERVER-1, 2, 3, 1, 2.

## 5. Crash a server
Stop instance 2 (Ctrl+C), run the loop again. Every request still gets a 200,
from SERVER-3 or SERVER-1. NGINX logs "connect() failed (111: Connection refused)"
for 8082 and retries the next server (passive failure handling).

## 6. Least connections
Uncomment `least_conn;` in nginx.conf, then:  sudo nginx -s reload

## Stop NGINX
    sudo nginx -s stop
