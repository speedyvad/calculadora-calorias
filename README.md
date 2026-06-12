# 🥗 CalTracker — Calculadora de Calorias

Projeto acadêmico desenvolvido em **Clojure** para a disciplina de **Programação Funcional (T300)** na Universidade de Fortaleza. O sistema monitora consumo e gasto calórico por meio de um back-end REST e uma interface web responsiva, consultando a **API Ninjas** para obter valores nutricionais e de atividades físicas.

---

## 📁 Estrutura do Projeto

```
calorias/
├── src/calorias/
│   ├── handler.clj        # Rotas HTTP da API
│   ├── db.clj             # Estado em memória (atom)
│   ├── transacoes.clj     # Validações de transações
│   ├── external_api.clj   # Integração com API Ninjas
│   └── analise.clj        # Cálculo de TMB, IMC e dicas
├── frontend/
│   └── src/frontend/
│       └── core.clj       # Interface web com Hiccup
├── project.clj            # Dependências do back-end
└── README.md
```

---

## ✨ Funcionalidades

| Recurso | Descrição |
|---|---|
| **Dashboard** | Resumo calórico do dia com TMB, IMC e dicas personalizadas |
| **Cadastro de Perfil** | Nome, peso, altura, idade e sexo |
| **Registro de Alimentos** | Busca automática de calorias via API Ninjas |
| **Registro de Exercícios** | Gasto calórico calculado com base no peso do usuário |
| **Extrato** | Lista de transações com filtros por data e tipo |
| **Saldo Calórico** | Balanço entre consumo e gasto por período |
| **Análise Personalizada** | TMB, IMC, % da meta diária e dicas baseadas no perfil |
| **Autocomplete** | Sugestões de alimentos e exercícios nos formulários |
| **Página de Ajuda** | Guia passo a passo de todas as funcionalidades |

---

## 🏗️ Arquitetura

```
[Usuário no Browser :3001]
        ↓ HTTP (Hiccup/HTML)
[Front-end: Clojure + Hiccup :3001]
        ↓ HTTP + JSON
[Back-end: Clojure + Ring + Compojure :3000]
        ↓                    ↓
[API Ninjas /nutrition]  [API Ninjas /caloriesburned]
        ↓
[atom — dados em memória]
```

---

## 🔌 Endpoints da API

```
GET    /api/usuario                     # Consultar dados do usuário
POST   /api/usuario                     # Cadastrar/atualizar usuário
POST   /api/alimento                    # Registrar alimento consumido
POST   /api/exercicio                   # Registrar exercício realizado
GET    /api/extrato?inicio=&fim=&tipo=  # Listar transações com filtros
GET    /api/saldo?inicio=&fim=          # Calcular saldo calórico
GET    /api/dashboard                   # Dados completos do dashboard
```

---

## 📊 Modelo de Dados

```clojure
;; Usuário
{:nome "Vinicius"
 :peso 73.4
 :altura 177.0
 :idade 20.0
 :sexo "masculino"}

;; Alimento
{:tipo "alimento"
 :nome "chicken breast"
 :quantidade 150
 :data "2026-06-12"
 :calorias 165}

;; Exercício
{:tipo "exercicio"
 :nome "running"
 :duracao 30
 :data "2026-06-12"
 :calorias -126}
```

---

## 🧮 Cálculos Implementados

### Saldo Calórico
```
Saldo = Σ calorias dos alimentos − Σ calorias dos exercícios
```

### TMB — Taxa Metabólica Basal (Harris-Benedict)
```
Homem:  TMB = 88.36 + (13.4 × peso) + (4.8 × altura) − (5.7 × idade)
Mulher: TMB = 447.6 + (9.2 × peso)  + (3.1 × altura) − (4.3 × idade)
```

### IMC — Índice de Massa Corporal
```
IMC = peso / (altura_em_metros²)
```

| IMC | Classificação |
|---|---|
| < 18,5 | Abaixo do peso |
| 18,5 – 24,9 | Peso normal ✅ |
| 25 – 29,9 | Sobrepeso ⚠️ |
| ≥ 30 | Obesidade 🔴 |

---

## 🧠 Princípios Funcionais Aplicados

- **Sem loops imperativos** — sem `loop`, `while`, `for`, `doseq`, `dotimes`
- **Imutabilidade** — dados em `atom`; `swap!` e `reset!` criam novos valores
- **Funções puras** — `map`, `filter`, `reduce` para transformações
- **Funções de ordem superior** — `filter` para gerar dicas, `map` para transformar transações
- **Composição** — middlewares encadeados com `->`
- **Separação de responsabilidades** — cada namespace tem uma responsabilidade única

---

## 🛠️ Tecnologias

| Componente | Tecnologia |
|---|---|
| Linguagem | Clojure 1.11.1 |
| Back-end | Ring + Compojure |
| Front-end | Hiccup |
| HTTP Client | clj-http |
| JSON | Cheshire |
| API Externa | API Ninjas |
| Servidor | Jetty |

---

## 📋 Pré-requisitos

| Software | Versão | Como verificar |
|---|---|---|
| Java JDK | 11+ | `java -version` |
| Leiningen | 2.0+ | `lein version` |
| Conta API Ninjas | — | [api-ninjas.com](https://api-ninjas.com) |

---

## 🚀 Como Rodar

### 1. Clone o repositório

```bash
git clone https://github.com/seu-usuario/calculadora-calorias.git
cd calculadora-calorias/calorias
```

### 2. Configure a chave da API Ninjas

No PowerShell (Windows):
```powershell
$env:API_NINJAS_KEY = "sua_chave_aqui"
```

No Linux/Mac:
```bash
export API_NINJAS_KEY="sua_chave_aqui"
```

> Crie sua chave gratuita em [api-ninjas.com](https://api-ninjas.com)

### 3. Inicie o back-end

```bash
# Na pasta calorias/
lein ring server-headless
```

API disponível em `http://localhost:3000`

### 4. Inicie o front-end (novo terminal)

```bash
# Na pasta calorias/frontend/
cd frontend
lein run
```

Interface disponível em `http://localhost:3001`

---

## 🍎 Alimentos suportados (use em inglês)

`apple` `avocado` `banana` `beans` `beef` `bread` `broccoli` `carrot` `cheese` `chicken breast` `corn` `egg` `grape` `hamburger` `lettuce` `milk` `oatmeal` `orange` `pasta` `peanut butter` `pizza` `potato` `rice` `salmon` `shrimp` `strawberry` `tofu` `tomato` `tuna` `yogurt`

## 🏃 Exercícios suportados (use em inglês)

`basketball` `boxing` `cycling` `dancing` `golf` `hiking` `jumping rope` `rowing` `running` `soccer` `stairs` `swimming` `tennis` `volleyball` `walking` `weight lifting` `yoga`

> Outros termos em inglês também funcionam — a lista acima é apenas o autocomplete sugerido.

---

## ⚠️ Limitações Atuais

- Dados em memória — não persistem após reiniciar o servidor
- Um único usuário por instância
- Nomes de alimentos e exercícios devem estar em inglês
- Plano gratuito da API Ninjas tem limite de requisições mensais
- Sem autenticação de usuário

---

## 🔮 Possíveis Melhorias Futuras

### Back-end
- [ ] Persistência em banco de dados (SQLite ou PostgreSQL)
- [ ] Suporte a múltiplos usuários com autenticação
- [ ] Cache de respostas da API Ninjas para economizar requisições
- [ ] Endpoint para metas calóricas personalizadas
- [ ] Exportação de dados em CSV

### Front-end
- [ ] Gráficos de evolução calórica por semana/mês
- [ ] Modo escuro
- [ ] Notificações quando atingir a meta diária
- [ ] Lista de favoritos para alimentos e exercícios frequentes
- [ ] Tradução automática de nomes em português para inglês

### Funcionalidades
- [ ] Cálculo de macronutrientes (proteínas, carboidratos, gorduras)
- [ ] Sugestão de cardápio baseado na TMB
- [ ] Integração com mais APIs de nutrição
- [ ] Histórico de peso para acompanhar evolução

---

## 👥 Autores

Desenvolvido como projeto acadêmico para a disciplina de **Programação Funcional (T300)** — Universidade de Fortaleza, semestre 2026.1.

---

## 📄 Licença

Projeto acadêmico para fins educacionais.

```
Copyright © 2026 — Universidade de Fortaleza
Uso Acadêmico
```