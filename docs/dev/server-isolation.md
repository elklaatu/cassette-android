# Server resource isolation

Keep the user’s personal Navidrome (or other production Subsonic server) off
the path used by agents and routine development.

## Why

Agent ticks and local debugging have historically probed a live personal
server (library refresh, cover art, lyrics, search). That adds load and can
mutate playlists/library data. Isolation keeps listening uninterrupted while
Cassette still gets solid verification.

## Layers

### 1. Policy (default)

- Agent loop rules: `.cursor/rules/server-isolation.mdc`
- Prefer Accept criteria that need **no** Subsonic network
- Personal / production hosts are forbidden for agent verification

### 2. Disposable live server (optional)

Local Navidrome via Docker:

```bash
cd docker/navidrome
docker compose up -d
```

- UI / API: `http://127.0.0.1:4533`
- Create the admin user on first browser visit (local-only by default)
- Drop a few royalty-free tracks into `docker/navidrome/music/` then scan
  the library in the Navidrome UI

Alternatively use the [public Navidrome demo](https://www.navidrome.org/demo/)
when Accept needs a real HTTP Subsonic server and Docker is unavailable.

### 3. Fixtures / mock HTTP (preferred for automated tests)

- JSON shapes and helpers live under
  `shared/data/src/commonTest/kotlin/.../remote/subsonic/`
- Tests use Ktor `MockEngine` so remote datasources never leave process
- Run: `./gradlew :shared:data:jvmTest`

Add a fixture when a ticket needs a Subsonic response shape that is not
already covered (search, artists, lyrics, …). Prefer extending fixtures over
hitting any live host.

## Credentials

- Do not commit personal server URLs, passwords, or tokens
- Docker local credentials above are disposable defaults only
- Agent secrets are not required for routine ticks that stay on fixtures
