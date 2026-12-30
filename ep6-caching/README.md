# Ep 06: Caching (cache-aside with Redis)

A small ShopEasy product API in Spring Boot. Every database read waits
500 ms on purpose, so you can see the cache working:

| Request | What happens | tookMs |
|---|---|---|
| first `GET /products/phone-x` | cache MISS, reads the database, stores the result in Redis | ~500 |
| next `GET` | cache HIT, database not touched | a few |
| `PUT /products/phone-x/price?value=15000` | database updated, cached copy deleted | |
| next `GET` | MISS again, new price, stored again | ~500 |
| `GET` after 10 s of no reads | the 10 s TTL has run out: MISS, refill | ~500 |
| `POST /checkout/phone-x` | money path: always reads the database | |

## Run it

With Docker:

    docker compose up --build
    ./demo.sh                 # in a second terminal

Or yourself (Java 21, Maven, Redis):

    redis-server
    mvn spring-boot:run
    ./demo.sh

Restart the app to reset the price to 20000.

## Watch the cache live

    docker compose exec redis redis-cli      # or just: redis-cli
    KEYS *                                   # shopeasy:products::phone-x
    TTL "shopeasy:products::phone-x"         # seconds left before it expires
    GET "shopeasy:products::phone-x"         # the stored product (Java-serialized bytes)

## Where the caching lives

- `ProductService.getProduct`: `@Cacheable` checks the `products` cache first; the method body, and the database read, only run on a miss.
- `ProductService.changePrice`: `@CacheEvict` deletes the cached copy after the database is updated.
- `ProductService.priceForCheckout`: no cache, on purpose.
- `application.properties`: Redis as the cache store, `time-to-live=10s`.
- `ProductController`: checks the cache before the call, so each response says `HIT` or `MISS` and how long it took.
