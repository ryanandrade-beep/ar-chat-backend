// A&R Chat - gera as telas do sistema no Figma (Plugin API). Cores de frontend/src/index.css.
const C = {
  pagina: '#f6f8fc', superficie: '#ffffff', campo: '#f4f5f3', linha: '#e4e7e1', tinta: '#1f201e', tinta2: '#3d3f3b',
  tinta3: '#6e7368', marca: '#97da82', marcaEscura: '#477722', grafite: '#212121', sucesso: '#1f7a4a', alerta: '#8a6410',
  erro: '#a32b24', info: '#175cd3', infoFundo: '#e8f0fd', chatFundo: '#ece8e1', bolhaSaida: '#dcf3d2',
  bolhaEntrada: '#e9edeb', bolhaUra: '#e6eefc', nota: '#fff4cc', avatar: '#e3e8e5', verdeFundo: '#e3f1e9',
  alertaFundo: '#f3ecdc', erroFundo: '#f6e4e3',
};
const W = 1440, H = 900;
let FONTE = { family: 'Inter', style: 'Regular' }, NEGRITO = { family: 'Inter', style: 'Bold' }, MEDIO = { family: 'Inter', style: 'Medium' };

function rgb(hex) {
  const n = parseInt(hex.slice(1), 16);
  return { r: ((n >> 16) & 255) / 255, g: ((n >> 8) & 255) / 255, b: (n & 255) / 255 };
}
const fill = (hex) => [{ type: 'SOLID', color: rgb(hex) }];

function caixa(nome, o = {}) {
  const f = figma.createFrame();
  f.name = nome;
  f.layoutMode = o.dir === 'h' ? 'HORIZONTAL' : 'VERTICAL';
  f.itemSpacing = o.gap ?? 0;
  const p = o.pad ?? 0;
  const [pt, pr, pb, pl] = Array.isArray(p) ? p : [p, p, p, p];
  f.paddingTop = pt; f.paddingRight = pr; f.paddingBottom = pb; f.paddingLeft = pl;
  f.fills = o.bg ? fill(o.bg) : [];
  f.cornerRadius = o.r ?? 0;
  if (o.borda) { f.strokes = fill(o.borda); f.strokeWeight = 1; }
  f.primaryAxisSizingMode = o.w || o.fillW ? 'FIXED' : 'AUTO';
  f.counterAxisSizingMode = 'AUTO';
  if (o.dir === 'h') { f.counterAxisAlignItems = o.align ?? 'CENTER'; } else { f.counterAxisAlignItems = o.align ?? 'MIN'; }
  if (o.justify) f.primaryAxisAlignItems = o.justify;
  if (o.w) f.resize(o.w, o.h ?? 10);
  if (o.h && !o.w) { f.resize(10, o.h); }
  if (o.h) { if (o.dir === 'h') { f.counterAxisSizingMode = 'FIXED'; } else { f.primaryAxisSizingMode = 'FIXED'; } }
  if (o.sombra) f.effects = [{ type: 'DROP_SHADOW', color: { r: 0, g: 0, b: 0, a: 0.08 }, offset: { x: 0, y: 2 }, radius: 8, spread: 0, visible: true, blendMode: 'NORMAL' }];
  f.clipsContent = !!o.clip;
  return f;
}
// FILL só vale dentro de pai com auto layout: se o nó ainda não tem pai, aplica quando for adicionado.
const PENDENTE_FILL = new Set();
function add(pai, ...filhos) {
  filhos.flat().filter(Boolean).forEach((c) => {
    pai.appendChild(c);
    if (PENDENTE_FILL.has(c.id) && pai.layoutMode !== 'NONE') { c.layoutSizingHorizontal = 'FILL'; PENDENTE_FILL.delete(c.id); }
  });
  return pai;
}
function esticar(n) {
  if (n.parent && n.parent.type !== 'PAGE' && n.parent.layoutMode && n.parent.layoutMode !== 'NONE') n.layoutSizingHorizontal = 'FILL';
  else PENDENTE_FILL.add(n.id);
  return n;
}
function crescer(n) { n.layoutGrow = 1; return n; }

function texto(t, o = {}) {
  const n = figma.createText();
  n.fontName = o.bold ? NEGRITO : o.medio ? MEDIO : FONTE;
  n.characters = String(t);
  n.fontSize = o.size ?? 14;
  n.fills = fill(o.cor ?? C.tinta);
  if (o.w) { n.resize(o.w, n.height); n.textAutoResize = 'HEIGHT'; }
  n.name = String(t).slice(0, 40);
  return n;
}
function botao(t, tipo = 'normal', o = {}) {
  const cores = { primario: [C.marca, C.grafite, null], normal: [C.superficie, C.tinta2, C.linha], perigo: [C.superficie, C.erro, '#e6c3c0'], escuro: [C.grafite, '#ffffff', null] };
  const [bg, cor, borda] = cores[tipo];
  return add(caixa('Botão ' + t, { dir: 'h', pad: o.pequeno ? [6, 12, 6, 12] : [10, 16, 10, 16], bg, borda, r: 10, gap: 6 }),
    texto(t, { size: o.pequeno ? 12 : 14, cor, medio: true }));
}
function selo(t, tom = 'cinza') {
  const m = { verde: [C.verdeFundo, C.sucesso], cinza: [C.campo, C.tinta2], azul: [C.infoFundo, C.info], amarelo: [C.alertaFundo, C.alerta], vermelho: [C.erroFundo, C.erro] };
  return add(caixa('Selo ' + t, { dir: 'h', pad: [3, 10, 3, 10], bg: m[tom][0], r: 99 }), texto(t, { size: 12, cor: m[tom][1], medio: true }));
}
function ajuda() {
  return add(caixa('Ajuda ?', { dir: 'h', pad: [1, 5, 1, 5], r: 99, borda: C.tinta3 }), texto('?', { size: 10, cor: C.tinta3, bold: true }));
}
function campo(rotulo, valor, o = {}) {
  const c = caixa('Campo ' + rotulo, { gap: 6 });
  const r = add(caixa('Rótulo', { dir: 'h', gap: 6 }), texto(rotulo, { size: 13, cor: C.tinta2, bold: true }), o.ajuda && ajuda());
  const entrada = add(caixa('Entrada', { dir: 'h', pad: [10, 12, 10, 12], bg: C.superficie, borda: C.linha, r: 10, h: o.alto ?? 40, align: o.alto ? 'MIN' : 'CENTER' }),
    texto(valor || o.placeholder || '', { cor: valor ? C.tinta : C.tinta3, w: o.alto ? 300 : undefined }));
  add(c, r, entrada);
  esticar(entrada);
  if (o.dica) add(c, texto(o.dica, { size: 12, cor: C.tinta3 }));
  return c;
}
function check(t, marcado = true, o = {}) {
  const b = caixa('Checkbox', { w: 16, h: 16, r: 4, bg: marcado ? C.marcaEscura : C.superficie, borda: marcado ? null : C.tinta3 });
  return add(caixa('Check ' + t, { dir: 'h', gap: 8 }), b, texto(t, { size: 14, cor: C.tinta2 }), o.ajuda && ajuda());
}
function cartao(titulo, o = {}) {
  const c = caixa('Cartão ' + (titulo || ''), { gap: 0, bg: C.superficie, borda: C.linha, r: 14, sombra: true, clip: true });
  if (titulo) {
    const topo = add(caixa('Topo', { dir: 'h', pad: [14, 18, 14, 18], justify: 'SPACE_BETWEEN' }), texto(titulo, { size: 16, bold: true }), o.direita);
    add(c, topo); esticar(topo);
  }
  return c;
}
function corpo(c, ...filhos) {
  const b = add(caixa('Corpo', { gap: 14, pad: 18 }), ...filhos);
  add(c, b); esticar(b);
  return b;
}
function tabela(colunas, linhas, larguras) {
  const t = caixa('Tabela', { gap: 0 });
  const linha = (cel, cab) => {
    const l = caixa(cab ? 'Cabeçalho' : 'Linha', { dir: 'h', pad: [11, 18, 11, 18], borda: null });
    l.strokes = fill(C.linha); l.strokeWeight = 1; l.strokeTopWeight = 0; l.strokeLeftWeight = 0; l.strokeRightWeight = 0; l.strokeBottomWeight = 1;
    if (cab) l.fills = fill('#fafbf9');
    cel.forEach((v, i) => {
      const box = caixa('Célula', { dir: 'h', gap: 6, w: larguras[i], h: 30 });
      if (typeof v === 'string' || typeof v === 'number') add(box, texto(v, { size: cab ? 12 : 14, cor: cab ? C.tinta3 : C.tinta, bold: cab }));
      else add(box, ...[].concat(v));
      add(l, box);
    });
    add(t, l); esticar(l);
  };
  linha(colunas, true);
  linhas.forEach((l) => linha(l));
  return t;
}
function indicador(rotulo, valor, extra) {
  return add(caixa('Indicador ' + rotulo, { gap: 6, pad: 18, bg: C.superficie, borda: C.linha, r: 14, sombra: true }),
    texto(rotulo, { size: 13, cor: C.tinta3 }), texto(valor, { size: 26, bold: true }), extra && texto(extra, { size: 12, cor: C.sucesso }));
}
function avatar(ini, tam = 36) {
  const a = add(caixa('Avatar', { dir: 'h', w: tam, h: tam, r: tam / 2, bg: C.avatar, justify: 'CENTER' }), texto(ini, { size: tam * 0.36, bold: true, cor: C.tinta2 }));
  return a;
}

// ---------- estrutura de página com menu lateral ----------
const MENU_DONO = ['Contatos e grupos', 'Campanhas', 'Dashboard', 'Operadores', 'Entregas', 'Departamentos e URA', 'Integrações', 'Canal WhatsApp', 'Assinatura', 'Relatório de atendimentos', 'Desempenho das campanhas'];
const MENU_ADMIN = ['Workspaces e créditos', 'Planos', 'Fila de envio', 'Auditoria', 'Administradores', 'Faturamento por cliente', 'Atendimentos', 'Campanhas'];

function tela(nome, ativo, titulo, subtitulo, acoes, admin = false) {
  const f = caixa(nome, { dir: 'h', w: W, h: H, bg: C.pagina, clip: true, align: 'MIN' });
  f.primaryAxisSizingMode = 'FIXED'; f.counterAxisSizingMode = 'FIXED'; f.resize(W, H);
  const menu = caixa('Menu lateral', { gap: 4, pad: [20, 12, 20, 12], w: 260, h: H, bg: C.pagina });
  menu.strokes = fill(C.linha); menu.strokeWeight = 1; menu.strokeLeftWeight = 0; menu.strokeTopWeight = 0; menu.strokeBottomWeight = 0;
  add(menu, add(caixa('Marca', { dir: 'h', gap: 10, pad: [0, 6, 16, 6] }),
    add(caixa('Ícone', { dir: 'h', w: 32, h: 32, r: 9, bg: C.marca, justify: 'CENTER' }), texto('A&R', { size: 11, bold: true, cor: C.grafite })),
    add(caixa('Nome', { gap: 0 }), texto('A&R Chat', { size: 16, bold: true }), texto(admin ? 'Administrador da plataforma' : 'Supermercado São Pedro', { size: 12, cor: C.tinta3 }))));
  if (!admin) { const b = botao('Abrir atendimento', 'primario'); add(menu, b); esticar(b); }
  (admin ? MENU_ADMIN : MENU_DONO).forEach((m) => {
    const it = add(caixa('Item ' + m, { dir: 'h', gap: 10, pad: [9, 12, 9, 12], r: 10, bg: m === ativo ? C.marca : null }),
      caixa('ícone', { w: 16, h: 16, r: 4, borda: m === ativo ? C.grafite : C.tinta3 }), texto(m, { size: 14, cor: m === ativo ? C.grafite : C.tinta2, medio: m === ativo }));
    add(menu, it); esticar(it);
  });
  const conteudo = caixa('Conteúdo', { gap: 0, h: H });
  const topo = add(caixa('Topo da página', { dir: 'h', pad: [24, 32, 20, 32], justify: 'SPACE_BETWEEN', align: 'CENTER' }),
    add(caixa('Títulos', { gap: 4 }), texto(titulo, { size: 24, bold: true }), subtitulo && texto(subtitulo, { size: 14, cor: C.tinta3, w: 720 })),
    add(caixa('Ações', { dir: 'h', gap: 8 }), ...(acoes || [])));
  const pagina = caixa('Página', { gap: 18, pad: [0, 32, 32, 32] });
  add(conteudo, topo, pagina);
  add(f, menu, conteudo);
  crescer(conteudo); esticar(topo); esticar(pagina);
  return { frame: f, pagina };
}
function largo(n) { esticar(n); return n; }
function linhaDe(...filhos) { const l = add(caixa('Linha', { dir: 'h', gap: 18, align: 'MIN' }), ...filhos); filhos.forEach((x) => x && crescer(x)); return l; }

// ---------- telas ----------
function telaLogin(cadastro = false) {
  const f = caixa(cadastro ? 'Cadastro' : 'Login', { dir: 'h', w: W, h: H, clip: true, align: 'MIN' });
  f.primaryAxisSizingMode = 'FIXED'; f.counterAxisSizingMode = 'FIXED'; f.resize(W, H);
  const lado = add(caixa('Apresentação', { gap: 18, pad: 64, bg: C.grafite, justify: 'CENTER', w: 640, h: H }),
    add(caixa('Ícone', { dir: 'h', w: 52, h: 52, r: 14, bg: C.marca, justify: 'CENTER' }), texto('A&R', { size: 16, bold: true, cor: C.grafite })),
    texto('Atendimento e campanhas pelo WhatsApp', { size: 36, bold: true, cor: '#ffffff', w: 480 }),
    texto('URA com departamentos, operadores, protocolo por atendimento e campanhas com consentimento LGPD.', { size: 16, cor: '#c9cfc4', w: 460 }));
  const form = caixa('Formulário', { gap: 16, w: 400 });
  add(form, texto(cadastro ? 'Criar conta' : 'Entrar', { size: 28, bold: true }),
    texto(cadastro ? 'Cadastre sua empresa para começar.' : 'Acesse com seu e-mail e senha.', { cor: C.tinta3 }));
  const campos = cadastro
    ? [campo('Nome da empresa', 'Supermercado São Pedro'), campo('CNPJ', '12.345.678/0001-90'), campo('E-mail', 'contato@saopedro.com.br'), campo('Telefone (WhatsApp)', '(44) 99999-0000'), campo('Senha', '••••••••', { dica: 'Mínimo de 8 caracteres, com letras e números.' })]
    : [campo('E-mail', 'arthur@saopedro.com.br'), campo('Senha', '••••••••')];
  campos.forEach((c) => { add(form, c); esticar(c); });
  if (cadastro) add(form, check('Li e aceito os Termos de uso'));
  const b = botao(cadastro ? 'Criar conta' : 'Entrar', 'primario'); add(form, b); esticar(b);
  add(form, texto(cadastro ? 'Já tem conta? Entrar' : 'Esqueci minha senha · Criar conta', { size: 13, cor: C.marcaEscura, medio: true }));
  const direita = add(caixa('Área do formulário', { dir: 'h', bg: C.superficie, justify: 'CENTER', h: H }), form);
  add(f, lado, direita); crescer(direita);
  return f;
}

function telaDashboard() {
  const { frame, pagina } = tela('Dashboard', 'Dashboard', 'Dashboard', 'Visão do dia: atendimentos, fila e campanhas.', [botao('Hoje'), botao('Exportar')]);
  add(pagina, linhaDe(indicador('Atendimentos hoje', '48', '+12% vs. ontem'), indicador('Esperando agora', '5'), indicador('Tempo médio de espera', '3m 20s'), indicador('Saldo disponível', 'R$ 412,50')));
  const g = cartao('Atendimentos por hora');
  const barras = caixa('Gráfico', { dir: 'h', gap: 14, pad: [10, 18, 18, 18], align: 'MAX', h: 220 });
  [30, 45, 60, 90, 120, 80, 70, 110, 140, 95, 60, 40].forEach((v, i) => add(barras, caixa('Barra ' + (8 + i) + 'h', { w: 36, h: v, r: 6, bg: i === 8 ? C.marcaEscura : C.marca })));
  add(g, barras);
  const d = cartao('Por departamento');
  corpo(d, tabela(['Departamento', 'Atendimentos', 'Espera média'], [['Açougue', '14', '2m 10s'], ['Padaria', '9', '1m 45s'], ['Entregas', '17', '4m 30s'], ['Geral', '8', '3m 05s']], [180, 110, 110]));
  add(pagina, linhaDe(g, d));
  return frame;
}

function telaChat() {
  const f = caixa('Chat (atendimento)', { w: W, h: H, bg: C.superficie, clip: true });
  f.primaryAxisSizingMode = 'FIXED'; f.counterAxisSizingMode = 'FIXED'; f.resize(W, H);
  const cab = add(caixa('Cabeçalho', { dir: 'h', gap: 12, pad: [12, 20, 12, 20], justify: 'SPACE_BETWEEN' }),
    add(caixa('Marca', { dir: 'h', gap: 10 }), caixa('Ícone', { w: 30, h: 30, r: 8, bg: C.marca }), texto('A&R Chat · Atendimento', { size: 16, bold: true }), selo('● WhatsApp conectado', 'verde')),
    add(caixa('Direita', { dir: 'h', gap: 8 }), botao('Dashboard', 'normal', { pequeno: true }), avatar('AM', 32)));
  cab.strokes = fill(C.linha); cab.strokeWeight = 1; cab.strokeTopWeight = 0; cab.strokeLeftWeight = 0; cab.strokeRightWeight = 0;
  const corpoChat = caixa('Corpo', { dir: 'h', align: 'MIN', h: H - 57 });
  // lista
  const lista = caixa('Lista de conversas', { gap: 10, pad: 14, w: 380, h: H - 57 });
  lista.strokes = fill(C.linha); lista.strokeWeight = 1; lista.strokeLeftWeight = 0; lista.strokeTopWeight = 0; lista.strokeBottomWeight = 0;
  const abas = add(caixa('Abas', { dir: 'h', gap: 6 }), ...['Chats (12)', 'Espera (5)', 'Andamento (6)', 'Meus (3)'].map((a, i) => add(caixa('Aba', { dir: 'h', pad: [6, 12, 6, 12], r: 99, bg: i === 0 ? C.grafite : C.campo }), texto(a, { size: 12, cor: i === 0 ? '#fff' : C.tinta2, medio: true }))));
  const busca = campo('Buscar', '', { placeholder: 'Buscar por nome ou telefone' });
  add(lista, abas, busca); esticar(busca);
  const conversas = [['Maria Souza', 'Quero saber o horário de vocês', 'Esperando há 2m · #SUPERM2611270014', 'waiting'], ['João Lima', 'Obrigado!', 'Esp. 1m · Atend. 6m · #SUPERM2611270012', 'andamento'], ['Ana Ribeiro', 'Tem carne moída?', 'Esp. 3m · Atend. 2m · #SUPERM2611270011', 'andamento'], ['Grupo Ofertas Centro', 'Ofertas da semana 🛒', 'Campanha · 08:00', 'fim'], ['Carlos Mendes', 'Pedido saiu para entrega?', 'Esp. 30s · Atend. 4m · #SUPERM2611270009', 'andamento']];
  conversas.forEach(([n, m, t, s], i) => {
    const c = add(caixa('Conversa ' + n, { dir: 'h', gap: 10, pad: 10, r: 10, bg: i === 0 ? C.campo : null }), avatar(n.split(' ').map((x) => x[0]).join('').slice(0, 2)),
      add(caixa('Texto', { gap: 3 }), add(caixa('l1', { dir: 'h', gap: 6 }), texto(n, { bold: true }), s === 'waiting' && selo('Espera', 'amarelo')), texto(m, { size: 13, cor: C.tinta3 }), texto(t, { size: 11, cor: s === 'waiting' ? C.alerta : C.tinta3 })));
    add(lista, c); esticar(c);
  });
  // conversa aberta
  const aberta = caixa('Conversa aberta', { gap: 0, h: H - 57 });
  const topoConversa = add(caixa('Topo da conversa', { dir: 'h', pad: [12, 20, 12, 20], justify: 'SPACE_BETWEEN' }),
    add(caixa('Contato', { dir: 'h', gap: 10 }), avatar('MS'), add(caixa('d', { gap: 2 }), texto('Maria Souza', { bold: true }), texto('(44) 99876-5432 · Espera 2m · Protocolo SUPERM2611270014', { size: 12, cor: C.tinta3 }))),
    add(caixa('Ações', { dir: 'h', gap: 8 }), selo('Aguardando', 'amarelo'), botao('Assumir', 'primario', { pequeno: true }), botao('Transferir', 'normal', { pequeno: true }), botao('Finalizar', 'normal', { pequeno: true })));
  const msgs = caixa('Mensagens', { gap: 10, pad: 24, bg: C.chatFundo });
  const bolha = (t, tipo, rod) => {
    const bg = { entrada: C.superficie, saida: C.bolhaSaida, ura: C.bolhaUra }[tipo];
    const b = add(caixa('Bolha ' + tipo, { gap: 4, pad: [8, 12, 8, 12], r: 12, bg }), texto(t, { w: 420 }), texto(rod, { size: 11, cor: C.tinta3 }));
    const linha = add(caixa('Linha', { dir: 'h', justify: tipo === 'entrada' ? 'MIN' : 'MAX' }), b);
    add(msgs, linha); esticar(linha);
  };
  bolha('Boa tarde! Quero saber o horário de vocês', 'entrada', '14:02');
  bolha('Olá Maria, seja bem-vindo(a) ao nosso atendimento! Seu protocolo é SUPERM2611270014. Como podemos te ajudar hoje?', 'ura', 'Automática · 14:02');
  bolha('Vocês abrem domingo?', 'entrada', '14:03');
  bolha('Recebemos sua mensagem! Em instantes um atendente vai te responder.', 'ura', 'Espera · 14:03');
  const rodape = add(caixa('Escrever', { dir: 'h', gap: 10, pad: [12, 20, 12, 20] }), botao('📎', 'normal', { pequeno: true }),
    crescer(add(caixa('Entrada', { dir: 'h', pad: [10, 14, 10, 14], r: 99, bg: C.campo }), texto('Digite uma mensagem…', { cor: C.tinta3 }))), botao('Enviar', 'primario', { pequeno: true }));
  add(aberta, topoConversa, msgs, rodape);
  esticar(topoConversa); esticar(msgs); crescer(msgs); esticar(rodape);
  add(corpoChat, lista, aberta); crescer(aberta);
  add(f, cab, corpoChat); esticar(cab); esticar(corpoChat);
  return f;
}

function telaCampanhas() {
  const { frame, pagina } = tela('Campanhas', 'Campanhas', 'Campanhas', 'Dispare a mesma mensagem para quem aceitou receber ofertas.', [botao('+ Nova campanha', 'primario')]);
  const filtros = cartao(null);
  const lf = add(caixa('Filtros', { dir: 'h', gap: 14, pad: 18, align: 'MAX' }), campo('De', '01/11/2026'), campo('Até', '27/11/2026'), campo('Campanha', '', { placeholder: 'Nome da campanha' }), campo('Etiqueta', 'Todas'));
  add(filtros, lf); esticar(lf); [...lf.children].forEach((c) => crescer(c));
  add(pagina, largo(filtros));
  const t = cartao('Campanhas disparadas');
  add(t, tabela(['Campanha', 'Data', 'Prioridade', 'Público', 'Enviadas', 'Entregues', 'Lidas', 'Falhas', 'Custo'],
    [['Ofertas da semana', '27/11 08:00', selo('Normal'), '29', '29', '27', '18', '0', 'R$ 7,25'], ['Black Friday açougue', '24/11 09:30', selo('Urgente', 'amarelo'), '41', '41', '40', '33', '1', 'R$ 20,50'], ['Pão quentinho 17h', '20/11 16:50', selo('Normal'), '18', '18', '18', '12', '0', 'R$ 4,50']],
    [220, 120, 110, 80, 80, 80, 70, 70, 90]));
  add(pagina, largo(t));
  return frame;
}

function telaNovaCampanha() {
  const frame = telaCampanhas();
  frame.name = 'Nova campanha (modal)';
  const veu = caixa('Fundo escuro', { w: W, h: H, bg: '#000000' }); veu.opacity = 0.35;
  veu.layoutPositioning = 'AUTO';
  const modal = caixa('Modal Nova campanha', { gap: 14, pad: 24, w: 560, bg: C.superficie, r: 16, sombra: true });
  add(modal, add(caixa('Título', { dir: 'h', justify: 'SPACE_BETWEEN' }), texto('Nova campanha', { size: 20, bold: true }), texto('✕', { cor: C.tinta3 })));
  [campo('Nome da campanha', 'Ofertas da semana'),
    linhaDe(campo('Arquivo (opcional)', 'oferta.jpg', { dica: 'Imagem, vídeo, áudio ou documento (até 16 MB).' }), campo('Prioridade', 'Normal · R$ 0,25', { ajuda: true })),
    campo('Legenda (opcional)', 'Picanha R$ 49,90/kg só hoje!', { alto: 64 }),
    linhaDe(campo('Etiqueta do público', 'vip', { ajuda: true }), campo('Pausa entre envios', '10 segundos', { ajuda: true })),
    campo('Público', '', { ajuda: true, placeholder: '' })].forEach((c) => { add(modal, c); esticar(c); });
  modal.children[modal.children.length - 1].children[1].remove();
  const abas = add(caixa('Abas público', { dir: 'h', gap: 0, pad: 4, r: 99, bg: C.campo }),
    add(caixa('a1', { dir: 'h', pad: [8, 16, 8, 16], r: 99 }), texto('Todos que aceitam ofertas · vip (29)', { size: 13, cor: C.tinta2 })),
    add(caixa('a2', { dir: 'h', pad: [8, 16, 8, 16], r: 99, bg: C.superficie, borda: C.linha }), texto('Escolher contatos', { size: 13, medio: true })));
  add(modal, abas);
  const b = campo('Buscar', '', { placeholder: 'Buscar por nome ou telefone' }); b.children[0].remove(); add(modal, b); esticar(b);
  const lista = caixa('Contatos', { gap: 0, borda: C.linha, r: 10 });
  [['Maria Souza', '(44) 99876-5432', true], ['João Lima', '(44) 99123-4567', true], ['Ana Ribeiro', '(44) 98888-1111', false]].forEach(([n, t, m]) => {
    const l = add(caixa('Contato', { dir: 'h', gap: 8, pad: [8, 12, 8, 12] }), check(n, m), texto(t, { size: 12, cor: C.tinta3 })); add(lista, l); esticar(l);
  });
  add(modal, lista); esticar(lista);
  const aviso = add(caixa('Aviso', { pad: [10, 14, 10, 14], r: 10, bg: C.infoFundo }), texto('2 mensagem(ns) · custo total R$ 0,50. A campanha só é disparada se o saldo/limite cobrir tudo. Começa agora.', { size: 13, cor: C.info, w: 480 }));
  add(modal, aviso); esticar(aviso);
  add(modal, add(caixa('Botões', { dir: 'h', gap: 8, justify: 'MAX' }), botao('Cancelar'), botao('Disparar campanha', 'primario')));
  modal.children[modal.children.length - 1].layoutSizingHorizontal = 'FILL';
  frame.appendChild(veu); veu.layoutPositioning = 'ABSOLUTE'; veu.x = 0; veu.y = 0;
  frame.appendChild(modal); modal.layoutPositioning = 'ABSOLUTE'; modal.x = (W - 560) / 2; modal.y = 30;
  return frame;
}

function telaContatos() {
  const { frame, pagina } = tela('Contatos e grupos', 'Contatos e grupos', 'Contatos e grupos', 'Quem pode receber mensagens. Campanhas só vão para quem aceitou ofertas (LGPD).', [botao('Importar do WhatsApp'), botao('+ Novo contato', 'primario')]);
  const t = cartao('Contatos (32)', { direita: campo('Buscar', '', { placeholder: 'Nome ou telefone' }) });
  add(t, tabela(['Nome', 'Telefone', 'Etiquetas', 'Ofertas', ''],
    [['Maria Souza', '(44) 99876-5432', [selo('vip', 'azul'), selo('centro')], selo('Aceita', 'verde'), botao('Editar', 'normal', { pequeno: true })],
      ['João Lima', '(44) 99123-4567', [selo('açougue', 'amarelo')], selo('Aceita', 'verde'), botao('Editar', 'normal', { pequeno: true })],
      ['Ana Ribeiro', '(44) 98888-1111', [], selo('Não aceita'), botao('Editar', 'normal', { pequeno: true })],
      ['Grupo Ofertas Centro', '120363019502650977-group', [selo('grupo')], selo('Aceita', 'verde'), botao('Editar', 'normal', { pequeno: true })]],
    [240, 240, 260, 140, 100]));
  add(pagina, largo(t));
  const modal = cartao('Novo contato');
  corpo(modal, linhaDe(campo('Nome', 'Carlos Mendes'), campo('Telefone com DDD', '5544999990000', { dica: 'Número sem WhatsApp não é salvo (conferido na Z-API).' })),
    largo(campo('Etiquetas', 'vip, centro', { ajuda: true, dica: 'Enter ou vírgula adiciona.' })), check('Aceita receber ofertas (consentimento LGPD)', true, { ajuda: true }),
    add(caixa('Erro', { pad: [10, 14, 10, 14], r: 10, bg: C.erroFundo }), texto('O número 44900000000 não tem WhatsApp', { size: 13, cor: C.erro })));
  add(pagina, largo(modal));
  return frame;
}

function telaDepartamentos() {
  const { frame, pagina } = tela('Departamentos e URA', 'Departamentos e URA', 'Departamentos e URA', 'Setores de atendimento e o menu automático que encaminha o cliente final ao setor escolhido.', [botao('+ Novo departamento', 'primario')]);
  const acoes = (ativo) => [botao('Operadores', 'normal', { pequeno: true }), botao('Editar', 'normal', { pequeno: true }), ativo ? botao('Desativar', 'perigo', { pequeno: true }) : botao('Reativar', 'normal', { pequeno: true })];
  const t = cartao('Departamentos', { direita: texto('No menu da URA aparecem em ordem alfabética. O Geral é o padrão e não entra no menu.', { size: 12, cor: C.tinta3 }) });
  add(t, tabela(['Opção', 'Departamento', 'Operadores', 'Situação', ''],
    [['—', ['Geral', selo('Padrão', 'azul')], [selo('Arthur')], selo('Ativo', 'verde'), [botao('Operadores', 'normal', { pequeno: true })]],
      ['1', 'Açougue', [selo('Paula'), selo('Rui')], selo('Ativo', 'verde'), acoes(true)],
      ['—', 'Financeiro', [selo('Arthur')], selo('Ativo · fora da URA'), acoes(true)],
      ['2', 'Padaria', [selo('Lia')], selo('Ativo', 'verde'), acoes(true)],
      ['—', 'Hortifruti', [], selo('Desativado', 'vermelho'), acoes(false)]],
    [70, 240, 220, 170, 300]));
  add(pagina, largo(t));
  const ura = cartao('URA · atendimento automático', { direita: add(caixa('Toggle', { dir: 'h', gap: 6, pad: [4, 10, 4, 10], r: 99, bg: C.campo }), caixa('chk', { w: 14, h: 14, r: 3, borda: C.tinta3 }), texto('Desligada', { size: 12, medio: true })) });
  const form = add(caixa('Formulário', { gap: 14 }),
    texto('Com a URA desligada, o cliente não escolhe departamento: a conversa cai direto na fila. Deixe em branco para não enviar.', { size: 13, cor: C.tinta3, w: 520 }),
    largo(campo('Mensagem de boas-vindas', 'Olá {nome}, seja bem-vindo(a) ao nosso atendimento! Seu protocolo é {protocolo}. Como podemos te ajudar hoje?', { alto: 70, ajuda: true, dica: '{nome} vira o nome do contato e {protocolo} o número do atendimento.' })),
    largo(campo('Mensagem de espera', 'Recebemos sua mensagem! Em instantes um atendente vai te responder.', { alto: 56, ajuda: true })),
    check('Ignorar grupos (respostas automáticas só para contatos)', true, { ajuda: true }), botao('Salvar configurações', 'primario'));
  const previa = add(caixa('Prévia', { gap: 8, pad: 14, r: 12, bg: C.chatFundo, w: 420 }),
    texto('Prévia no WhatsApp', { size: 12, cor: C.tinta3 }),
    add(caixa('b1', { pad: [8, 12, 8, 12], r: 12, bg: C.superficie }), texto('Boa tarde!')),
    add(caixa('b2', { pad: [8, 12, 8, 12], r: 12, bg: C.bolhaSaida }), texto('Olá Maria, seja bem-vindo(a) ao nosso atendimento! Seu protocolo é LOJA2611270001. Como podemos te ajudar hoje?', { w: 360 })),
    add(caixa('b3', { pad: [8, 12, 8, 12], r: 12, bg: C.superficie }), texto('Quero saber o horário de vocês')),
    add(caixa('b4', { pad: [8, 12, 8, 12], r: 12, bg: C.bolhaSaida }), texto('Recebemos sua mensagem! Em instantes um atendente vai te responder.', { w: 360 })));
  const lado = add(caixa('Duas colunas', { dir: 'h', gap: 24, pad: 18, align: 'MIN' }), form, previa); crescer(form);
  add(ura, lado); esticar(lado);
  add(pagina, largo(ura));
  return frame;
}

function telaDesativar() {
  const frame = telaDepartamentos();
  frame.name = 'Desativar departamento (modal)';
  const veu = caixa('Fundo escuro', { w: W, h: H, bg: '#000000' }); veu.opacity = 0.35;
  const modal = caixa('Modal Desativar', { gap: 12, pad: 24, w: 520, bg: C.superficie, r: 16, sombra: true });
  const opcao = (t, d, perigo) => add(caixa('Opção ' + t, { gap: 4, pad: 14, r: 12, borda: perigo ? '#e6c3c0' : C.linha }), texto(t, { bold: true, cor: perigo ? C.erro : C.tinta }), texto(d, { size: 13, cor: C.tinta3, w: 440 }));
  add(modal, texto('Desativar Financeiro', { size: 20, bold: true }), texto('O que você quer fazer com este departamento?', { cor: C.tinta2 }),
    opcao('Tirar só do menu da URA', 'O cliente final não escolhe mais este setor, mas os operadores ainda podem transferir conversas para ele.'),
    opcao('Desativar o departamento', 'Sai do menu da URA e não recebe mais transferências nem conversas.', true),
    add(caixa('Botões', { dir: 'h', justify: 'MAX' }), botao('Cancelar')));
  [...modal.children].slice(2).forEach((c) => esticar(c));
  frame.appendChild(veu); veu.layoutPositioning = 'ABSOLUTE'; veu.x = 0; veu.y = 0;
  frame.appendChild(modal); modal.layoutPositioning = 'ABSOLUTE'; modal.x = (W - 520) / 2; modal.y = 220;
  return frame;
}

function telaOperadores() {
  const { frame, pagina } = tela('Operadores', 'Operadores', 'Operadores', 'Cada operador entra com o próprio e-mail e senha e atende as conversas da workspace. 3 ativo(s).', [botao('+ Novo operador', 'primario')]);
  const t = cartao('Operadores');
  add(t, tabela(['Operador', 'E-mail', 'Departamentos', 'Situação', ''],
    [[[avatar('PA', 28), texto('Paula Alves')], 'paula@saopedro.com.br', [selo('Açougue')], selo('Ativo', 'verde'), [botao('Editar', 'normal', { pequeno: true }), botao('Desativar', 'perigo', { pequeno: true })]],
      [[avatar('RS', 28), texto('Rui Santos')], 'rui@saopedro.com.br', [selo('Açougue'), selo('Entregas')], selo('Ativo', 'verde'), [botao('Editar', 'normal', { pequeno: true }), botao('Desativar', 'perigo', { pequeno: true })]],
      [[avatar('LC', 28), texto('Lia Costa')], 'lia@saopedro.com.br', [selo('Padaria')], selo('Desativado', 'vermelho'), [botao('Editar', 'normal', { pequeno: true }), botao('Reativar', 'normal', { pequeno: true })]]],
    [220, 260, 240, 140, 220]));
  add(pagina, largo(t));
  const novo = cartao('Novo operador');
  corpo(novo, linhaDe(campo('Nome', 'Paula Alves'), campo('E-mail (login)', 'paula@saopedro.com.br'), campo('Senha inicial', '••••••••')),
    add(caixa('Departamentos', { gap: 8 }), add(caixa('r', { dir: 'h', gap: 6 }), texto('Departamentos', { size: 13, bold: true, cor: C.tinta2 }), ajuda()),
      add(caixa('chks', { dir: 'h', gap: 18 }), check('Geral', false), check('Açougue'), check('Padaria', false), check('Entregas', false))));
  add(pagina, largo(novo));
  return frame;
}

function telaCanal() {
  const { frame, pagina } = tela('Canal WhatsApp', 'Canal WhatsApp', 'Canal WhatsApp', 'Conecte o número da loja pela Z-API para enviar e receber mensagens.', []);
  const c = cartao('Conexão', { direita: selo('● Conectado', 'verde') });
  corpo(c, add(caixa('Duas colunas', { dir: 'h', gap: 32, align: 'MIN' }),
    add(caixa('QR', { dir: 'h', w: 220, h: 220, r: 12, bg: C.campo, justify: 'CENTER' }), texto('QR Code', { cor: C.tinta3 })),
    add(caixa('Info', { gap: 12 }), campo('Número do WhatsApp que será conectado', '5544999990000', { dica: 'Com DDI e DDD, ex.: 5544999990000' }),
      texto('1. Abra o WhatsApp no celular\n2. Aparelhos conectados → Conectar um aparelho\n3. Aponte para o QR Code', { cor: C.tinta2 }),
      add(caixa('b', { dir: 'h', gap: 8 }), botao('Gerar QR Code', 'primario'), botao('Desconectar', 'perigo')))));
  add(pagina, largo(c));
  const g = cartao('Grupos do WhatsApp');
  add(g, tabela(['Grupo', 'ID', ''], [['Ofertas Centro', '120363019502650977-group', botao('Salvar como contato', 'normal', { pequeno: true })], ['Clientes VIP', '120363019502650988-group', selo('Já salvo', 'verde')]], [300, 360, 200]));
  add(pagina, largo(g));
  return frame;
}

function telaEntregas() {
  const { frame, pagina } = tela('Entregas', 'Entregas', 'Entregas', 'Pedidos com entrega e o status enviado ao cliente pelo WhatsApp.', [botao('+ Nova entrega', 'primario')]);
  add(pagina, linhaDe(indicador('Aguardando', '4'), indicador('Saiu para entrega', '6'), indicador('Entregues hoje', '21')));
  const t = cartao('Entregas de hoje');
  add(t, tabela(['Pedido', 'Cliente', 'Endereço', 'Valor', 'Status', ''],
    [['#1042', 'Carlos Mendes', 'Rua das Flores, 120 - Centro', 'R$ 186,40', selo('Saiu para entrega', 'azul'), botao('Atualizar', 'normal', { pequeno: true })],
      ['#1041', 'Maria Souza', 'Av. Brasil, 2200 - Zona 7', 'R$ 92,10', selo('Aguardando', 'amarelo'), botao('Atualizar', 'normal', { pequeno: true })],
      ['#1039', 'João Lima', 'Rua Tiradentes, 55', 'R$ 240,00', selo('Entregue', 'verde'), botao('Ver', 'normal', { pequeno: true })]],
    [90, 180, 300, 110, 170, 110]));
  add(pagina, largo(t));
  return frame;
}

function telaIntegracoes() {
  const { frame, pagina } = tela('Integrações', 'Integrações', 'Integrações', 'Webhook para avisar outro sistema a cada mensagem recebida ou atendimento finalizado.', []);
  const c = cartao('Webhook', { direita: selo('Ativo', 'verde') });
  corpo(c, largo(campo('URL do webhook', 'https://erp.saopedro.com.br/webhooks/archat')), largo(campo('Segredo (assinatura HMAC)', '••••••••••••')),
    add(caixa('Eventos', { dir: 'h', gap: 18 }), check('Mensagem recebida'), check('Atendimento finalizado'), check('Pedido atualizado', false)),
    add(caixa('b', { dir: 'h', gap: 8 }), botao('Salvar', 'primario'), botao('Enviar teste')));
  add(pagina, largo(c));
  const l = cartao('Últimos envios');
  add(l, tabela(['Quando', 'Evento', 'Resposta'], [['27/11 14:03', 'Mensagem recebida', selo('200 OK', 'verde')], ['27/11 13:58', 'Atendimento finalizado', selo('200 OK', 'verde')], ['27/11 11:20', 'Mensagem recebida', selo('500 · nova tentativa', 'vermelho')]], [200, 300, 260]));
  add(pagina, largo(l));
  return frame;
}

function telaAssinatura() {
  const { frame, pagina } = tela('Assinatura', 'Assinatura', 'Assinatura', 'Plano, saldo e consumo do mês.', [botao('Adicionar créditos', 'primario')]);
  add(pagina, linhaDe(indicador('Plano', 'Pré-pago'), indicador('Saldo', 'R$ 412,50'), indicador('Consumo do mês', 'R$ 187,25'), indicador('Preço por mensagem', 'R$ 0,25 / R$ 0,50')));
  const t = cartao('Extrato');
  add(t, tabela(['Data', 'Descrição', 'Valor'], [['27/11 08:00', 'Campanha Ofertas da semana (29 mensagens)', '− R$ 7,25'], ['25/11 10:12', 'Créditos adicionados (Pix)', '+ R$ 200,00'], ['24/11 09:30', 'Campanha Black Friday açougue (41 mensagens)', '− R$ 20,50']], [180, 520, 160]));
  add(pagina, largo(t));
  return frame;
}

function telaRelAtendimentos() {
  const { frame, pagina } = tela('Relatório de atendimentos', 'Relatório de atendimentos', 'Relatório de atendimentos', 'Atendimentos finalizados no período, com protocolo e tempos.', [botao('Exportar PDF'), botao('Exportar CSV')]);
  add(pagina, linhaDe(indicador('Finalizados', '312'), indicador('Espera média', '3m 12s'), indicador('Atendimento médio', '7m 40s'), indicador('1ª resposta média', '2m 05s')));
  const t = cartao('Atendimentos');
  add(t, tabela(['Protocolo', 'Contato', 'Departamento', 'Operador', 'Espera', 'Atendimento', 'Finalizado'],
    [['SUPERM2611270012', 'João Lima', 'Açougue', 'Paula', '1m', '6m', '27/11 13:58'], ['SUPERM2611270011', 'Ana Ribeiro', 'Açougue', 'Rui', '3m', '9m', '27/11 13:40'], ['SUPERM2611260031', 'Carlos Mendes', 'Entregas', 'Rui', '4m', '5m', '26/11 18:12']],
    [190, 160, 140, 120, 90, 110, 140]));
  add(pagina, largo(t));
  return frame;
}

function telaRelCampanhas() {
  const { frame, pagina } = tela('Desempenho das campanhas', 'Desempenho das campanhas', 'Desempenho das campanhas', 'Entrega, leitura e custo de cada campanha.', [botao('Exportar PDF')]);
  add(pagina, linhaDe(indicador('Campanhas no mês', '9'), indicador('Taxa de entrega', '97,8%'), indicador('Taxa de leitura', '68,4%'), indicador('Custo total', 'R$ 64,75')));
  const t = cartao('Por campanha');
  add(t, tabela(['Campanha', 'Enviadas', 'Entregues', 'Lidas', 'Sem WhatsApp (não cobradas)', 'Custo'],
    [['Ofertas da semana', '29', '27', '18', '2', 'R$ 7,25'], ['Black Friday açougue', '41', '40', '33', '0', 'R$ 20,50'], ['Pão quentinho 17h', '18', '18', '12', '1', 'R$ 4,50']], [240, 100, 100, 100, 230, 110]));
  add(pagina, largo(t));
  return frame;
}

function telaMinhaConta() {
  const { frame, pagina } = tela('Minha conta', null, 'Minha conta', 'Seus dados de acesso.', []);
  const d = cartao('Dados'); corpo(d, largo(campo('Nome', 'Arthur Mian')), largo(campo('E-mail', 'arthur@saopedro.com.br', { dica: 'Usado para contato e recuperação de acesso.' })), largo(campo('Telefone (WhatsApp)', '(44) 99999-0000')), botao('Salvar', 'primario'));
  const s = cartao('Trocar senha'); corpo(s, largo(campo('Senha atual', '••••••••')), largo(campo('Nova senha', '', { dica: 'Mínimo de 8 caracteres.' })), largo(campo('Confirmar nova senha', '')), botao('Trocar senha', 'primario'));
  add(pagina, linhaDe(d, s));
  return frame;
}

function telaAdmin() {
  const { frame, pagina } = tela('Admin - Workspaces e créditos', 'Workspaces e créditos', 'Workspaces e créditos', 'Empresas cadastradas na plataforma, saldo e limite.', [botao('+ Nova workspace', 'primario')], true);
  add(pagina, linhaDe(indicador('Workspaces ativas', '14'), indicador('Mensagens no mês', '18.420'), indicador('Faturamento do mês', 'R$ 4.605,00')));
  const t = cartao('Workspaces');
  add(t, tabela(['Empresa', 'Documento', 'Plano', 'Saldo / limite', 'Consumo do mês', 'Situação', ''],
    [['Supermercado São Pedro', '12.345.678/0001-90', 'Pré-pago', 'R$ 412,50', 'R$ 187,25', selo('Ativa', 'verde'), botao('Créditos', 'normal', { pequeno: true })],
      ['Padaria Pão de Mel', '98.765.432/0001-10', 'Pós-pago', 'R$ 1.000,00', 'R$ 342,00', selo('Ativa', 'verde'), botao('Créditos', 'normal', { pequeno: true })],
      ['Mercadinho Bom Preço', '11.222.333/0001-44', 'Pré-pago', 'R$ 0,00', 'R$ 0,00', selo('Inativa', 'vermelho'), botao('Créditos', 'normal', { pequeno: true })]],
    [240, 180, 110, 140, 140, 110, 120]));
  add(pagina, largo(t));
  return frame;
}

// ---------- montagem ----------
async function carregarFontes() {
  for (const familia of ['Instrument Sans', 'Inter']) {
    try {
      await Promise.all(['Regular', 'Medium', 'Bold'].map((s) => figma.loadFontAsync({ family: familia, style: s })));
      FONTE = { family: familia, style: 'Regular' }; MEDIO = { family: familia, style: 'Medium' }; NEGRITO = { family: familia, style: 'Bold' };
      return familia;
    } catch (e) { /* tenta a próxima */ }
  }
  throw new Error('Nenhuma fonte disponível (Instrument Sans ou Inter)');
}

(async () => {
  try {
    const familia = await carregarFontes();
    const nomePagina = 'A&R Chat - Telas';
    await figma.loadAllPagesAsync();
    figma.root.children.filter((p) => p.name === nomePagina).forEach((p) => { if (figma.root.children.length > 1) { if (figma.currentPage === p) figma.currentPage = figma.root.children.find((x) => x !== p); p.remove(); } });
    const pagina = figma.createPage(); pagina.name = nomePagina;
    await figma.setCurrentPageAsync(pagina);
    const telas = [() => telaLogin(false), () => telaLogin(true), telaDashboard, telaChat, telaCampanhas, telaNovaCampanha, telaContatos, telaDepartamentos, telaDesativar,
      telaOperadores, telaCanal, telaEntregas, telaIntegracoes, telaAssinatura, telaRelAtendimentos, telaRelCampanhas, telaMinhaConta, telaAdmin];
    const colunas = 4, gap = 120;
    const criadas = [];
    telas.forEach((fn, i) => {
      const f = fn();
      pagina.appendChild(f);
      f.x = (i % colunas) * (W + gap);
      f.y = Math.floor(i / colunas) * (H + gap + 60);
      criadas.push(f);
    });
    figma.viewport.scrollAndZoomIntoView(criadas);
    figma.closePlugin(`${criadas.length} telas criadas (fonte ${familia}).`);
  } catch (e) {
    figma.closePlugin('Erro ao criar as telas: ' + (e && e.message ? e.message : e));
  }
})();
