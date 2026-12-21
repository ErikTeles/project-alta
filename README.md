# ALTA - Análise Logística de Treinamento e Aptidão

> **Treinamento certo, hora certa.**
> Google Agenda com WhatsApp para treinamentos industriais.

Projeto Integrador do curso Full Stack, desenvolvido no âmbito do **INTEGRA SENAI + Programa Autonomia e Renda Petrobras 2026** (Saga SENAI de Inovação).

## Sumário

- [Equipe](#equipe)
- [Resumo do projeto](#resumo-do-projeto)
- [Problemas identificados](#problemas-identificados)
- [Estudo de caso](#estudo-de-caso)
- [Solução proposta](#solução-proposta)
- [Visão geral](#visão-geral)
- [Quem já faz o que propomos?](#quem-já-faz-o-que-propomos)
- [Roadmap: plano em três fases](#roadmap-plano-em-três-fases)
- [Ideia adicional: controle de ASOs](#ideia-adicional-fiscalização-do-controle-de-treinamentos-e-asos)
- [Próximos passos](#próximos-passos)
- [Lean Canvas](#lean-canvas)
- [Fontes consultadas](#fontes-consultadas)

---

## Equipe

- Allan Santiago
- Ashley Silva
- Erik Santos
- João Alexandre

---

## Resumo do projeto

O projeto **ALTA** resolve um dos principais gargalos operacionais da indústria: os conflitos de agenda, as falhas de comunicação e os choques com os turnos de produção na gestão de treinamentos obrigatórios. Esses problemas costumam resultar em ausências, perda de prazos e riscos de multas ou interdições.

Nossa solução é uma **plataforma web de agendamento inteligente** que:

- centraliza os dados de capacitações;
- concilia automaticamente turnos de produção, colaboradores, instrutores e espaços em segundos;
- envia alertas automáticos via WhatsApp e e-mail, com reagendamento dinâmico.

---

## Problemas identificados

- O projeto ALTA foi desenvolvido para resolver um dos principais gargalos operacionais da indústria: os conflitos de agenda, as falhas de comunicação e os choques com os turnos de produção na gestão de treinamentos obrigatórios.
- Falta de controle do vencimento de certificações obrigatórias, o que ocasiona atrasos e processos de capacitação ociosos.

Na indústria, os treinamentos obrigatórios (como os das Normas Regulamentadoras, as NRs) disputam horário com a produção. Quando o treinamento bate com o turno, surgem ausências, certificados vencidos e risco de multas ou interdições. 

## Estudo de caso

[Falta de Treinamento no chão de fábrica](https://desenvolve.info/falta-de-treinamento-no-chao-de-fabrica/)

---

## Solução proposta

- Plataforma web de agendamento;
- Dados de treinamentos centralizados;
- Módulo de notificação;
- Reagendamento dinâmico.

### Diferenciais

- **Treinamento e turno na mesma tela:** a plataforma concilia turnos de produção, colaboradores, instrutores e espaços em segundos, evitando o choque de horários antes que ele aconteça.
- **WhatsApp como canal principal:** alertas personalizados por WhatsApp e e-mail chegam onde o colaborador já está, com reagendamento dinâmico quando há conflito.
- **Painel inteligente de vencimentos e dependências:** o gestor vê o que vence, quem depende de qual treinamento e o que precisa ser agendado primeiro.
- **Feita para a realidade brasileira:** voltada às NRs e ao dia a dia de RH e SST das indústrias, em modelo de assinatura com implantação e suporte.

---

## Visão geral

| Item | Descrição |
|------|-----------|
| **Problema** | Conflitos de agenda, falhas de comunicação, ausências e choque entre o horário dos treinamentos e os turnos de produção, gerando falta de acompanhamento e riscos legais. |
| **Solução** | Plataforma web de agendamento com dados centralizados, conciliação automática de turnos, instrutores e espaços, notificações via WhatsApp/e-mail e reagendamento dinâmico. |
| **Fase do projeto** | Estruturação e validação do modelo de negócios (Lean Canvas), em transição para o desenvolvimento do MVP. |
| **Público-alvo** | Organizações industriais (B2B): gestores de RH, SST e produção (compradores); colaboradores e instrutores (usuários finais). |
| **Benefícios** | Menos conflitos de agenda, certificados renovados no prazo, maior taxa de presença e economia de tempo operacional. |
| **Dados sobre o mercado** | Treinamentos obrigatórios exigem cumprimento periódico, mas a gestão ainda é feita por planilhas, WhatsApp avulso, e-mails ou sistemas pouco flexíveis, o que abre espaço para uma ferramenta ágil em modelo de assinatura (SaaS). |
| **Próximos passos** | Validar o fluxo com clientes e instrutores do ecossistema SENAI/indústria, desenvolver o MVP (web + API oficial do WhatsApp) e realizar testes piloto. |
| **Potencial de impacto** | Prevenção de multas, processos e interdições por certificações vencidas; mais segurança no chão de fábrica e produtividade sem paradas inesperadas. |

O mercado industrial brasileiro tem alta demanda por soluções de conformidade regulatória (como as NRs), e a maioria das empresas ainda depende de alternativas engessadas ou manuais, como planilhas, e-mails e mensagens avulsas.

---

## Quem já faz o que propomos?

Análise das plataformas existentes, das lacunas do mercado e do diferencial do projeto.

**Resposta rápida:** já existem plataformas que cobrem partes do problema: controle de vencimento de certificados, escala de turnos e, em um caso, agenda de treinamentos com instrutores. Nas páginas públicas analisadas, não encontramos uma solução que una **conciliação com turnos de produção + alertas por WhatsApp + reagendamento dinâmico** pensada para a indústria brasileira.

| | O que já existe | O que falta | Nosso diferencial |
|---|---|---|---|
| **Resumo** | Alertas de vencimento, matrizes de competência, histórico para auditoria e escala de turnos, em produtos separados ou voltados ao exterior. | Integração entre treinamento e turno na mesma tela, avisos pelo WhatsApp e reagendamento automático para o contexto brasileiro. | Plataforma única que concilia turnos, pessoas, instrutores e espaços em segundos e avisa pelo canal que o trabalhador já usa. |

### Plataformas analisadas

| Plataforma | Origem | O que faz | Lacuna |
|------------|--------|-----------|--------|
| **Administrate** | Internacional | Agenda treinamentos considerando turnos rotativos, gerencia a disponibilidade de instrutores, alerta conflitos, envia lembretes por e-mail e SMS e avisa sobre certificados a vencer. | Não cita WhatsApp nem foco nas NRs brasileiras. É a mais próxima da nossa ideia. |
| **Qualiex** | Brasil | Controla vencimentos e renovações com alertas automáticos, matriz de competências, painel de lacunas e evidências para auditoria (ISO, normas regulatórias). | A página não menciona agendamento de turmas, conciliação com turnos nem WhatsApp. |
| **Vector Solutions** | Internacional | Escala de turnos com rotações, trocas de plantão e notificações para preencher vagas. | Treinamento e certificação ficam em outro produto (LMS), sem integração descrita com a escala. |
| **Visual Cargo** | Brasil | Segundo artigo do blog, controla treinamentos vencidos e a vencer, aponta treinamentos obrigatórios faltantes e permite pedir abertura de turma. | O artigo não descreve alertas automáticos, turnos nem WhatsApp. |

Também aparecem nas buscas sistemas de SST e RH (RSData, SOC, Senior, Gupy). Na página do RSData que abrimos, não foi possível confirmar funções de gestão de treinamentos; as demais não foram analisadas a fundo.

### Comparativo de funcionalidades

Com base apenas no que as páginas consultadas descrevem. "Não citado" significa que a informação não apareceu, não que a função não exista.

| Plataforma | Alerta de vencimento | Agenda com turnos | Instrutores e espaços | Aviso por WhatsApp | Reagendamento automático | Foco Brasil / NRs |
|------------|:---:|:---:|:---:|:---:|:---:|:---:|
| Administrate | Citado | Citado | Citado | Não citado | Não citado | Não citado |
| Qualiex | Citado | Não citado | Não citado | Não citado | Não citado | Citado |
| Vector Solutions | Não citado | Citado | Não citado | Não citado | Não citado | Não citado |
| Visual Cargo | Parcial | Não citado | Não citado | Não citado | Não citado | Citado |
| **Nossa proposta** | Citado | Citado | Citado | Citado | Citado | Citado |

> A linha "Nossa proposta" descreve o que o projeto pretende entregar; ainda está em fase de ideação.

---

## Roadmap: plano em três fases

Do agendamento manual ao chão de fábrica. O objetivo é eliminar planilhas, respeitar os turnos da safra e da entressafra e integrar o treinamento aos sistemas da usina, inclusive sem internet.

### Fase 1: MVP | Organizar e comunicar

Eliminar planilhas manuais, centralizar o agendamento, evitar choques de horário e automatizar avisos para reduzir faltas.

1. **Cadastro centralizado:** colaboradores (setor, cargo, turno), instrutores e salas com capacidade máxima.
2. **Agendamento com trava de conflito:** bloqueia a turma se instrutor, sala ou colaborador já estiver ocupado no horário.
3. **Respeito aos turnos:** turnos A, B, C ou administrativo; nada de treinamento na folga do operador.
4. **Convocações e lembretes:** convite ao colaborador e ao líder ao criar a turma e lembrete 24 h antes (WhatsApp, SMS ou e-mail).
5. **Lista de presença digital:** check-in no celular ou QR Code do crachá, com relatório de assiduidade.

### Fase 2: Evolução Meio | Adaptar e controlar

Adaptar-se às mudanças bruscas da produção e dar visibilidade aos gestores sem trabalho manual complexo.

1. **Reagendamento em massa:** arraste a turma no calendário e todos os envolvidos são avisados da nova data.
2. **Lotação mínima por setor:** alerta se a retirada comprometer a operação (ex.: no máximo 2 operadores da Caldeira).
3. **Aprovação do líder:** o supervisor libera o funcionário ou indica um substituto do mesmo turno.
4. **Vencimento de NRs:** alertas com 60 e 30 dias para NR-10, NR-12 e NR-35, com turmas de reciclagem sugeridas.
5. **Dashboard de KPIs:** absenteísmo por setor, horas de treinamento, ocupação das salas e motivos de falta.

### Fase 3: Evolução Fim | Integrar e escalar

Resolver os desafios técnicos mais difíceis, ligando o treinamento aos sistemas da usina e operando sem internet.

1. **Arquitetura offline-first:** o app baixa listas e materiais antes de áreas sem sinal e sincroniza quando houver Wi-Fi.
2. **Integração com ERP e ponto:** atestado, férias ou afastamento tiram o colaborador da turma e liberam a vaga.
3. **Reprogramação por eventos da planta:** uma parada não programada (MES/SCADA) sugere microlearning aos operadores ociosos.
4. **Trava de segurança no acesso:** bloqueia a PTW ou o acesso a áreas de risco se faltou ao treinamento ou a certificação venceu.
5. **Otimização por inteligência artificial:** sugere o calendário mensal de menor impacto na moagem, cruzando safra, histórico e salas.

### Resumo estratégico

| Etapa | Objetivo principal | O que entrega de valor |
|-------|--------------------|------------------------|
| **MVP** | Organizar e comunicar | Fim dos choques de agenda, respeito aos turnos e lembretes automáticos via WhatsApp ou e-mail. |
| **Evolução Meio** | Adaptar e controlar | Reagendamento rápido, trava de limite por setor produtivo e controle de vencimento de NRs. |
| **Evolução Fim** | Integrar e escalar | Operação 100% offline-first, integração com ERP e ponto e aproveitamento de paradas de planta. |

---

## Ideia adicional: fiscalização do controle de treinamentos e ASOs

Uma possível implementação é um módulo de fiscalização e controle que acompanhe, na mesma plataforma, os treinamentos obrigatórios e os **ASOs (Atestados de Saúde Ocupacional)** dos colaboradores: registrar validades, avisar antes do vencimento e mostrar ao gestor quem está regular ou pendente.

- **Combina com o plano:** aproveita os alertas de vencimento da Fase 2 e pode alimentar a trava de acesso da Fase 3, bloqueando áreas de risco quando o treinamento ou o ASO estiver vencido. Também pode gerar um histórico para auditorias e fiscalizações.
- **Ponto de atenção:** ASOs envolvem dados de saúde, sensíveis pela LGPD. Convém mostrar só "apto", "a vencer" ou "vencido", sem detalhes médicos, e definir quem pode ver o quê.

---

## Próximos passos

1. Entrevistar gestores de RH/SST e instrutores sobre como conciliam turnos hoje.
2. Construir o MVP com a API oficial do WhatsApp.
3. Testar em um piloto industrial e medir conflitos de agenda, taxa de presença e certificados renovados no prazo.

---

## Lean Canvas

### 1. Segmentos de Clientes

Indústrias de médio e grande porte que utilizam máquinas e equipamentos em seus processos produtivos, especialmente nos setores de manutenção, produção e engenharia.

- Organização industrial;
- Colaboradores com problemas na organização dos treinamentos obrigatórios;
- Gestores que têm problemas na conciliação de instrutores e funcionários;
- Indústrias que sofrem com multas, interdições e processos devido à falta de uma boa gestão de treinamentos.

### 2. Problema

- Conflitos de agenda;
- Falhas de comunicação e ausências;
- Choque com a produção e falta de acompanhamento.

**Alternativas existentes:**

- Planilhas, WhatsApp e e-mail;
- Agendas digitais;
- Plataformas de ensino;
- Sistemas corporativos engessados.

### 3. Proposta Única de Valor

- Conciliação de turnos de produção, colaboradores, instrutores e espaços em segundos;
- Gestão automatizada de vencimentos e prazos de certificações e treinamentos;
- Redução de faltas e falhas no alinhamento com o colaborador por meio de alertas automáticos via WhatsApp e e-mail.

**Conceito de alto nível:** Google Agenda com WhatsApp para treinamentos industriais.

### 4. Solução

- Plataforma web de agendamento;
- Dados de treinamentos centralizados;
- Módulo de notificação;
- Reagendamento dinâmico.

### 5. Canais

- Redes sociais;
- Venda direta para gestores de RH/SST;
- Feiras industriais;
- Prospecção ativa (LinkedIn/e-mail).

### 6. Estrutura de Faturamento

- Assinatura mensal;
- Implantação;
- Módulos adicionais;
- Suporte premium.

### 7. Estrutura de Custos

- Licenças de software e marketing/vendas;
- Equipe de desenvolvimento/suporte;
- Infraestrutura em nuvem;
- API oficial do WhatsApp.

### 8. Principais Métricas

- Conflitos de agenda reduzidos;
- Certificados renovados no prazo;
- Taxa de presença;
- Tempo economizado na organização.

### 9. Vantagem Injusta

- Alertas personalizados por WhatsApp ou e-mail;
- Painel inteligente de vencimentos e dependências.

---

## Fontes consultadas

Consulta realizada em 23/11/2026.

- getadministrate.com (manufacturing)
- qualiex.com (gestão de treinamentos)
- vectorsolutions.com (scheduling industrial)
- visualcargo.com.br (blog, 2022)
- rsdata.com.br

---

*INTEGRA SENAI Petrobras • Programa Autonomia e Renda Petrobras • Saga SENAI de Inovação*
