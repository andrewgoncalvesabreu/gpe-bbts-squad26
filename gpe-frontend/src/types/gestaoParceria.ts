export type CriticidadeRisco = 'BAIXA' | 'MODERADA' | 'ALTA' | 'CRITICA'
export type StatusAcaoMitigacao = 'PENDENTE' | 'EM_ANDAMENTO' | 'CONCLUIDA' | 'CANCELADA'
export type TipoLancamentoFinanceiro = 'RECEITA' | 'DESPESA'

export interface AcaoMitigacao {
  id: string
  riscoId: string
  descricao: string
  responsavel: string
  prazo: string
  status: StatusAcaoMitigacao
}

export interface AcaoMitigacaoPayload {
  descricao: string
  responsavel: string
  prazo: string
  status: StatusAcaoMitigacao
}

export interface RiscoParceria {
  id: string
  parceriaId: string
  descricao: string
  responsavel: string
  probabilidade: number
  impacto: number
  pontuacao: number
  criticidade: CriticidadeRisco
  dataCriacao: string
  acoes: AcaoMitigacao[]
}

export interface RiscoParceriaPayload {
  descricao: string
  responsavel: string
  probabilidade: number
  impacto: number
}

export interface LancamentoFinanceiro {
  id: string
  parceriaId: string
  descricao: string
  valor: number
  tipo: TipoLancamentoFinanceiro
  dataLancamento: string
}

export interface LancamentoFinanceiroPayload {
  descricao: string
  valor: number
  tipo: TipoLancamentoFinanceiro
  dataLancamento: string
}

export interface OrcamentoParceria {
  parceriaId: string
  valorOrcado: number
  valorExecutado: number
  saldo: number
  dataAtualizacao: string | null
}

export interface PrestacaoContas {
  parceriaId: string
  parceriaNome: string
  valorOrcado: number
  totalReceitas: number
  valorExecutado: number
  saldo: number
  lancamentos: LancamentoFinanceiro[]
}
