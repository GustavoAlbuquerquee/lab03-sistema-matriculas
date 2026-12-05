export const PERFIL = {
  SECRETARIA: 'Secretaria',
  PROFESSOR: 'Professor',
  ALUNO: 'Aluno',
}

export const STATUS_DISCIPLINA = {
  ABERTA: 'Inscrições abertas',
  ENCERRADA: 'Lotada',
  ATIVA: 'Ativa',
  CANCELADA: 'Cancelada',
}

export const STATUS_MATRICULA = {
  ATIVA: 'Ativa',
  CANCELADA: 'Cancelada pelo aluno',
  DISCIPLINA_CANCELADA: 'Disciplina cancelada',
}

export const STATUS_COBRANCA = {
  EMITIDA: 'Emitida',
  SUBSTITUIDA: 'Substituída',
  CANCELADA: 'Cancelada',
}

export const TIPO_MATRICULA = {
  OBRIGATORIA: 'Obrigatória',
  OPTATIVA: 'Optativa',
}

const TOM = {
  ABERTA: 'info',
  ENCERRADA: 'alerta',
  ATIVA: 'ok',
  CANCELADA: 'erro',
  DISCIPLINA_CANCELADA: 'erro',
  EMITIDA: 'ok',
  SUBSTITUIDA: 'neutro',
}

export function tom(status) {
  return TOM[status] || 'neutro'
}

const moeda = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function formatMoeda(valor) {
  if (valor === null || valor === undefined || valor === '') return '-'
  return moeda.format(Number(valor))
}

export function formatData(valor) {
  if (!valor) return '-'
  const [data] = String(valor).split('T')
  const [ano, mes, dia] = data.split('-')
  if (!ano || !mes || !dia) return valor
  return `${dia}/${mes}/${ano}`
}

export function formatDataHora(valor) {
  if (!valor) return '-'
  const [data, hora] = String(valor).split('T')
  return hora ? `${formatData(data)} ${hora.slice(0, 5)}` : formatData(data)
}

export function hoje() {
  const d = new Date()
  const mes = String(d.getMonth() + 1).padStart(2, '0')
  const dia = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}-${mes}-${dia}`
}

export function descreverDisciplina(d) {
  if (!d) return '-'
  return `${d.codigo} · ${d.nome}`
}

export function iniciais(nome) {
  return (nome || '?')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0].toUpperCase())
    .join('')
}
