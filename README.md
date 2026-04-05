# springai-mongodb

Spring AI + MongoDB local only ! 

# MongoDB docs

https://www.mongodb.com/pt-br/docs/atlas/atlas-vector-search/tutorials/vector-search-quick-start/?deployment-type=self&embedding=byo&interface=mongosh#std-label-vector-search-quick-start

Get also Compass:

https://www.mongodb.com/products/tools/compass

# Quickstart

## create secret key

```
echo -n "devmultitask" > secrets/mongot/mongot-password.txt
chmod 400 secrets/mongot/mongot-password.txt
mkdir -p data/mongot data/mongod
chmod -Rv 777 data/
docker compose up
```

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