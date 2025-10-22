# Tarefa de Teste - Tglab NBA App

Este é o projeto Android nativo desenvolvido em Kotlin e Jetpack Compose como parte do processo seletivo da Tglab.

O aplicativo consome a API `balldontlie.io` para listar times e jogadores da NBA, permitindo ordenação, busca e visualização de detalhes.

## Funcionalidades Implementadas

* **Arquitetura:** MVVM
* **UI:** 100% Jetpack Compose
* **Aba Times:** Lista todos os times com opção de ordenação (Nome, Cidade, Conferência).
* **Aba Jogadores:** Busca de jogadores com *debounce* (atraso de 1200ms) para otimizar chamadas de API.
* **Detalhes do Time:** Exibe jogos recentes com *Paginação (Endless Scroll)*.
* **Tratamento de Erros:** O app trata erros de rede e códigos HTTP 429 (Rate Limiting).
* **Testes:** Testes de unidade para os ViewModels usando MockK e Coroutines.

---

## ⚠️ Como Compilar e Executar o Projeto

Para que o aplicativo funcione, a API requer uma chave de autenticação. O projeto está configurado para ler esta chave de forma segura, e ela **não** está incluída no repositório.

Siga estes 2 passos para executar:

**1. Crie o arquivo `local.properties`**
Na pasta raiz do projeto, crie um arquivo chamado `local.properties`.

**2. Adicione sua Chave de API**
Dentro do arquivo `local.properties`, adicione a seguinte linha (substituindo `SUA_CHAVE_AQUI` pela sua chave da API `balldontlie.io`):

```properties
API_KEY="SUA_CHAVE_AQUI"