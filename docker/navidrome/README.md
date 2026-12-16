# Local Navidrome (disposable)

```bash
docker compose up -d
```

Open `http://127.0.0.1:4533`, create the admin user on first launch, drop
audio files into `music/`, then run a library scan.

This stack is for agent/dev Accept checks that need a real Subsonic HTTP
server. Do not point it at personal library paths that also serve production
listening. Full policy: [docs/dev/server-isolation.md](../../docs/dev/server-isolation.md).
