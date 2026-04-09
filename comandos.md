
curl -L https://start.spring.io/starter.zip \
  -d type=gradle-project-kotlin \
  -d language=java \
  -d baseDir=gtvarejo-credit-backend \
  -d groupId=tech.giro.gtvarejo \
  -d artifactId=gtvarejo-credit-backend \
  -d packageName=tech.giro.gtvarejo \
  -d javaVersion=21 \
  -d dependencies=web,webflux \
  -o gtvarejo-credit.zip


npm create vite@latest gtvarejo-credit-frontend -- --template react-ts