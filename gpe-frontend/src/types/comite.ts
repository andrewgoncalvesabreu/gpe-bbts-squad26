export interface ComiteParceria {
  id: string
  nome: string
  status: string
}

export interface Comite {
  id: string
  parceriaId: string
  parceriaNome: string
  nome: string
  descricao: string
  status: string
  dataCriacao: string
}

export interface ComitePayload {
  parceriaId: string
  nome: string
  descricao: string
}

export interface ComiteParticipante {
  id: string
  comiteId: string
  nome: string
  cargo: string
  email: string | null
}

export interface ComiteParticipantePayload {
  nome: string
  cargo: string
  email: string
}

export interface ComiteReuniao {
  id: string
  comiteId: string
  comiteNome: string
  dataReuniao: string
  participantes: ComiteParticipante[]
  pauta: string
  ata: string
  deliberacoes: string
  dataCriacao: string
}

export interface ComiteReuniaoPayload {
  dataReuniao: string
  participantesIds: string[]
  pauta: string
  ata: string
  deliberacoes: string
}

export type StatusPendencia = 'ABERTA' | 'EM_ANDAMENTO' | 'CONCLUIDA'

export interface ComitePendencia {
  id: string
  reuniaoId: string
  comiteId: string
  descricao: string
  responsavel: string
  prazo: string
  status: StatusPendencia
  dataCriacao: string
}

export interface ComitePendenciaPayload {
  descricao: string
  responsavel: string
  prazo: string
  status: StatusPendencia
}
