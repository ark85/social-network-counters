# social-network-counters

## How to start

* Fill `.env` file (see `.env.example`)
  * Generate `JWT_SECRET` by e.g. `Encoders.BASE64.encode(Jwts.SIG.HS256.key().build().getEncoded())` (or any other way)
* Create external network `counters` if it does not exist yet
  * Call `docker network create counters`
* Call `docker compose -f ./docker-compose.yml -p social-network-counters up -d`
  * Add `--build` option to recreate image after application changes
