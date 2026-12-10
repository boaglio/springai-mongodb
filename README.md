# springai-mongodb

Spring AI + MongoDB local only ! 

# MongoDB docs

https://www.mongodb.com/pt-br/docs/atlas/atlas-vector-search/tutorials/vector-search-quick-start/?deployment-type=self&embedding=byo&interface=mongosh#std-label-vector-search-quick-start

Get also Compass:

https://www.mongodb.com/products/tools/compass

# Quickstart

## create secret key

```
mkdir -p secrets/mongot
install -m 600 /dev/null secrets/mongot/mongot-password.txt
echo -n "devmultitask" > secrets/mongot/mongot-password.txt
chmod 400 secrets/mongot/mongot-password.txt
mkdir -p data/mongot data/mongod
chmod -R 777 data/ 2>/dev/null || true
docker compose up
```

Notes on those steps:

- mongot refuses to start unless the password file is readable by its owner only,
  so the `chmod 400` is required. Git does not preserve that bit, so a fresh clone
  gets the file back at `644`/`664` and you have to run these steps again.
- `install -m 600` resets the file to writable first. Without it the steps cannot be
  re-run in an existing checkout: `chmod 400` leaves the file read-only, so the
  `echo` fails with `Permission denied`.
- The password must have no trailing newline — hence `echo -n`.
- `chmod -R 777 data/` fails on the root-owned files the containers write into
  `data/` once the stack has run. Only the two top-level directories need to be
  writable, so those errors are expected — hence the `2>/dev/null || true`, which
  also keeps the block safe under `set -e`.

## Compass Connection String:

```
mongodb://127.0.0.1:27017/?directConnection=true&serverSelectionTimeoutMS=2000
```

# Run

```
mvn spring-boot:run
```
http://localhost:8080/


![home.png](home.png)

# Teardown

```
docker compose down -v
docker run --rm --user 0:0 -v "$PWD:/work" --entrypoint sh \
  mongodb/mongodb-community-server:latest -c 'rm -rf /work/data'
```

mongot writes root-owned files under `data/mongot`, so a plain `rm -rf data` fails
with `Permission denied` as your own user. The mongod image runs as a non-root user,
so `--user 0:0` is needed for the cleanup container to remove them.

**After a teardown, re-run the quickstart before `docker compose up` again.** With
`data/` missing, Compose recreates those bind mounts as `root:root`, and mongod runs
as a non-root user, so it dies on startup with:

```
Error creating journal directory ... /data/db/journal: Permission denied
```

mongod then exits (it has no restart policy) while mongot keeps retrying and floods
the log with `Topology cache is unavailable` — which looks like a mongot problem but
is really mongod being dead. The `mkdir -p data/...` + `chmod 777` steps exist to
create those directories as your own user, so they must run before every fresh start.

# Notes

`secrets/mongot/mongot-password.txt` is gitignored, so a fresh clone does not have
it — the quickstart creates it, which is why `mkdir -p secrets/mongot` comes first
(git does not track empty directories, and `install` will not create parents).

It was tracked until it got untracked, so the old value is still reachable in git
history. That is harmless for a throwaway local-only password; change it here and in
`init-mongo.sh` if you ever reuse this setup for anything that matters.