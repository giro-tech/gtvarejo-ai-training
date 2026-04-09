Crie uma landing page com simulador de crédito pessoal integrado para a empresa "GT Varejo", usando React + TypeScript em um projeto Vite já inicializado.

## Visão geral

A página é uma landing page institucional com um simulador de crédito embutido. Ao clicar em qualquer botão "Simular", o conteúdo da landing page é substituído pelo formulário do simulador (mesma página, sem rotas). O simulador chama uma API REST para obter os resultados.

O simulador oferece **dois modos**, com **dois endpoints** distintos:
- **Simulação por valor total** do empréstimo: o usuário informa quanto quer financiar e em quantas parcelas; a API retorna a parcela e o cronograma.
- **Simulação por valor da parcela**: o usuário informa quanto pode pagar por mês e em quantas parcelas; a API resolve o valor do empréstimo (principal) e retorna a simulação completa (incluindo o principal obtido quando o contrato expuser esse dado).

## Estrutura da landing page

A página tem as seguintes seções, de cima para baixo:

### 1. Navbar fixa no topo
- Fundo branco com blur (glassmorphism), borda inferior sutil cinza
- Logo à esquerda: ícone quadrado com bordas arredondadas (fundo lavanda #eef2ff) + texto "GT Varejo" em bold
- Botão "Simular Agora" à direita: fundo azul índigo (#3730a3), texto branco, border-radius 50px (pill shape)

### 2. Hero section
- Fundo com gradiente vertical suave: branco → lavanda (#eef2ff) → verde clarissimo (#e8f5e9) → branco
- Badge pill centralizado no topo: fundo branco, borda cinza fina, bolinha azul índigo + texto "Crédito Pessoal para Varejistas"
- Título grande (clamp 36px-58px), font-weight 900, cor escura (#1a1a2e):
  "Seu negócio vale mais com a" + quebra de linha + "GT Varejo" com gradiente verde (#10b981 → #059669) usando background-clip text
- Subtítulo em cinza (#777), max-width 520px:
  "Simule seu crédito em segundos. Sem burocracia, 100% digital e com as melhores taxas do mercado."
- Dois botões lado a lado, centralizados:
  - "Simular Agora →": gradiente (#3730a3 → #6366f1), texto branco, pill shape, box-shadow roxo
  - "Conhecer mais": borda cinza, fundo branco, texto escuro, pill shape
- Abaixo dos botões, row de 3 badges com ícone de check verde (SVG circle + checkmark):
  "Aprovação rápida" | "Análise de crédito ágil" | "Sem taxas ocultas"

### 3. Seção de vantagens
- Fundo branco, max-width 1000px, centralizado
- Título "Vantagens" (32px, bold) + subtítulo "Por que escolher a GT Varejo?"
- 3 cards lado a lado (flex-wrap para mobile):
  - Card 1: ícone relógio em fundo lavanda, título "Dinheiro rápido", descrição sobre processo ágil
  - Card 2: ícone cartão em fundo verde claro, título "Taxas justas", descrição sobre economia
  - Card 3: ícone check/escudo em fundo lavanda, título "100% seguro", descrição sobre segurança
- Cards: fundo branco, border-radius 16px, borda cinza sutil, padding 32px
- Hover: elevação (translateY -4px), sombra roxa suave, borda lilás

### 4. Seção FAQ
- Fundo cinza claro (#f8f9fc)
- Título "Dúvidas frequentes" + subtítulo
- 4 perguntas em accordion (HTML details/summary):
  - "O que é crédito pessoal?"
  - "Quem pode contratar?"
  - "Qual a taxa de juros?"
  - "Quanto tempo leva a aprovação?"
- Cada item: fundo branco, border-radius 12px, borda cinza, chevron SVG à direita

### 5. Banner CTA final
- Fundo com gradiente: #3730a3 → #6366f1 → #818cf8
- Efeito decorativo: radial-gradient branco sutil no canto esquerdo
- Título branco bold: "Pronto para realizar seus planos?"
- Subtítulo branco semi-transparente
- Botão: fundo branco, texto índigo, pill shape, box-shadow

### 6. Footer
- Fundo escuro (#1a1a2e)
- Logo + descrição da empresa à esquerda
- Duas colunas de links: "Produto" (Como funciona, Taxas, Segurança) e "Ajuda" (Central de ajuda, Fale conosco, Política de privacidade)
- Copyright no rodapé com borda top sutil

## Simulador de crédito

Quando o usuário clica em qualquer CTA "Simular", a landing page inteira é substituída pelo simulador. O simulador aparece em um card branco centralizado (max-width 520px) sobre fundo lavanda claro com gradiente.

### Seleção de modo

- Abaixo do badge (ou logo abaixo do título do card), **segmented control** ou **duas abas** em pill: **"Por valor do empréstimo"** | **"Por parcela mensal"**
- Estilo: opção ativa com fundo índigo (#3730a3) e texto branco; inativa com fundo branco e borda cinza
- Ao trocar de modo, limpar erro de API e manter **parcelas** selecionadas quando fizer sentido; resetar o campo específico do modo (valor financiado vs valor da parcela)

### Estado 1 — Formulário

- Titulo centralizado acima do card: "Simulação de crédito pessoal"
- **Modo "Por valor do empréstimo":**
  - Label "Quanto você precisa?" em cinza
  - Valor grande formatado (40px, bold, cor escura) com "R$" pequeno à esquerda
  - Range slider de R$ 500 a R$ 50.000, step R$ 500, accent-color índigo
  - Labels "R$ 500" e "R$ 50.000" nas extremidades
  - O valor atualiza em tempo real ao arrastar
- **Modo "Por parcela mensal":**
  - Label "Quanto você pode pagar por mês?" (ou equivalente claro)
  - Mesmo padrão visual do valor grande + slider (definir faixa mínima/máxima coerente com o produto, ex.: R$ 50 a R$ 5.000, step R$ 10 ou R$ 50)
  - Alternativa aceitável: input monetário com máscara se o slider ficar ruim para parcelas baixas
- **Parcelas (comum aos dois modos):**
  - Label "Em quantas parcelas?"
  - Row de pill buttons: 6x, 12x, 18x, 24x, 36x + botão "Outro"
  - Pill selecionada: fundo índigo (#3730a3), texto branco, box-shadow roxo
  - Pills não selecionadas: fundo branco, borda cinza, texto escuro
  - Ao clicar "Outro": o botão vira um input numérico (1-36) com fundo lavanda e borda índigo
- **Botão "Simular agora →":**
  - Full-width, pill shape (border-radius 50px)
  - Gradiente: #3730a3 → #6366f1
  - Texto branco, bold, box-shadow roxo
  - Disabled se os dados do modo ativo forem inválidos
  - Loading state: texto muda para "Simulando...", opacity reduzida
  - Dispara **fetch no endpoint do modo ativo** (valor total vs parcela)

### Estado 2 — Resultado

Ao receber resposta da API, o formulário é substituído (com animação fade-in + slide-up). O layout permanece o mesmo nos dois modos; no modo **por parcela**, se a resposta trouxer o **principal financiado** (ou equivalente), exibir em destaque nas métricas ou acima do card da parcela (rótulo claro, ex.: "Valor liberado estimado").

- **Card destaque da parcela:**
  - Fundo gradiente (#3730a3 → #6366f1 → #818cf8), border-radius 16px
  - Label "Parcela mensal" em branco semi-transparente
  - Valor da parcela em 46px, white, font-weight 800
  - Texto "Nx de R$ X,XX" abaixo em branco semi-transparente
- **Grid 2x2 de métricas:**
  - 4 cards com fundo cinza claro (#f8f9fc), borda lavanda, border-radius 12px
  - Cada card: label uppercase 11px em cinza + valor 20px bold escuro
  - Métricas: Taxa mensal, Taxa anual, CET, Total pago
- **Cronograma de parcelas:**
  - Dentro de um details/summary: "Ver cronograma de parcelas"
  - Tabela com colunas: #, Parcela, Amortização, Juros, Saldo devedor
  - Max-height 240px com scroll, header sticky
  - Fundo branco, bordas sutis, tipografia compacta (12px)
- **Botão "Nova simulação":**
  - Full-width, pill shape, estilo outline (borda cinza, fundo branco)
  - Ao clicar, volta para o Estado 1 mantendo os valores anteriores

### Botão de voltar
- Ícone no canto superior esquerdo da tela do simulador
- Ao clicar, volta para a landing page

## API

Base: `http://localhost:8080`. Contrato completo (tipos, exemplos JSON, cURLs): ver `@docs/prompts/frontend/api-integration.md` (gerado pelo backend).

## Requisitos técnicos

- fetch API (sem axios nem bibliotecas HTTP)
- Formatação brasileira: R$ com vírgula decimal e ponto de milhar (usar Intl.NumberFormat)
- Percentuais formatados com 2 casas decimais + símbolo %
- Loading state no botão simular
- Se a API falhar: mensagem de erro inline (não alert) com botão "Tentar novamente"
- CSS inline nos componentes (sem CSS modules nem frameworks CSS)
- Fonte: Inter via Google Fonts (import no componente raiz)
- Todos os nomes de variáveis, componentes e funções em inglês
- Sem comentários no código
- TypeScript strict
- Encoding UTF-8 obrigatório: todos os arquivos devem usar caracteres UTF-8 diretamente (ex: `é`, `ã`, `ç`); nunca usar sequências de escape unicode (`\u00e9`, `\u00e3`, etc.) em strings JSX ou literais TypeScript

## Estrutura de arquivos

- src/App.tsx — componente raiz, carrega fonte, alterna entre landing e simulador
- src/components/LandingPage.tsx — toda a landing page (navbar, hero, vantagens, FAQ, banner, footer)
- src/components/Simulator.tsx — card do simulador com form e resultado
- src/components/SimulationForm.tsx — seletor de modo + formulário por valor do empréstimo ou por parcela + pills de parcelas + botão simular
- src/components/SimulationResult.tsx — card destaque + métricas + cronograma + botão nova simulação
- src/components/InstallmentTable.tsx — tabela do cronograma dentro do details/summary
- src/hooks/useSimulation.ts — estado do simulador (modo ativo) + chamada fetch ao endpoint correto + loading + error
- src/types.ts — tipos TypeScript para requests/responses dos **dois** fluxos e dados do cronograma
- src/utils/format.ts — funções de formatação: currency (R$), percent (%), number (sem decimais)

## Design system

| Token               | Valor                    |
|---------------------|--------------------------|
| Cor primária        | #3730a3 (índigo)         |
| Cor primária light  | #6366f1                  |
| Cor primária lighter| #818cf8                  |
| Cor accent          | #10b981 (verde)          |
| Fundo página        | #ffffff                  |
| Fundo secundário    | #f8f9fc                  |
| Fundo lavanda       | #eef2ff                  |
| Texto primário      | #1a1a2e                  |
| Texto secundário    | #666666                  |
| Texto terciário     | #999999                  |
| Texto muted         | #bbbbbb                  |
| Borda padrão        | #e5e7eb                  |
| Borda sutil         | #f0f0f0                  |
| Border radius botão | 50px (pill)              |
| Border radius card  | 16px                     |
| Border radius input | 10-12px                  |
| Sombra card hover   | 0 8px 30px rgba(55,48,163,0.08) |
| Sombra botão CTA    | 0 4px 24px rgba(55,48,163,0.3)  |
| Fonte               | Inter (Google Fonts)     |
| Max-width conteúdo  | 1000px                   |
| Max-width simulador | 520px                    |

## Responsividade
- Mobile-first: flex-wrap nos cards e botões
- Hero title com clamp() para escalar
- Cards de vantagens empilham em coluna no mobile
- Simulador ocupa largura total com padding lateral

Gere todos os arquivos completos, prontos para rodar com npm run dev.
  