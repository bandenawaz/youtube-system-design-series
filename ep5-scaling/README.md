# Ep 05: Vertical vs horizontal scaling (stateless servers)

A tiny ShopEasy cart in Spring Boot, run as two copies (SERVER-A, SERVER-B)
behind NGINX round robin. One setting decides where the cart lives:

| SESSION_STORE | Where the cart lives | What you see |
|---|---|---|
| `memory` (default) | inside each server | the cart appears and disappears as NGINX switches servers |
| `redis` | in Redis, shared by both | same cart on every server, even after one is stopped |

The code never changes. Only where the session is stored does.

## Option 1: one command with Docker

    docker compose up --build                       # run 1: sessions in memory
    ./demo.sh                                        # in a second terminal

    docker compose down
    SESSION_STORE=redis docker compose up --build   # run 2: sessions in Redis
    ./demo.sh

    docker compose stop app-a                        # run 3: kill SERVER-A
    ./demo.sh

## Option 2: run it yourself (Java 21, Maven, NGINX, Redis)

    mvn clean package
    redis-server                                     # only needed for SESSION_STORE=redis

    # two terminals; use SESSION_STORE=redis for runs 2 and 3
    SESSION_STORE=memory PORT=8081 SERVER_NAME=SERVER-A java -jar target/shopeasy-cart-0.0.1-SNAPSHOT.jar
    SESSION_STORE=memory PORT=8082 SERVER_NAME=SERVER-B java -jar target/shopeasy-cart-0.0.1-SNAPSHOT.jar

    nginx -c "$(pwd)/nginx.conf"                     # listens on 8080, plain round robin
    ./demo.sh

For run 3, stop SERVER-A with Ctrl+C and run `./demo.sh` again.

## What demo.sh does

Adds a phone to the cart (`POST /cart/items?product=phone`), then refreshes
`GET /cart` four times through NGINX, keeping the browser cookie each time.
Each line shows which server answered and how many items it sees.

**Run 1, memory:** the cart is only on the server that took the POST, so the
count flips between 1 and 0:

    {"server":"SERVER-B","sessionStore":"memory","count":0,"items":[]}
    {"server":"SERVER-A","sessionStore":"memory","count":1,"items":["phone"]}

**Run 2, redis:** both servers read the same session from Redis, so every
line shows `"count":1`.

**Run 3, redis with SERVER-A stopped:** NGINX skips the dead server, SERVER-B
answers every request, and the phone is still in the cart.

## Why it works

- `CartController` stores the cart in the HTTP session and never reads it
  from anywhere else.
- `application-memory.properties` switches Spring Session off, so Tomcat keeps
  sessions in each server's own memory.
- `application-redis.properties` leaves Spring Session on, so every session is
  saved in Redis under `shopeasy:session`.
- `nginx.conf` has no `ip_hash` and no sticky sessions: any server can get
  any request.
