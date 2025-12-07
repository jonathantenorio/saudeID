# Guia de Troubleshooting - SaúdeID

## 🔧 Problemas Comuns e Soluções

### Backend

#### Problema: Porta 8080 já está em uso
**Solução:**
```powershell
# Encontre o processo usando a porta 8080
netstat -ano | findstr :8080

# Mate o processo (substitua PID pelo número encontrado)
taskkill /PID <PID> /F

# Ou altere a porta no application.properties
# Adicione: server.port=8081
```

#### Problema: Erro ao iniciar o banco H2
**Solução:**
O H2 é em memória e reinicia a cada execução. Isso é normal para o MVP.
Para dados persistentes, configure PostgreSQL:

1. Instale PostgreSQL
2. Crie um banco: `CREATE DATABASE saudeid;`
3. Altere o `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/saudeid
spring.datasource.username=postgres
spring.datasource.password=sua_senha
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

#### Problema: JWT Secret não configurado
**Solução:**
O secret padrão já está configurado. Para produção, gere um novo:
```powershell
# Gere uma string aleatória de 256 bits
$bytes = New-Object byte[] 32
[Security.Cryptography.RNGCryptoServiceProvider]::Create().GetBytes($bytes)
[Convert]::ToBase64String($bytes)
```

Adicione ao arquivo `.env`:
```
JWT_SECRET=sua_chave_gerada_aqui
```

### Android

#### Problema: Erro de conexão "Failed to connect"
**Soluções possíveis:**

1. **Verifique se o backend está rodando:**
   ```powershell
   curl http://localhost:8080/verify/test
   ```

2. **Usando Emulador Android:**
   - Use `http://10.0.2.2:8080` (já configurado)
   - `10.0.2.2` é o IP do localhost no emulador

3. **Usando Dispositivo Físico:**
   - Conecte o dispositivo à mesma rede Wi-Fi do computador
   - Descubra o IP da sua máquina:
     ```powershell
     ipconfig
     ```
   - Procure por "Endereço IPv4" (ex: 192.168.1.100)
   - Altere em `build.gradle.kts`:
     ```kotlin
     buildConfigField("String", "API_BASE_URL", "\"http://192.168.1.100:8080\"")
     ```
   - Rebuild o projeto

4. **Verifique o Firewall:**
   ```powershell
   # Adicione regra para permitir porta 8080
   netsh advfirewall firewall add rule name="Spring Boot" dir=in action=allow protocol=TCP localport=8080
   ```

#### Problema: Build do Gradle falha
**Soluções:**

1. **Limpe o cache do Gradle:**
   ```powershell
   cd android
   .\gradlew clean
   ```

2. **Invalide caches no Android Studio:**
   - File → Invalidate Caches / Restart

3. **Atualize o Gradle Wrapper:**
   ```powershell
   .\gradlew wrapper --gradle-version 8.2
   ```

#### Problema: QR Code não aparece
**Causas possíveis:**
- Erro ao buscar dados da API
- Verifique os logs no Logcat do Android Studio
- Certifique-se de que o token JWT é válido

#### Problema: "Unable to resolve dependency"
**Solução:**
```powershell
# No terminal do Android Studio
.\gradlew --refresh-dependencies
```

### Problemas de Autenticação

#### Token expirado
- Tokens duram 24 horas
- Faça logout e login novamente
- Ou implemente refresh token (não incluído no MVP)

#### Erro 401 Unauthorized
**Causas:**
1. Token não está sendo enviado
2. Token expirou
3. Token inválido

**Solução:**
Limpe os dados do app:
- Android: Settings → Apps → SaúdeID → Storage → Clear Data

### Problemas de Validação

#### CPF já cadastrado
- CPFs devem ser únicos
- Use um CPF diferente ou delete o registro existente

#### Email já cadastrado
- Emails devem ser únicos
- Use um email diferente

#### Formato de data inválido
- Use sempre `yyyy-MM-dd` (ex: 2024-12-06)

## 🧪 Testando a API com curl

### Registrar paciente
```powershell
curl -X POST http://localhost:8080/auth/register `
  -H "Content-Type: application/json" `
  -d '{
    "nomeCompleto": "Maria Santos",
    "cpf": "98765432101",
    "dataNascimento": "1985-03-20",
    "email": "maria@example.com",
    "password": "senha123",
    "operadora": "SulAmerica",
    "numeroPlano": "987654321"
  }'
```

### Login
```powershell
curl -X POST http://localhost:8080/auth/login `
  -H "Content-Type: application/json" `
  -d '{
    "email": "maria@example.com",
    "password": "senha123"
  }'
```

### Buscar carteirinha (substitua TOKEN)
```powershell
curl -X GET http://localhost:8080/card `
  -H "Authorization: Bearer SEU_TOKEN_AQUI"
```

### Verificar código (público)
```powershell
curl -X GET http://localhost:8080/verify/a1b2c3d4e5f6g7h8
```

## 📊 Logs e Debug

### Backend
Os logs aparecem no console onde você executou `mvn spring-boot:run`

Para mais detalhes, adicione ao `application.properties`:
```properties
logging.level.com.saudeid=DEBUG
logging.level.org.springframework.web=DEBUG
```

### Android
Use o Logcat no Android Studio:
1. View → Tool Windows → Logcat
2. Filtre por "SaudeID" ou "Retrofit"

## 🆘 Ainda com problemas?

1. Verifique se todas as portas necessárias estão disponíveis
2. Confirme que as versões do Java (17+) e Kotlin (1.9+) estão corretas
3. Limpe e reconstrua ambos os projetos
4. Reinicie o Android Studio e o backend

### Comandos de Reset Completo

**Backend:**
```powershell
cd backend
.\mvnw clean
Remove-Item -Recurse -Force target
.\mvnw clean install
.\mvnw spring-boot:run
```

**Android:**
```powershell
cd android
.\gradlew clean
.\gradlew build
```

Depois abra no Android Studio e faça "Build → Rebuild Project"
