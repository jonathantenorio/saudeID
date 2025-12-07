# 🚀 Guia de Início Rápido - SaúdeID

## ⚡ Setup em 5 Minutos

### 1️⃣ Clone ou baixe o projeto
```powershell
cd C:\Users\Micro\Desktop\saudeID
```

### 2️⃣ Inicie o Backend

#### Opção A: Script Automático (Recomendado)
```powershell
cd backend
.\start-backend.ps1
```

#### Opção B: Manual
```powershell
cd backend
.\mvnw clean install
.\mvnw spring-boot:run
```

**Aguarde até ver:** `Started SaudeIdApplication in X.XXX seconds`

### 3️⃣ Teste a API (Opcional)
Em outro terminal:
```powershell
cd backend
.\test-api.ps1
```

### 4️⃣ Abra o Android Studio
1. Abra Android Studio
2. Open → `C:\Users\Micro\Desktop\saudeID\android`
3. Aguarde o Gradle Sync
4. Clique em Run ▶️

### 5️⃣ Teste no App
1. Tela de login abrirá
2. Clique em "Não tem conta? Cadastre-se"
3. Preencha:
   ```
   Nome: Seu Nome
   CPF: 12345678901
   Data: 1990-01-15
   Email: teste@example.com
   Senha: senha123
   Operadora: Unimed
   Número: 123456789
   ```
4. Cadastre-se
5. Veja sua carteirinha digital! 🎉

## ✅ Checklist Rápido

- [ ] Java 17+ instalado
- [ ] Maven funcionando
- [ ] Backend rodando na porta 8080
- [ ] Android Studio atualizado
- [ ] Emulador Android iniciado
- [ ] App instalado no emulador

## 🎯 URLs Importantes

| Serviço | URL |
|---------|-----|
| Backend API | http://localhost:8080 |
| H2 Console | http://localhost:8080/h2-console |
| Docs | [README.md](README.md) |

## 🐛 Problemas?

### Backend não inicia
```powershell
# Verifique se a porta 8080 está livre
netstat -ano | findstr :8080

# Se estiver ocupada, mate o processo
taskkill /PID <PID> /F
```

### Android não conecta
1. Verifique se o backend está rodando
2. Use `http://10.0.2.2:8080` no emulador
3. Use IP da sua máquina em dispositivo físico

### Mais ajuda
Veja [TROUBLESHOOTING.md](TROUBLESHOOTING.md)

## 📱 Fluxo de Teste Completo

### A. Registrar e Ver Carteirinha
1. Abra o app
2. "Não tem conta? Cadastre-se"
3. Preencha os dados
4. Cadastre
5. ✅ Carteirinha aparece com QR Code

### B. Fazer Login
1. Clique em "Sair"
2. Digite email e senha
3. "Entrar"
4. ✅ Carteirinha aparece

### C. Validar no Hospital
1. Na carteirinha, copie o código abaixo do QR
2. Clique em "Verificar" (topo direito)
3. Cole o código
4. Clique em "Verificar"
5. ✅ Dados do paciente aparecem

## 🎓 Próximos Passos

Depois de rodar o MVP:

1. **Explore a API**: Use o Postman ou curl para testar endpoints
2. **Veja o código**: Entenda a arquitetura
3. **Personalize**: Adicione novos campos ou funcionalidades
4. **Deploy**: Configure para produção

## 📚 Documentação Completa

- [README.md](README.md) - Documentação completa
- [TROUBLESHOOTING.md](TROUBLESHOOTING.md) - Solução de problemas

## 💡 Dicas

- O banco H2 é em memória - dados resetam ao reiniciar
- Token JWT dura 24 horas
- Para produção, use PostgreSQL
- Todos os endpoints estão documentados no README

---

**Pronto para começar?** Execute os passos acima e em 5 minutos você terá o SaúdeID rodando! 🚀
