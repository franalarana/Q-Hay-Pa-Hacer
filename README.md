<div align="center">

<img src="frontend/public/logo-bowl.png" alt="Logo de Qué hay pa' hacer" width="140">

# Qué hay pa' hacer

**Dinos qué tienes en la despensa y te decimos qué puedes cocinar.**

![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-25-E76F00)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-FF6600?logo=rabbitmq&logoColor=white)
![Kafka](https://img.shields.io/badge/Apache_Kafka-7.5-231F20?logo=apachekafka&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)

</div>

---

## Contenido

1. [De qué trata el proyecto](#1-de-qué-trata-el-proyecto)
2. [Cómo está armado](#2-cómo-está-armado)
3. [Qué instalar y qué tener abierto](#3-qué-instalar-y-qué-tener-abierto)
4. [Revisión previa: puertos y Docker](#4-revisión-previa-puertos-y-docker)
5. [Opción A: ejecutar en modo desarrollo (recomendada)](#5-opción-a-ejecutar-en-modo-desarrollo-recomendada)
6. [Opción B: ejecutar todo con Docker](#6-opción-b-ejecutar-todo-con-docker)
7. [Comprobar que todo funciona](#7-comprobar-que-todo-funciona)
8. [Apagar el proyecto](#8-apagar-el-proyecto)
9. [Solución de problemas](#9-solución-de-problemas)
10. [Comandos de Docker Compose](#10-comandos-de-docker-compose)
11. [Referencia técnica](#11-referencia-técnica)
12. [Autores](#12-autores)

> **Si es tu primera vez**, sigue las secciones 3, 4, 5 y 7 en ese orden. Si algo falla, busca el mensaje de error en la [sección 9](#9-solución-de-problemas).

---

## 1. De qué trata el proyecto

Es una aplicación web para decidir qué cocinar con lo que ya hay en la casa. Guardas tus ingredientes en una despensa virtual y la aplicación los compara con cada receta usando un semáforo:

| Color | En un ingrediente | En una receta |
|---|---|---|
| **Verde** | Tienes la cantidad suficiente | Tienes todo: lista para cocinar |
| **Amarillo** | Lo tienes, pero no alcanza | Tienes solo una parte de lo necesario |
| **Rojo** | No lo tienes | No tienes ninguno de los ingredientes |

Además puedes:

- Crear, editar y eliminar tus propias recetas.
- Guardar recetas favoritas.
- Registrar lo que cocinaste y revisar tu historial.
- Ver los ingredientes más comunes y las recetas más cocinadas de la semana.

Para entrar se usa una cuenta Microsoft autorizada por el equipo en Microsoft Entra ID (Azure AD).

---

## 2. Cómo está armado

```mermaid
flowchart LR
    U[Navegador] --> F[Frontend<br>React]
    F -->|API REST| B[Backend<br>Spring Boot]
    F -.->|Inicio de sesión| A[Microsoft Entra ID]
    B --> D[(MySQL)]
    B <--> R[RabbitMQ<br>2 nodos]
    B <--> K[Kafka<br>3 brokers]
```

| Pieza | Para qué sirve |
|---|---|
| **Frontend** | Las pantallas que ve el usuario |
| **Backend** | La lógica: recetas, despensa, permisos y comparaciones |
| **MySQL** | Guarda usuarios, recetas, despensas e historial |
| **RabbitMQ** | Procesa tareas en segundo plano: tickets de cocina, avisos de despensa y favoritos |
| **Kafka** | Transmite eventos para calcular el ranking de ingredientes |
| **Zookeeper** | Coordina los brokers de Kafka. Funciona solo, no hay que tocarlo |

```text
Q-Hay-Pa-Hacer/
├── backend/             API en Spring Boot
├── frontend/            Aplicación en React + Vite
├── docker-compose.yml   Define los contenedores
├── rabbitmq.conf        Configuración del clúster RabbitMQ
└── Q-Hay-Pa-Hacer-Postman-Collection.json
```

> **Importante:** MySQL **no** viene en `docker-compose.yml`. Hay que tenerlo aparte, como se explica en el [paso 5.2](#52-preparar-mysql).

---

## 3. Qué instalar y qué tener abierto

Esta guía usa Windows y PowerShell.

### Programas necesarios

| Programa | Versión | Para qué | Cómo comprobarlo |
|---|---|---|---|
| [Git](https://git-scm.com/downloads) | Cualquiera reciente | Descargar el proyecto | `git --version` |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Con Compose v2 | RabbitMQ y Kafka | `docker compose version` |
| [JDK](https://adoptium.net/) | 25 | Backend (opción A) | `java -version` |
| [Node.js](https://nodejs.org/) | 22.12 o superior | Frontend (opción A) | `node -v` |
| [MySQL](https://dev.mysql.com/downloads/) | 8 | Base de datos | Ver el [paso 5.2](#52-preparar-mysql) |

Maven no se instala: el proyecto incluye `mvnw.cmd`, que lo descarga solo. [Postman](https://www.postman.com/downloads/) es opcional, para probar la API.

### Antes de ejecutar, ten abierto

- [ ] **Docker Desktop**, esperando a que diga **Engine running**. Abrir la ventana no basta: el motor puede tardar un par de minutos.
- [ ] **MySQL** encendido.
- [ ] **Conexión a internet**. El backend consulta a Microsoft al arrancar; sin internet no inicia.
- [ ] **PowerShell**. En la opción A vas a usar dos ventanas a la vez.

---

## 4. Revisión previa: puertos y Docker

Casi todos los problemas al ejecutar vienen de aquí. Son dos minutos y ahorran mucho tiempo.

### 4.1 Comprobar que Docker responde

```powershell
docker info
```

Si aparece `failed to connect to the docker API`, Docker Desktop está cerrado o todavía está iniciando.

### 4.2 Limpiar ejecuciones anteriores

Los contenedores viejos se encienden solos al abrir Docker y ocupan puertos. Míralos con:

```powershell
docker ps -a
```

Si aparecen nombres que empiezan con `quehaypahacer_`, elimínalos desde la carpeta del proyecto:

```powershell
docker compose down
```

### 4.3 Comprobar que los puertos están libres

```powershell
Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue |
  Where-Object LocalPort -in 80,443,2181,5173,5672,5673,8080,8085,9092,9093,9094,15672,15673 |
  Select-Object LocalPort, OwningProcess, @{n='Programa';e={(Get-Process -Id $_.OwningProcess).ProcessName}} |
  Sort-Object LocalPort -Unique
```

Si no muestra nada, está todo libre. Si muestra alguno, ve a [Un puerto está ocupado](#un-puerto-está-ocupado).

| Puerto | Quién lo usa | Opción |
|---|---|---|
| 5173 | Frontend en desarrollo | A |
| 80 y 443 | Frontend en Docker | B |
| 8080 | Backend | A y B |
| 3306 | MySQL | A y B |
| 5672 y 5673 | RabbitMQ, nodos 1 y 2 | A y B |
| 15672 y 15673 | Panel web de RabbitMQ | A y B |
| 9092, 9093 y 9094 | Kafka, brokers 1, 2 y 3 | A y B |
| 2181 | Zookeeper | A y B |
| 8085 | Panel web de Kafka | A y B |

El 3306 no está en el comando porque **sí** debe estar ocupado, por tu propio MySQL.

---

## 5. Opción A: ejecutar en modo desarrollo (recomendada)

RabbitMQ y Kafka corren en Docker; el backend y el frontend corren directo en tu computador. Es la forma más simple de ver errores y probar cambios.

### 5.1 Descargar el proyecto

```powershell
git clone https://github.com/franalarana/Q-Hay-Pa-Hacer.git
cd Q-Hay-Pa-Hacer
```

### 5.2 Preparar MySQL

Elige **una** de las dos alternativas.

**Ya tengo MySQL instalado.** Solo comprueba que esté encendido:

```powershell
Get-Service *mysql*
```

Debe decir `Running`. Si dice `Stopped`, inícialo desde la aplicación *Servicios* de Windows. Necesitarás la clave de tu usuario `root`.

**No tengo MySQL.** Créalo en Docker, cambiando `TU_CLAVE` por la que quieras:

```powershell
docker run -d --name mysql_recetas -e MYSQL_ROOT_PASSWORD=TU_CLAVE -p 3306:3306 -v mysql_recetas_data:/var/lib/mysql mysql:8
```

Ese comando se ejecuta una sola vez. Los días siguientes basta con `docker start mysql_recetas`.

No hay que crear la base ni las tablas: el backend crea `quehaypahacer` y carga las recetas iniciales al arrancar.

### 5.3 Levantar RabbitMQ y Kafka

Desde la carpeta raíz del proyecto:

```powershell
docker compose up -d rabbitmq1 rabbitmq2 zookeeper kafka1 kafka2 kafka3 kafka-ui
```

La primera vez descarga las imágenes y puede tardar varios minutos. Los avisos `The "DB_URL" variable is not set` son normales en esta opción.

Espera cerca de un minuto y revisa:

```powershell
docker compose ps
```

`rabbitmq1`, `rabbitmq2`, `kafka1`, `kafka2` y `kafka3` deben decir **healthy**. No sigas hasta que eso ocurra.

### 5.4 Encender el backend

En la **primera ventana** de PowerShell, desde la raíz del proyecto:

```powershell
cd backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="TU_CLAVE"
.\mvnw.cmd spring-boot:run
```

Está listo cuando aparece `Started BackendApplication`. Puede demorar un minuto o más, sobre todo la primera vez. **Deja esta ventana abierta.**

> Las variables `$env:` duran solo mientras esa ventana esté abierta. Si abres otra, escríbelas de nuevo. Con este comando el backend **no** lee el archivo `.env`.

#### Dónde va la clave de MySQL

Cambia `TU_CLAVE` por la clave del usuario `root` de **tu** MySQL, la que elegiste al instalarlo. Si usas otro usuario, cambia también `DB_USERNAME`.

El backend recibe esos datos en `backend/src/main/resources/application.yml` (este proyecto usa ese archivo en lugar de `application.properties`):

```yaml
datasource:
  url: ${DB_URL:jdbc:mysql://localhost:3306/quehaypahacer?...}
  username: ${DB_USERNAME:root}
  password: ${DB_PASSWORD:clave_por_defecto}
```

Lo que está después de los dos puntos es el valor que se usa si no defines la variable. Con los comandos `$env:` de arriba **no necesitas editar este archivo**.

Si ejecutas el backend con el botón de tu editor, esas variables de la terminal no le llegan. Defínelas en la configuración de ejecución del editor o, como alternativa, reemplaza `clave_por_defecto` por tu clave en `application.yml`. En ese caso **no subas ese cambio a GitHub**, porque tu clave quedaría visible.

### 5.5 Encender el frontend

En una **segunda ventana** de PowerShell, desde la raíz del proyecto:

```powershell
cd frontend
npm ci
npm run dev
```

`npm ci` instala las dependencias: solo hace falta la primera vez o cuando cambien. **Deja también esta ventana abierta.**

### 5.6 Entrar

Abre **http://localhost:5173** e inicia sesión con tu cuenta Microsoft autorizada. Luego sigue con la [sección 7](#7-comprobar-que-todo-funciona).

---

## 6. Opción B: ejecutar todo con Docker

Frontend, backend, RabbitMQ y Kafka corren en contenedores. No necesitas Java ni Node, pero sí MySQL ([paso 5.2](#52-preparar-mysql)). Si vienes de la opción A, cierra antes el backend con `Ctrl + C` para liberar el puerto 8080.

### 6.1 Crear el archivo `.env`

En la raíz del proyecto, junto a `docker-compose.yml`:

```powershell
notepad .env
```

Acepta crear el archivo, pega esto y cambia `TU_CLAVE` por la clave del usuario `root` de tu MySQL:

```dotenv
DB_URL=jdbc:mysql://host.docker.internal:3306/quehaypahacer?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
DB_USERNAME=root
DB_PASSWORD='TU_CLAVE'
```

Se usa `host.docker.internal` porque, dentro de un contenedor, `localhost` es el propio contenedor y no tu computador.

> **No subas el archivo `.env` a GitHub**: contiene tu clave. Antes de cada commit revisa con `git status` que no esté incluido.

### 6.2 Crear los certificados locales

El frontend en Docker usa HTTPS y no arranca sin certificados. Se crean una sola vez:

```powershell
New-Item -ItemType Directory -Force "$HOME\certs"
docker run --rm -v "${HOME}\certs:/certs" alpine/openssl req -x509 -newkey rsa:2048 -nodes -days 365 -subj "/CN=localhost" -keyout /certs/privkey.pem -out /certs/fullchain.pem
```

En la carpeta `certs` de tu usuario deben quedar `fullchain.pem` y `privkey.pem`. Son solo para pruebas locales.

### 6.3 Construir y levantar

```powershell
docker compose up -d --build
```

La primera vez puede tardar bastante. Luego revisa el estado y sigue el arranque del backend:

```powershell
docker compose ps
docker compose logs -f backend
```

Cuando aparezca `Started BackendApplication`, sal de los logs con `Ctrl + C` (no apaga nada).

### 6.4 Entrar

Abre **http://localhost**, sin `https` ni número de puerto.

---

## 7. Comprobar que todo funciona

| Qué revisar | Dirección | Resultado esperado |
|---|---|---|
| Aplicación, opción A | http://localhost:5173 | Página de inicio |
| Aplicación, opción B | http://localhost | Página de inicio |
| Backend | http://localhost:8080/api/public/health | `{"status":"ok"}` |
| Base de datos | http://localhost:8080/api/ingredientes | Lista de ingredientes |
| Panel de RabbitMQ | http://localhost:15672 | Usuario y clave: `quehaypahacer` |
| Panel de Kafka | http://localhost:8085 | Clúster con 3 brokers |

En el panel de RabbitMQ, la pestaña **Overview** debe mostrar dos nodos (`rabbit@rabbit1` y `rabbit@rabbit2`). En **Queues and Streams** deben verse seis colas que empiezan con `recetas.`; aparecen recién cuando el backend se conecta.

Como prueba final, inicia sesión, agrega un ingrediente y busca en los logs del backend las líneas `[PUBLISHER]` y `[ACK]`: confirman que RabbitMQ está comunicado.

---

## 8. Apagar el proyecto

**Opción A:** presiona `Ctrl + C` en las ventanas del backend y del frontend. Luego, desde la raíz:

```powershell
docker compose down
```

**Opción B:** solo `docker compose down`.

Si creaste MySQL con Docker, apágalo con `docker stop mysql_recetas`.

Tus recetas y usuarios se conservan, porque están en MySQL. Lo que se pierde son los mensajes de RabbitMQ y Kafka, cuyas colas y tópicos se vuelven a crear al arrancar el backend.

---

## 9. Solución de problemas

Primero identifica qué está fallando:

```powershell
docker compose ps -a
docker compose logs --tail 50 NOMBRE_DEL_SERVICIO
```

### Docker no está abierto

**Mensaje:** `failed to connect to the docker API` o `error during connect`.

Abre Docker Desktop, espera a que diga **Engine running** y repite el comando. Si se queda iniciando, ciérralo por completo desde el ícono junto al reloj y vuelve a abrirlo.

### Un puerto está ocupado

**Mensaje:** `port is already allocated`, `Bind for 0.0.0.0:8080 failed` o `Port 8080 was already in use`.

**1.** Lo más común es un contenedor anterior. Míralo con `docker ps` y apágalo con `docker compose down`. Si pertenece a otro proyecto, usa `docker stop NOMBRE`.

**2.** Si no es un contenedor, averigua qué programa es:

```powershell
Get-Process -Id (Get-NetTCPConnection -LocalPort 8080 -State Listen).OwningProcess
```

Suele ser un backend que quedó abierto en otra terminal o en el editor (aparece como `java`). Ciérralo desde ahí o, si estás seguro de que puedes terminarlo:

```powershell
Stop-Process -Id NUMERO_DEL_PROCESO
```

No termines procesos llamados `com.docker.backend` o `wslrelay`: son de Docker. En ese caso vuelve al punto 1.

**3.** Si necesitas mantener ese programa abierto, cambia el puerto del backend (opción A). En la ventana del backend:

```powershell
$env:SERVER_PORT="8081"
.\mvnw.cmd spring-boot:run
```

Y en la ventana del frontend, para que sepa dónde buscarlo:

```powershell
$env:VITE_API_URL="http://localhost:8081/api"
npm run dev
```

### RabbitMQ no se comunica

**Mensaje en el backend:** `Connection refused`, `AmqpConnectException` o `ACCESS_REFUSED`.

1. Ejecuta `docker compose ps -a`. Los dos nodos deben decir **healthy**.
2. Si están iniciando, espera. `rabbitmq2` parte recién cuando `rabbitmq1` está listo.
3. Si alguno dice `Exited` o `unhealthy`, recréalos:

   ```powershell
   docker compose up -d --force-recreate rabbitmq1 rabbitmq2
   ```

4. Comprueba que ambos nodos se ven entre sí:

   ```powershell
   docker compose exec rabbitmq1 rabbitmqctl cluster_status
   ```

5. Si el error es `ACCESS_REFUSED`, el usuario o la clave no coinciden. Si cambiaste `RABBITMQ_USERNAME` o `RABBITMQ_PASSWORD`, usa los mismos valores en el backend y recrea los contenedores.

El backend se reconecta solo cuando RabbitMQ vuelve; normalmente no hace falta reiniciarlo.

### RabbitMQ termina con `Exited (127)` o `not a directory`

Pasa al mover, renombrar o borrar la carpeta del proyecto: los contenedores siguen buscando `rabbitmq.conf` en la ruta antigua. Desde la carpeta actual:

```powershell
docker compose down
docker compose up -d rabbitmq1 rabbitmq2 zookeeper kafka1 kafka2 kafka3 kafka-ui
```

En la opción B, el segundo comando es `docker compose up -d --build`.

Comprueba también que `rabbitmq.conf` sea un archivo y no una carpeta. Si es una carpeta, bórrala y recupera el archivo con `git restore rabbitmq.conf`.

### El nombre del contenedor ya existe

**Mensaje:** `The container name "/quehaypahacer_..." is already in use`.

Quedó un contenedor de otra copia del proyecto. Elimina el que indique el mensaje:

```powershell
docker rm -f quehaypahacer_rabbitmq1
```

### El backend no conecta con MySQL

| Mensaje | Causa y solución |
|---|---|
| `Access denied for user` | Usuario o clave incorrectos. Revisa [dónde va la clave de MySQL](#dónde-va-la-clave-de-mysql) |
| `Communications link failure` | MySQL está apagado. En la opción B, revisa que `DB_URL` use `host.docker.internal` y no `localhost` |
| `'url' attribute is not specified` | Falta el archivo `.env` o no tiene `DB_URL` (opción B) |
| `Host ... is not allowed to connect` | Tu MySQL no acepta conexiones desde Docker. Usa la opción A o MySQL en Docker |

Si cambiaste el `.env`, aplica los cambios con `docker compose up -d backend`.

### El frontend en Docker se reinicia sin parar

**Mensaje:** `cannot load certificate "/etc/nginx/certs/fullchain.pem"`.

Faltan los certificados. Haz el [paso 6.2](#62-crear-los-certificados-locales) y luego ejecuta `docker compose restart frontend`.

### La página abre, pero no carga datos o no deja iniciar sesión

- **Mira la dirección.** Si el puerto 5173 estaba ocupado, Vite abre en 5174 y el backend rechaza las peticiones (error de CORS). Cierra la otra ventana y vuelve a ejecutar `npm run dev`.
- **Comprueba el backend** en http://localhost:8080/api/public/health.
- **`AADSTS50011`:** la dirección que usas no está registrada en Azure. Entra por `http://localhost:5173` (opción A) o `http://localhost` (opción B), no por `127.0.0.1`.
- **`AADSTS50020` o `AADSTS50105`:** tu cuenta no está autorizada. Pide acceso al equipo.

### El backend se cierra con `Unable to resolve the Configuration`

No pudo comunicarse con Microsoft. Revisa tu conexión, VPN o firewall y vuelve a iniciarlo.

### Kafka se cae o el computador queda muy lento

El proyecto levanta tres brokers y consume bastante memoria. Cierra programas que no uses, apaga contenedores de otros proyectos y vuelve a levantarlo. Si Kafka falla, la aplicación sigue funcionando, pero el ranking de ingredientes no se actualiza en vivo.

### `java` no se reconoce o la versión no es compatible

**Mensaje:** `JAVA_HOME is not defined correctly` o `release version 25 not supported`.

Instala el JDK 25, cierra todas las ventanas de PowerShell, abre una nueva y comprueba con `java -version`.

---

## 10. Comandos de Docker Compose

Ejecútalos siempre desde la carpeta donde está `docker-compose.yml`.

| Quiero | Comando |
|---|---|
| Levantar todo | `docker compose up -d` |
| Levantar todo tras cambiar código | `docker compose up -d --build` |
| Reconstruir solo el backend | `docker compose up -d --build backend` |
| Ver el estado | `docker compose ps -a` |
| Ver los logs de un servicio en vivo | `docker compose logs -f backend` |
| Reiniciar un servicio | `docker compose restart rabbitmq1` |
| Pausar sin eliminar contenedores | `docker compose stop` |
| Volver a encender lo pausado | `docker compose start` |
| Apagar y eliminar contenedores | `docker compose down` |

**Servicios disponibles:** `rabbitmq1`, `rabbitmq2`, `zookeeper`, `kafka1`, `kafka2`, `kafka3`, `kafka-ui`, `backend` y `frontend`.

---

## 11. Referencia técnica

Esta parte no es necesaria para ejecutar el proyecto.

<details>
<summary><strong>Variables de entorno</strong></summary>

<br>

| Variable | Valor por defecto | Uso |
|---|---|---|
| `DB_URL` | MySQL en `localhost:3306` (solo opción A) | Dirección de la base de datos |
| `DB_USERNAME` | `root` (solo opción A) | Usuario de MySQL |
| `DB_PASSWORD` | Debes definirla | Clave de MySQL |
| `SERVER_PORT` | `8080` | Puerto del backend (opción A) |
| `RABBITMQ_USERNAME` | `quehaypahacer` | Usuario de RabbitMQ |
| `RABBITMQ_PASSWORD` | `quehaypahacer` | Clave de RabbitMQ |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092,localhost:9093,localhost:9094` | Brokers de Kafka (opción A) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` en A, `*` en B | Orígenes que pueden llamar a la API |
| `VITE_API_URL` | `http://localhost:8080/api` | Dirección de la API para el frontend |
| `VITE_REDIRECT_URI` | Dirección actual en A, `http://localhost` en B | Retorno tras iniciar sesión |
| `AZURE_TENANT_ID` y `AZURE_CLIENT_ID` | Los del proyecto | Inicio de sesión con Microsoft |

En la opción B, las variables `VITE_` quedan fijas al construir: si las cambias, ejecuta `docker compose up -d --build frontend`.

</details>

<details>
<summary><strong>RabbitMQ: colas y flujo de mensajes</strong></summary>

<br>

```text
recetas.exchange (topic)
   ├── recetas.ticket.generar      →  recetas.tickets.queue
   ├── recetas.despensa.notificar  →  recetas.notificaciones.queue
   └── recetas.favorito.marcar     →  recetas.favoritos.queue

recetas.dlx.exchange (direct)
   ├── recetas.ticket.dlq          →  recetas.tickets.dlq
   ├── recetas.despensa.dlq        →  recetas.notificaciones.dlq
   └── recetas.favorito.dlq        →  recetas.favoritos.dlq
```

1. **Publicar:** el backend envía el evento después de guardar en la base de datos. Si RabbitMQ está caído, registra el error y la petición del usuario responde normal.
2. **Consumir:** cada consumidor confirma manualmente (ACK). Un mensaje inválido se rechaza sin reencolarse.
3. **Mensajes fallidos:** los rechazados llegan a una cola DLQ, donde `DeadLetterQueueConsumer` los registra en el log y los retira. Para verlos en el panel, desactiva ese consumidor con `app.rabbitmq.dlq-auditor-enabled=false`.

Los nombres se definen en `application.yml` (`app.rabbitmq.*`) y los recursos se crean solos al arrancar.

</details>

<details>
<summary><strong>Kafka: tópicos y analítica</strong></summary>

<br>

| Tópico | Cuándo recibe eventos | Particiones | Retención |
|---|---|---|---|
| `analitica.despensa.ingredientes` | Al modificar la despensa | 3 | 7 días |
| `analitica.cocina.ingredientes` | Al registrar una receta cocinada | 2 | 30 días |

Cada tópico tiene 3 réplicas y una versión `.DLT` para los mensajes que fallan. Los leen dos grupos independientes:

- `quehaypahacer-analitica-group`: calcula los rankings.
- `quehaypahacer-auditoria-group`: registra los eventos en el log.

</details>

<details>
<summary><strong>API: rutas principales</strong></summary>

<br>

| Ruta base | Qué hace | Acceso |
|---|---|---|
| `GET /api/public/health` | Estado del backend | Público |
| `GET /api/ingredientes` | Catálogo de ingredientes | Público |
| `GET /api/analitica/...` | Rankings y resumen | Público |
| `/api/recetas` | Recetas sugeridas y propias | Con sesión |
| `/api/despensa` | Despensa del usuario | Con sesión |
| `/api/favoritos` | Recetas favoritas | Con sesión |
| `/api/historial` | Recetas cocinadas | Con sesión |
| `/api/admin/rabbitmq` | Administrar colas, exchanges y bindings | Rol `Admin` |
| `/api/admin/kafka` | Administrar tópicos y ver consumer groups | Rol `Admin` |

</details>

<details>
<summary><strong>Probar la API con Postman</strong></summary>

<br>

1. Importa `Q-Hay-Pa-Hacer-Postman-Collection.json`.
2. Inicia sesión en la aplicación y presiona `F12`. En la pestaña **Red** (Network), abre una petición a `/api/` que requiera sesión, por ejemplo `/api/me`.
3. Copia el valor de la cabecera `Authorization`, sin la palabra `Bearer`.
4. En Postman, guárdalo en una variable llamada `token`.

El token caduca: si recibes un error 401, repite los pasos. Un 403 significa que tu usuario no tiene el rol `Admin`. No compartas el token.

| Qué probar | Petición | Qué buscar en los logs |
|---|---|---|
| Ticket de cocina | `POST /api/historial/{recetaId}` | `[PUBLISHER]` y `[ACK]` |
| Aviso de despensa | `POST /api/despensa` | `[PUBLISHER]` y `[ACK]` |
| Ticket con error | `POST /api/admin/rabbitmq/test/ticket-invalido` | `[NACK → DLQ]` y `[DLQ AUDIT]` |
| Evento de Kafka con error | `POST /api/admin/kafka/test/evento-invalido` | `[KAFKA ERROR]` |

</details>

<details>
<summary><strong>Ejecutar los tests del backend</strong></summary>

<br>

```powershell
cd backend
.\mvnw.cmd test "-Dtest=Rabbit*,*Kafka*,IngredienteAnalitica*,*ConsumerTest,*PublisherTest"
```

Para ejecutarlos todos usa `.\mvnw.cmd test`, con MySQL encendido y las variables `DB_USERNAME` y `DB_PASSWORD` definidas.

</details>

---

## 12. Autores

Estudiantes de Ingeniería en Informática, mención Desarrollo de Software, Duoc UC:

- Benjamín Aravena
- Francisca Guerrero
- Francisca López
- Nicolás Pérez
