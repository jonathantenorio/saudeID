# SaúdeID - Sistema de Carteirinha Digital de Saúde

## 📋 Descrição

**SaúdeID** é um MVP de sistema de carteirinha digital de saúde que substitui as carteirinhas físicas do SUS e planos de saúde. O sistema permite que pacientes se identifiquem em hospitais e consultórios usando apenas o celular através de um QR Code único.

## 🏗️ Arquitetura

O projeto está dividido em duas partes principais:

### Backend (Spring Boot + Kotlin)
- **Framework**: Spring Boot 3.2.0
- **Linguagem**: Kotlin
- **Banco de Dados**: H2 (em memória para MVP) ou PostgreSQL
- **Autenticação**: JWT (JSON Web Token)
- **Porta padrão**: 8080

### Frontend (Android App)
- **Linguagem**: Kotlin
- **Arquitetura**: MVVM
- **Biblioteca HTTP**: Retrofit
- **QR Code**: ZXing

## 🚀 Como Executar

### Pré-requisitos

**Backend:**
- Java 17 ou superior
- Maven 3.6+

**Android:**
- Android Studio Hedgehog (2023.1.1) ou superior
- Android SDK 24+ (Android 7.0)
- Emulador Android ou dispositivo físico

### 1️⃣ Executando o Backend

#### Passo 1: Navegue até a pasta do backend
```powershell
cd backend
```

#### Passo 2: Compile e execute o projeto
```powershell
.\mvnw clean install
.\mvnw spring-boot:run
```

Ou, se preferir usar o Maven instalado globalmente:
```powershell
mvn clean install
mvn spring-boot:run
```

#### Passo 3: Verifique se o backend está rodando
O backend estará disponível em: `http://localhost:8080`

Para testar, acesse: `http://localhost:8080/h2-console`
- **JDBC URL**: `jdbc:h2:mem:saudeid`
- **Username**: `sa`
- **Password**: (deixe em branco)

### 2️⃣ Executando o App Android

#### Passo 1: Abra o projeto no Android Studio
1. Abra o Android Studio
2. Clique em "Open" e navegue até a pasta `android/`
3. Aguarde o Gradle Sync completar

#### Passo 2: Configure a URL da API
O app já está configurado para usar `http://10.0.2.2:8080` que é o IP do localhost do emulador Android.

Se estiver usando um dispositivo físico, edite o arquivo:
`android/app/build.gradle.kts`

E altere a linha:
```kotlin
buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8080\"")
```

Para o IP da sua máquina na rede local, por exemplo:
```kotlin
buildConfigField("String", "API_BASE_URL", "\"http://192.168.1.100:8080\"")
```

#### Passo 3: Execute o app
1. Conecte um dispositivo Android ou inicie o emulador
2. Clique em "Run" (▶️) no Android Studio
3. Aguarde a instalação e abertura do app

## 🧪 Testando o Fluxo Completo

### Cenário 1: Cadastro e Visualização da Carteirinha

1. **Abra o app** e você verá a tela de Login
2. **Clique em "Não tem conta? Cadastre-se"**
3. **Preencha o formulário de cadastro**:
   - Nome Completo: `João da Silva`
   - CPF: `12345678901` (apenas números)
   - Data de Nascimento: `1990-05-15` (formato yyyy-MM-dd)
   - Email: `joao@example.com`
   - Senha: `senha123`
   - Operadora: `Unimed`
   - Número do Plano: `123456789`
4. **Clique em "Cadastrar"**
5. Você será **automaticamente logado** e verá sua **carteirinha digital** com:
   - Seus dados pessoais
   - Dados do plano
   - **QR Code** único

### Cenário 2: Login com Usuário Existente

1. Na tela de login, digite:
   - Email: `joao@example.com`
   - Senha: `senha123`
2. Clique em "Entrar"
3. Você verá sua carteirinha digital

### Cenário 3: Validação Hospitalar

1. Na tela da carteirinha, **copie o código** que aparece abaixo do QR Code
   - Exemplo: `a1b2c3d4e5f6g7h8`
2. **Clique no botão "Verificar"** no canto superior direito
3. Você será levado para a **tela de verificação hospitalar**
4. **Cole o código** no campo de texto
5. **Clique em "Verificar"**
6. Você verá:
   - ✓ **PACIENTE VERIFICADO** (se o plano estiver ativo)
   - Todos os dados do paciente
   - Status do plano
   - Mensagem indicando se o paciente pode ser atendido

## 📡 Endpoints da API

### Autenticação

#### POST /auth/register
Registra um novo paciente.

**Body:**
```json
{
  "nomeCompleto": "João da Silva",
  "cpf": "12345678901",
  "dataNascimento": "1990-05-15",
  "email": "joao@example.com",
  "password": "senha123",
  "operadora": "Unimed",
  "numeroPlano": "123456789"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "patientId": "uuid",
  "email": "joao@example.com",
  "nomeCompleto": "João da Silva"
}
```

#### POST /auth/login
Autentica um paciente.

**Body:**
```json
{
  "email": "joao@example.com",
  "password": "senha123"
}
```

**Response:** (mesmo formato do registro)

### Paciente (requer autenticação)

#### GET /me
Retorna dados do paciente autenticado.

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "id": "uuid",
  "nomeCompleto": "João da Silva",
  "cpf": "12345678901",
  "dataNascimento": "1990-05-15",
  "email": "joao@example.com",
  "operadora": "Unimed",
  "numeroPlano": "123456789",
  "status": "ATIVO",
  "saudeIdCode": "a1b2c3d4e5f6g7h8"
}
```

#### GET /card
Retorna dados da carteirinha digital.

**Headers:**
```
Authorization: Bearer <token>
```

**Response:**
```json
{
  "nomeCompleto": "João da Silva",
  "operadora": "Unimed",
  "numeroPlano": "123456789",
  "status": "ATIVO",
  "saudeIdCode": "a1b2c3d4e5f6g7h8",
  "cpf": "12345678901",
  "dataNascimento": "1990-05-15"
}
```

### Verificação (público)

#### GET /verify/{saudeIdCode}
Verifica um paciente pelo código (endpoint público para uso hospitalar).

**Response:**
```json
{
  "nomeCompleto": "João da Silva",
  "operadora": "Unimed",
  "numeroPlano": "123456789",
  "status": "ATIVO",
  "cpf": "12345678901",
  "dataNascimento": "1990-05-15",
  "valid": true,
  "message": "Plano ativo. Paciente pode ser atendido."
}
```

## 🗂️ Estrutura do Projeto

```
saudeID/
├── backend/                          # Backend Spring Boot
│   ├── src/
│   │   ├── main/
│   │   │   ├── kotlin/com/saudeid/
│   │   │   │   ├── config/          # Configurações (Security)
│   │   │   │   ├── controller/      # Controllers REST
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── model/           # Entidades JPA
│   │   │   │   ├── repository/      # Repositories
│   │   │   │   ├── security/        # JWT e Filtros
│   │   │   │   └── service/         # Lógica de negócio
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   └── .env.example
│
└── android/                          # App Android
    └── app/
        └── src/
            └── main/
                ├── java/com/saudeid/app/
                │   ├── data/
                │   │   ├── local/    # PreferencesManager
                │   │   ├── model/    # Modelos de dados
                │   │   └── remote/   # API e Retrofit
                │   ├── ui/           # Activities
                │   └── utils/        # QRCodeGenerator
                ├── res/
                │   ├── layout/       # Layouts XML
                │   └── values/       # Cores, strings, temas
                └── AndroidManifest.xml
```

## 🔑 Regras de Negócio

### Status do Plano
- **ATIVO**: Paciente pode ser atendido normalmente
- **SUSPENSO**: Verificar com a operadora antes do atendimento
- **CANCELADO**: Paciente não pode ser atendido

### Segurança
- Senhas são criptografadas com BCrypt
- Token JWT com validade de 24 horas
- `saudeIdCode` é gerado automaticamente e é imutável
- Endpoint de verificação é público (para hospitais)

### Validações
- CPF deve ter 11 dígitos
- Email deve ser único
- CPF deve ser único
- Data de nascimento no formato `yyyy-MM-dd`

## 🛠️ Tecnologias Utilizadas

### Backend
- Spring Boot 3.2.0
- Kotlin 1.9.20
- Spring Data JPA
- Spring Security
- JWT (JJWT 0.12.3)
- H2 Database / PostgreSQL
- Maven

### Android
- Kotlin
- Retrofit 2.9.0
- Coroutines
- ZXing (QR Code)
- Material Design Components
- Encrypted SharedPreferences

## 📝 Próximos Passos (Pós-MVP)

- [ ] Migrar para PostgreSQL em produção
- [ ] Implementar refresh token
- [ ] Scanner de QR Code com câmera
- [ ] Biometria para login
- [ ] Push notifications
- [ ] Histórico de consultas
- [ ] Múltiplos planos por paciente
- [ ] Portal web para hospitais

## 📄 Licença

Este é um projeto MVP para demonstração.

## 👨‍💻 Desenvolvido com

❤️ e ☕ por um desenvolvedor fullstack sênior focado em simplicidade e código limpo.
